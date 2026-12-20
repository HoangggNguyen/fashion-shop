import { apiData, http, type Envelope } from './http';

export interface Product {
  id: number;
  name: string;
  slug: string;
  description?: string;
  basePrice: number;
  salePrice?: number | null;
  primaryImage?: string;
  status?: string;
  gender?: string;
  categoryId?: number;
  variants?: Array<{ id: number; color: string; size: string; sku: string }>;
}

export interface ProductPage {
  items: Product[];
  page: number;
  size: number;
  totalItems: number;
  totalPages: number;
}

// Adapter: isolates the UI from the shared ApiResponse envelope and backend naming.
export class CatalogApiAdapter {
  list(params: Record<string, string | number | string[] | undefined> = {}): Promise<ProductPage> {
    return apiData(http.get<Envelope<ProductPage>>('/products', { params }));
  }

  bySlug(slug: string): Promise<Product> {
    return apiData(http.get<Envelope<Product>>(`/products/${encodeURIComponent(slug)}`));
  }
}

// Facade: one call coordinates the checkout-facing APIs while server-side rules remain authoritative.
export class CheckoutFacade {
  async preview(input: { couponCode?: string; addressId?: number; address?: CheckoutAddress }): Promise<unknown> {
    return apiData(http.post<Envelope<unknown>>('/orders/preview', input));
  }

  async placeOrder(input: { paymentMethod: 'COD' | 'VNPAY'; couponCode?: string; addressId?: number; address?: CheckoutAddress; items: Array<{ productSlug: string; quantity: number }> }, idempotencyKey: string): Promise<CheckoutResult> {
    const result = await apiData<CheckoutResult>(http.post<Envelope<CheckoutResult>>('/orders', input, {
      headers: { 'Idempotency-Key': idempotencyKey },
    }));
    if (result.redirectUrl) window.location.assign(result.redirectUrl);
    return result;
  }
}

export interface PaymentStrategy {
  readonly method: 'COD' | 'VNPAY';
  submit(order: (method: 'COD' | 'VNPAY') => Promise<unknown>): Promise<unknown>;
}

export interface CheckoutAddress {
  receiverName: string;
  phone: string;
  province: string;
  district: string;
  ward: string;
  street: string;
}

export interface CheckoutResult {
  orderNo?: string;
  redirectUrl?: string;
}

export class CodPaymentStrategy implements PaymentStrategy {
  readonly method = 'COD' as const;
  submit(order: (method: 'COD' | 'VNPAY') => Promise<unknown>): Promise<unknown> {
    return order(this.method);
  }
}

export class VnPayPaymentStrategy implements PaymentStrategy {
  readonly method = 'VNPAY' as const;
  submit(order: (method: 'COD' | 'VNPAY') => Promise<unknown>): Promise<unknown> {
    return order(this.method);
  }
}

// Factory: centralizes product type-specific attribute panels.
export function productAttributeView(type: string): 'clothing' | 'shoes' | 'accessory' | 'default' {
  switch (type.toUpperCase()) {
    case 'CLOTHING': return 'clothing';
    case 'SHOES': return 'shoes';
    case 'ACCESSORY': return 'accessory';
    default: return 'default';
  }
}

export function formatVnd(value: number): string {
  return new Intl.NumberFormat('vi-VN', { style: 'currency', currency: 'VND', maximumFractionDigits: 0 }).format(value);
}
