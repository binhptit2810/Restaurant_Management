import { httpClient } from './httpClient';

export interface MenuCategory {
  id: number;
  name: string;
  slug: string;
  description: string | null;
  displayOrder: number;
}

export interface MenuItem {
  id: number;
  categoryId: number;
  categoryName: string;
  name: string;
  slug: string;
  description: string | null;
  price: number;
  imageUrl: string | null;
  available: boolean;
  spicyLevel: number;
  tags: string | null;
}

export interface PageResponse<T> {
  content: T[];
  page: number;
  size: number;
  totalElements: number;
  totalPages: number;
  first: boolean;
  last: boolean;
}

export interface RestaurantInfo {
  id: number;
  name: string;
  description: string | null;
  address: string;
  phone: string;
  email: string | null;
  latitude: number;
  longitude: number;
  openingHours: string;
}

export interface MenuSearchParams {
  categoryId?: number;
  minPrice?: number;
  maxPrice?: number;
  available?: boolean;
  q?: string;
  page?: number;
  size?: number;
  sort?: string;
}

export const menuApi = {
  async getCategories(): Promise<MenuCategory[]> {
    const { data } = await httpClient.get<MenuCategory[]>('/api/menu-categories');
    return data;
  },

  async getItems(params: MenuSearchParams): Promise<PageResponse<MenuItem>> {
    const { data } = await httpClient.get<PageResponse<MenuItem>>('/api/menu-items', { params });
    return data;
  },

  async getRestaurantInfo(): Promise<RestaurantInfo> {
    const { data } = await httpClient.get<RestaurantInfo>('/api/restaurant-info');
    return data;
  },
};
