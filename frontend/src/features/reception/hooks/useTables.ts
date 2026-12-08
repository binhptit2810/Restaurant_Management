import { useQuery } from '@tanstack/react-query';
import { tableApi } from '../../../api/tableApi';

export function useRestaurantTables() {
  return useQuery({
    queryKey: ['restaurant-tables'],
    queryFn: () => tableApi.listTables(),
  });
}
