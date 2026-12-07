import { Component, computed, inject, OnInit, signal } from '@angular/core';
import { DecimalPipe } from '@angular/common';
import { FormArray, FormBuilder, ReactiveFormsModule, Validators } from '@angular/forms';
import { Router } from '@angular/router';
import { toSignal } from '@angular/core/rxjs-interop';
import { delay, forkJoin } from 'rxjs';
import { CustomerService } from '../../services/customer.service';
import { InventoryService } from '../../services/inventory.service';
import { OrderService } from '../../services/order.service';
import { Customer, Product } from '../../models/models';
import { errorMessage } from '../../utils/error';

@Component({
  selector: 'app-new-order',
  imports: [ReactiveFormsModule, DecimalPipe],
  templateUrl: './new-order.component.html'
})
export class NewOrderComponent implements OnInit {
  private fb = inject(FormBuilder);
  private router = inject(Router);
  private customerService = inject(CustomerService);
  private inventoryService = inject(InventoryService);
  private orderService = inject(OrderService);

  customers = signal<Customer[]>([]);
  products = signal<Product[]>([]);
  availableProducts = computed(() => this.products().filter(p => p.state === 'AVAILABLE' && p.quantity > 0));
  error = signal('');
  submitting = signal(false);

  form = this.fb.nonNullable.group({
    customerId: ['', Validators.required],
    deliveryDate: [''],
    deliveryAddress: ['', Validators.required],
    lines: this.fb.array([this.newLine()])
  });

  private formValue = toSignal(this.form.valueChanges, { initialValue: this.form.getRawValue() });

  /** Total estime : le prix definitif est fixe par order-service a partir du catalogue. */
  total = computed(() => {
    const value = this.formValue();
    return (value.lines ?? []).reduce((sum, line) => {
      const product = this.products().find(p => p.id === line?.productId);
      return product ? sum + product.price * (line?.quantity ?? 0) * (1 - (line?.discount ?? 0) / 100) : sum;
    }, 0);
  });

  get lines(): FormArray {
    return this.form.controls.lines;
  }

  ngOnInit(): void {
    forkJoin({ customers: this.customerService.getCustomers(), products: this.inventoryService.getProducts() })
      .subscribe({
        next: ({ customers, products }) => { this.customers.set(customers); this.products.set(products); },
        error: err => this.error.set(errorMessage(err))
      });
  }

  newLine() {
    return this.fb.nonNullable.group({
      productId: ['', Validators.required],
      quantity: [1, [Validators.required, Validators.min(1)]],
      discount: [0, [Validators.min(0), Validators.max(100)]]
    });
  }

  addLine(): void {
    this.lines.push(this.newLine());
  }

  removeLine(index: number): void {
    if (this.lines.length > 1) this.lines.removeAt(index);
  }

  onCustomerChange(): void {
    const customer = this.customers().find(c => c.id === this.form.controls.customerId.value);
    if (customer && !this.form.controls.deliveryAddress.value) {
      this.form.controls.deliveryAddress.setValue(customer.address ?? '');
    }
  }

  productPrice(productId: string): number {
    return this.products().find(p => p.id === productId)?.price ?? 0;
  }

  submit(): void {
    if (this.form.invalid) return;
    const value = this.form.getRawValue();
    this.submitting.set(true);
    this.error.set('');
    this.orderService.createOrder({ ...value, deliveryDate: value.deliveryDate || null })
      .pipe(delay(500))
      .subscribe({
        next: () => this.router.navigateByUrl('/orders'),
        error: err => { this.error.set(errorMessage(err)); this.submitting.set(false); }
      });
  }
}
