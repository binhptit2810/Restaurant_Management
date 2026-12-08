import { httpClient } from './httpClient';

export interface RestaurantTable {
  id: number;
  code: string;
  name: string;
  capacity: number;
  floorArea: string | null;
  status: string;
  active: boolean;
}

export const tableApi = {
  async listTables(): Promise<RestaurantTable[]> {
    const { data } = await httpClient.get<RestaurantTable[]>('/api/restaurant-tables');
    return data;
  },
};
