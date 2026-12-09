import { describe, expect, it } from 'vitest';
import { formatVnd } from '@fashion/core';

describe('admin currency formatting', () => {
  it('formats product revenue as Vietnamese dong without decimals', () => {
    expect(formatVnd(1_250_000)).toContain('1.250.000');
    expect(formatVnd(1_250_000)).toContain('₫');
  });
});
