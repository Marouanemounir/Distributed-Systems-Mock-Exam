import { Component, inject, OnInit, signal } from '@angular/core';
import { FormBuilder, ReactiveFormsModule, Validators } from '@angular/forms';
import { delay } from 'rxjs';
import { CustomerService } from '../../services/customer.service';
import { AuthService } from '../../services/auth.service';
import { Customer } from '../../models/models';
import { errorMessage } from '../../utils/error';

@Component({
  selector: 'app-customers',
  imports: [ReactiveFormsModule],
  templateUrl: './customers.component.html'
})
export class CustomersComponent implements OnInit {
  private customerService = inject(CustomerService);
  private fb = inject(FormBuilder);
  protected auth = inject(AuthService);

  customers = signal<Customer[]>([]);
  loading = signal(true);
  error = signal('');
  info = signal('');
  editingId = signal<string | null>(null);

  form = this.fb.nonNullable.group({
    name: ['', Validators.required],
    address: [''],
    email: ['', [Validators.required, Validators.email]],
    phone: ['']
  });

  ngOnInit(): void {
    this.load();
  }

  load(): void {
    this.loading.set(true);
    this.customerService.getCustomers().subscribe({
      next: data => { this.customers.set(data); this.loading.set(false); },
      error: err => { this.error.set(errorMessage(err)); this.loading.set(false); }
    });
  }

  edit(customer: Customer): void {
    this.editingId.set(customer.id);
    this.form.setValue({ name: customer.name, address: customer.address ?? '', email: customer.email, phone: customer.phone ?? '' });
  }

  cancelEdit(): void {
    this.editingId.set(null);
    this.form.reset();
  }

  save(): void {
    if (this.form.invalid) return;
    const id = this.editingId();
    const request = id
      ? this.customerService.updateCustomer(id, this.form.getRawValue())
      : this.customerService.createCustomer(this.form.getRawValue());
    this.error.set('');
    // La partie Query est mise a jour de facon asynchrone (consistance eventuelle) : on attend un peu avant de relire
    request.pipe(delay(500)).subscribe({
      next: () => { this.info.set(id ? 'Client modifie' : 'Client cree'); this.cancelEdit(); this.load(); },
      error: err => this.error.set(errorMessage(err))
    });
  }

  remove(customer: Customer): void {
    if (!confirm(`Supprimer le client ${customer.name} ?`)) return;
    this.customerService.deleteCustomer(customer.id).pipe(delay(500)).subscribe({
      next: () => { this.info.set('Client supprime'); this.load(); },
      error: err => this.error.set(errorMessage(err))
    });
  }
}
