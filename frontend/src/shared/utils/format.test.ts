import { describe, expect, it } from 'vitest';
import { formatDateVN, formatVND } from './format';

describe('format utilities', () => {
  it('formats integer VND currency with vi-VN locale', () => {
    const formatted = formatVND(85000);
    expect(formatted).toContain('85.000');
  });

  it('converts UTC ISO timestamps to Asia/Ho_Chi_Minh (+07:00)', () => {
    const formatted = formatDateVN('2026-12-08T07:30:00Z');
    expect(formatted).toContain('14:30');
    expect(formatted).toContain('08/12/2026');
  });
});
