import { render, screen } from '@testing-library/react';
import { describe, expect, it, vi } from 'vitest';
import { App } from './App';

vi.mock('../shared/components/MapView', () => ({
  MapView: () => <div data-testid="mock-map-view">Map</div>,
}));

vi.mock('../api/menuApi', () => ({
  menuApi: {
    getRestaurantInfo: vi.fn().mockResolvedValue({
      id: 1,
      name: 'RestaurantHub Kitchen & Grill',
      description: 'Test description',
      address: '128 Nguyễn Huệ, Quận 1',
      phone: '028-3822-6868',
      email: 'contact@restauranthub.vn',
      latitude: 10.773412,
      longitude: 106.703721,
      openingHours: '08:00 - 22:00',
    }),
    getCategories: vi.fn().mockResolvedValue([]),
    getItems: vi.fn().mockResolvedValue({
      content: [],
      page: 0,
      size: 6,
      totalElements: 0,
      totalPages: 0,
      first: true,
      last: true,
    }),
  },
}));

describe('App smoke test', () => {
  it('renders navigation and restaurant home page cleanly', async () => {
    render(<App skipInitialRefresh />);

    expect(screen.getByText('RestaurantHub')).toBeInTheDocument();
    expect(await screen.findByText('RestaurantHub Kitchen & Grill')).toBeInTheDocument();
    expect(screen.getByRole('link', { name: 'Thực đơn' })).toBeInTheDocument();
    expect(screen.getByRole('link', { name: 'Đăng nhập' })).toBeInTheDocument();
  });
});
