import { inject, Injectable } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable } from 'rxjs';
import { environment } from '../../environments/environment';
import { Order, OrderRequest, OrderStatus } from '../models/models';

@Injectable({ providedIn: 'root' })
export class OrderService {
  private http = inject(HttpClient);
  private api = `${environment.gatewayUrl}/ORDER-SERVICE`;

  getOrders(): Observable<Order[]> {
    return this.http.get<Order[]>(`${this.api}/queries/orders`);
  }

  createOrder(request: OrderRequest): Observable<string> {
    return this.http.post(`${this.api}/commands/orders`, request, { responseType: 'text' });
  }

  changeStatus(id: string, status: OrderStatus): Observable<string> {
    return this.http.put(`${this.api}/commands/orders/${id}/status`, { status }, { responseType: 'text' });
  }
}
