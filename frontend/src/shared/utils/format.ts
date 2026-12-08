const vndFormatter = new Intl.NumberFormat('vi-VN', {
  style: 'currency',
  currency: 'VND',
  maximumFractionDigits: 0,
});

const dateTimeVNFormatter = new Intl.DateTimeFormat('vi-VN', {
  timeZone: 'Asia/Ho_Chi_Minh',
  year: 'numeric',
  month: '2-digit',
  day: '2-digit',
  hour: '2-digit',
  minute: '2-digit',
  hour12: false,
});

export function formatVND(amount: number): string {
  return vndFormatter.format(amount);
}

export function formatDateVN(utcIsoString: string | Date): string {
  const date = typeof utcIsoString === 'string' ? new Date(utcIsoString) : utcIsoString;
  if (Number.isNaN(date.getTime())) {
    return '';
  }
  return dateTimeVNFormatter.format(date);
}
