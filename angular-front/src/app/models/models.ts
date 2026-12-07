export interface Customer {
  id: string;
  name: string;
  address: string;
  email: string;
  phone: string;
}

export type ProductState = 'AVAILABLE' | 'OUT_OF_STOCK' | 'IN_PRODUCTION' | 'DISCONTINUED';

export interface Category {
  id: string;
  name: string;
  description: string;
  productsCount: number;
}

export interface Product {
  id: string;
  name: string;
  price: number;
  quantity: number;
  state: ProductState;
  categoryId: string;
  categoryName: string;
}

export type OrderStatus = 'CREATED' | 'ACTIVATED' | 'CANCELLED' | 'IN_PREPARATION' | 'SHIPPED' | 'DELIVERED';

export interface OrderLine {
  id: number;
  productId: string;
  productName: string;
  quantity: number;
  unitPrice: number;
  discount: number;
  amount: number;
}

export interface Order {
  id: string;
  customerId: string;
  orderDate: string;
  deliveryDate: string | null;
  deliveryAddress: string;
  status: OrderStatus;
  total: number;
  lines: OrderLine[];
}

export interface OrderRequest {
  customerId: string;
  deliveryDate: string | null;
  deliveryAddress: string;
  lines: { productId: string; quantity: number; discount: number }[];
}

export interface OrderStats {
  count: number;
  total: number;
  windowStart: number;
  windowEnd: number;
}

/** Transitions autorisees (miroir de la regle verifiee par OrderAggregate). */
export const NEXT_STATUSES: Record<OrderStatus, OrderStatus[]> = {
  CREATED: ['ACTIVATED', 'CANCELLED'],
  ACTIVATED: ['IN_PREPARATION', 'CANCELLED'],
  IN_PREPARATION: ['SHIPPED', 'CANCELLED'],
  SHIPPED: ['DELIVERED'],
  DELIVERED: [],
  CANCELLED: []
};
