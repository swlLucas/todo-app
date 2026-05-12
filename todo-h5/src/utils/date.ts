const fmt = (n: number) => String(n).padStart(2, '0')
export function formatDate(d: Date | string) {
  const dt = typeof d === 'string' ? new Date(d) : d
  return `${dt.getFullYear()}-${fmt(dt.getMonth() + 1)}-${fmt(dt.getDate())}`
}
export function todayStr() { return formatDate(new Date()) }
export function weekday(date: Date | string) {
  const dt = typeof date === 'string' ? new Date(date) : date
  return ['周日', '周一', '周二', '周三', '周四', '周五', '周六'][dt.getDay()]
}
export function relativeTime(dateStr: string) {
  const diff = Date.now() - new Date(dateStr).getTime()
  const mins = Math.floor(diff / 60000)
  if (mins < 1) return '刚刚'
  if (mins < 60) return `${mins} 分钟前`
  const hours = Math.floor(mins / 60)
  if (hours < 24) return `${hours} 小时前`
  const days = Math.floor(hours / 24)
  if (days < 30) return `${days} 天前`
  return dateStr.slice(0, 10)
}
