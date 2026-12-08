import { useMutation, useQuery, useQueryClient } from '@tanstack/react-query';
import { userApi, type CreateStaffUserPayload } from '../../../api/userApi';

export function useAdminUsers() {
  return useQuery({
    queryKey: ['admin-users'],
    queryFn: () => userApi.listUsers(),
  });
}

export function useCreateStaffUser() {
  const queryClient = useQueryClient();
  return useMutation({
    mutationFn: (payload: CreateStaffUserPayload) => userApi.createStaffUser(payload),
    onSuccess: () => {
      void queryClient.invalidateQueries({ queryKey: ['admin-users'] });
    },
  });
}
