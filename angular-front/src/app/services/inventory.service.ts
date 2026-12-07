import { inject, Injectable } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable } from 'rxjs';
import { environment } from '../../environments/environment';
import { Category, Product, ProductState } from '../models/models';

@Injectable({ providedIn: 'root' })
export class InventoryService {
  private http = inject(HttpClient);
  private api = `${environment.gatewayUrl}/INVENTORY-SERVICE`;

  getCategories(): Observable<Category[]> {
    return this.http.get<Category[]>(`${this.api}/queries/categories`);
  }

  getProducts(): Observable<Product[]> {
    return this.http.get<Product[]>(`${this.api}/queries/products`);
  }

  createCategory(name: string, description: string): Observable<string> {
    return this.http.post(`${this.api}/commands/categories`, { name, description }, { responseType: 'text' });
  }

  createProduct(product: { name: string; price: number; quantity: number; categoryId: string }): Observable<string> {
    return this.http.post(`${this.api}/commands/products`, product, { responseType: 'text' });
  }

  addStock(id: string, quantity: number): Observable<string> {
    return this.http.post(`${this.api}/commands/products/${id}/stock`, { quantity }, { responseType: 'text' });
  }

  changeState(id: string, state: ProductState): Observable<string> {
    return this.http.put(`${this.api}/commands/products/${id}/state`, { state }, { responseType: 'text' });
  }
}
