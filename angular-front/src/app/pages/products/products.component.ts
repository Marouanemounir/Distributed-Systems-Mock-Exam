import { Component, computed, inject, OnInit, signal } from '@angular/core';
import { DecimalPipe } from '@angular/common';
import { FormBuilder, FormsModule, ReactiveFormsModule, Validators } from '@angular/forms';
import { delay, forkJoin } from 'rxjs';
import { InventoryService } from '../../services/inventory.service';
import { AuthService } from '../../services/auth.service';
import { Category, Product, ProductState } from '../../models/models';
import { errorMessage } from '../../utils/error';

@Component({
  selector: 'app-products',
  imports: [ReactiveFormsModule, FormsModule, DecimalPipe],
  templateUrl: './products.component.html'
})
export class ProductsComponent implements OnInit {
  private inventoryService = inject(InventoryService);
  private fb = inject(FormBuilder);
  protected auth = inject(AuthService);

  readonly states: ProductState[] = ['AVAILABLE', 'OUT_OF_STOCK', 'IN_PRODUCTION', 'DISCONTINUED'];
  readonly stateLabels: Record<ProductState, string> = {
    AVAILABLE: 'Disponible', OUT_OF_STOCK: 'Rupture', IN_PRODUCTION: 'Production', DISCONTINUED: 'Abandon'
  };
  readonly stateClasses: Record<ProductState, string> = {
    AVAILABLE: 'bg-success', OUT_OF_STOCK: 'bg-danger', IN_PRODUCTION: 'bg-warning text-dark', DISCONTINUED: 'bg-secondary'
  };

  categories = signal<Category[]>([]);
  products = signal<Product[]>([]);
  selectedCategory = signal<string>('');
  filtered = computed(() => this.selectedCategory()
    ? this.products().filter(p => p.categoryId === this.selectedCategory())
    : this.products());
  error = signal('');
  info = signal('');

  productForm = this.fb.nonNullable.group({
    name: ['', Validators.required],
    price: [0, [Validators.required, Validators.min(0.01)]],
    quantity: [0, [Validators.required, Validators.min(0)]],
    categoryId: ['', Validators.required]
  });
  categoryForm = this.fb.nonNullable.group({ name: ['', Validators.required], description: [''] });

  ngOnInit(): void {
    this.load();
  }

  load(): void {
    forkJoin({ categories: this.inventoryService.getCategories(), products: this.inventoryService.getProducts() })
      .subscribe({
        next: ({ categories, products }) => { this.categories.set(categories); this.products.set(products); },
        error: err => this.error.set(errorMessage(err))
      });
  }

  addProduct(): void {
    if (this.productForm.invalid) return;
    this.run(this.inventoryService.createProduct(this.productForm.getRawValue()), 'Produit cree',
      () => this.productForm.reset());
  }

  addCategory(): void {
    if (this.categoryForm.invalid) return;
    const { name, description } = this.categoryForm.getRawValue();
    this.run(this.inventoryService.createCategory(name, description), 'Categorie creee',
      () => this.categoryForm.reset());
  }

  restock(product: Product): void {
    const value = prompt(`Quantite a ajouter au stock de ${product.name} :`, '10');
    const quantity = Number(value);
    if (!value || !(quantity > 0)) return;
    this.run(this.inventoryService.addStock(product.id, quantity), 'Stock mis a jour');
  }

  changeState(product: Product, state: ProductState): void {
    this.run(this.inventoryService.changeState(product.id, state), 'Etat modifie');
  }

  private run(action: ReturnType<InventoryService['addStock']>, message: string, after?: () => void): void {
    this.error.set('');
    action.pipe(delay(500)).subscribe({
      next: () => { this.info.set(message); after?.(); this.load(); },
      error: err => { this.error.set(errorMessage(err)); this.load(); }
    });
  }
}
