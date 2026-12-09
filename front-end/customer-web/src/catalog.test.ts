import { describe, expect, it } from 'vitest';
import { demoProducts, productPrice } from './catalog';

describe('catalog pricing', () => {
  it('uses the current sale price when present', () => {
    expect(productPrice(demoProducts[0])).toBe(1_090_000);
  });

  it('uses the base price when a product is not on sale', () => {
    expect(productPrice(demoProducts[1])).toBe(890_000);
  });
});
