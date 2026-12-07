import { Component, computed, inject, OnInit, signal } from '@angular/core';
import { DatePipe, DecimalPipe } from '@angular/common';
import { RouterLink } from '@angular/router';
import { delay, forkJoin } from 'rxjs';
import { OrderService } from '../../services/order.service';
import { CustomerService } from '../../services/customer.service';
import { AuthService } from '../../services/auth.service';
import { NEXT_STATUSES, Order, OrderStatus } from '../../models/models';
import { errorMessage } from '../../utils/error';

@Component({
  selector: 'app-orders',
  imports: [DatePipe, DecimalPipe, RouterLink],
  templateUrl: './orders.component.html'
})
export class OrdersComponent implements OnInit {
  private orderService = inject(OrderService);
  private customerService = inject(CustomerService);
  protected auth = inject(AuthService);

  readonly nextStatuses = NEXT_STATUSES;
  readonly allStatuses: OrderStatus[] = ['CREATED', 'ACTIVATED', 'IN_PREPARATION', 'SHIPPED', 'DELIVERED', 'CANCELLED'];
  readonly statusLabels: Record<OrderStatus, string> = {
    CREATED: 'Creee', ACTIVATED: 'Activee', CANCELLED: 'Abandonnee',
    IN_PREPARATION: 'En preparation', SHIPPED: 'Expediee', DELIVERED: 'Livree'
  };
  readonly actionLabels: Record<OrderStatus, string> = {
    CREATED: 'Creer', ACTIVATED: 'Activer', CANCELLED: 'Annuler',
    IN_PREPARATION: 'Preparer', SHIPPED: 'Expedier', DELIVERED: 'Livrer'
  };
  readonly statusClasses: Record<OrderStatus, string> = {
    CREATED: 'bg-secondary', ACTIVATED: 'bg-primary', CANCELLED: 'bg-danger',
    IN_PREPARATION: 'bg-warning text-dark', SHIPPED: 'bg-info text-dark', DELIVERED: 'bg-success'
  };

  orders = signal<Order[]>([]);
  customerNames = signal<Record<string, string | undefined>>({});
  expanded = signal<string | null>(null);
  statusFilter = signal<OrderStatus | ''>('');
  filtered = computed(() => this.statusFilter()
    ? this.orders().filter(o => o.status === this.statusFilter())
    : this.orders());
  error = signal('');
  loading = signal(true);

  ngOnInit(): void {
    this.load();
  }

  load(): void {
    forkJoin({ orders: this.orderService.getOrders(), customers: this.customerService.getCustomers() })
      .subscribe({
        next: ({ orders, customers }) => {
          this.orders.set(orders);
          this.customerNames.set(Object.fromEntries(customers.map(c => [c.id, c.name])));
          this.loading.set(false);
        },
        error: err => { this.error.set(errorMessage(err)); this.loading.set(false); }
      });
  }

  toggle(order: Order): void {
    this.expanded.set(this.expanded() === order.id ? null : order.id);
  }

  setFilter(value: string): void {
    this.statusFilter.set(value as OrderStatus | '');
  }

  changeStatus(order: Order, status: OrderStatus): void {
    this.error.set('');
    this.orderService.changeStatus(order.id, status).pipe(delay(400)).subscribe({
      next: () => this.load(),
      error: err => this.error.set(errorMessage(err))
    });
  }
}
