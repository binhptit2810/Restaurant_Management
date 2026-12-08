import { useQuery } from '@tanstack/react-query';
import { menuApi, type MenuSearchParams } from '../../../api/menuApi';

export function useMenuCategories() {
  return useQuery({
    queryKey: ['menu-categories'],
    queryFn: () => menuApi.getCategories(),
  });
}

export function useMenuItems(params: MenuSearchParams) {
  return useQuery({
    queryKey: ['menu-items', params],
    queryFn: () => menuApi.getItems(params),
  });
}
