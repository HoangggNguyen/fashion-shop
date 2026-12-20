import { useSyncExternalStore } from 'react';

export interface CartLine {
  key: string;
  productId: number;
  slug: string;
  variantId?: number;
  name: string;
  price: number;
  image: string;
  size?: string;
  color?: string;
  quantity: number;
}

const STORAGE_KEY = 'fashion.guestCart';
let lines: CartLine[] = readCart();
const listeners = new Set<() => void>();

function readCart(): CartLine[] {
  if (typeof window === 'undefined') return [];
  try {
    const saved = window.localStorage.getItem(STORAGE_KEY);
    return saved ? JSON.parse(saved) as CartLine[] : [];
  } catch {
    return [];
  }
}

function update(next: CartLine[]): void {
  lines = next;
  if (typeof window !== 'undefined') window.localStorage.setItem(STORAGE_KEY, JSON.stringify(lines));
  listeners.forEach((listener) => listener());
}

export const cartStore = {
  getSnapshot: (): CartLine[] => lines,
  subscribe(listener: () => void): () => void {
    listeners.add(listener);
    return () => listeners.delete(listener);
  },
  add(line: Omit<CartLine, 'key' | 'quantity'> & { quantity?: number }): void {
    const key = `${line.productId}:${line.variantId ?? line.size ?? ''}:${line.color ?? ''}`;
    const existing = lines.find((item) => item.key === key);
    update(existing
      ? lines.map((item) => item.key === key ? { ...item, quantity: Math.min(10, item.quantity + (line.quantity ?? 1)) } : item)
      : [...lines, { ...line, key, quantity: line.quantity ?? 1 }]);
  },
  setQuantity(key: string, quantity: number): void {
    update(quantity < 1 ? lines.filter((item) => item.key !== key)
      : lines.map((item) => item.key === key ? { ...item, quantity: Math.min(10, quantity) } : item));
  },
  remove(key: string): void {
    update(lines.filter((item) => item.key !== key));
  },
  clear(): void {
    update([]);
  },
};

export function useCart(): CartLine[] {
  return useSyncExternalStore(cartStore.subscribe, cartStore.getSnapshot, cartStore.getSnapshot);
}
