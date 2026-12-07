import { Component, inject, OnInit, signal } from '@angular/core';
import { DecimalPipe } from '@angular/common';
import { RouterLink } from '@angular/router';
import { forkJoin } from 'rxjs';
import { CustomerService } from '../../services/customer.service';
import { InventoryService } from '../../services/inventory.service';
import { OrderService } from '../../services/order.service';
import { AuthService } from '../../services/auth.service';

@Component({
  selector: 'app-home',
  imports: [RouterLink, DecimalPipe],
  templateUrl: './home.component.html'
})
export class HomeComponent implements OnInit {
  private customerService = inject(CustomerService);
  private inventoryService = inject(InventoryService);
  private orderService = inject(OrderService);
  protected auth = inject(AuthService);

  stats = signal({ customers: 0, products: 0, outOfStock: 0, orders: 0, revenue: 0 });
  error = signal('');

  ngOnInit(): void {
    forkJoin({
      customers: this.customerService.getCustomers(),
      products: this.inventoryService.getProducts(),
      orders: this.orderService.getOrders()
    }).subscribe({
      next: ({ customers, products, orders }) => this.stats.set({
        customers: customers.length,
        products: products.length,
        outOfStock: products.filter(p => p.state === 'OUT_OF_STOCK').length,
        orders: orders.length,
        revenue: orders.filter(o => o.status !== 'CANCELLED').reduce((sum, o) => sum + o.total, 0)
      }),
      error: err => this.error.set(err.message)
    });
  }
}
