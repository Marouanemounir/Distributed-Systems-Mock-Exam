import { inject, Injectable } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable } from 'rxjs';
import { environment } from '../../environments/environment';
import { Customer } from '../models/models';

@Injectable({ providedIn: 'root' })
export class CustomerService {
  private http = inject(HttpClient);
  private api = `${environment.gatewayUrl}/CUSTOMER-SERVICE`;

  getCustomers(): Observable<Customer[]> {
    return this.http.get<Customer[]>(`${this.api}/queries/customers`);
  }

  createCustomer(customer: Omit<Customer, 'id'>): Observable<string> {
    return this.http.post(`${this.api}/commands/customers`, customer, { responseType: 'text' });
  }

  updateCustomer(id: string, customer: Omit<Customer, 'id'>): Observable<string> {
    return this.http.put(`${this.api}/commands/customers/${id}`, customer, { responseType: 'text' });
  }

  deleteCustomer(id: string): Observable<string> {
    return this.http.delete(`${this.api}/commands/customers/${id}`, { responseType: 'text' });
  }
}
