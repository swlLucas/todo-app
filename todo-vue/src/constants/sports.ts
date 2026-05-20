import type { SportType } from '@/types'

export const SPORT_TYPE_OPTIONS: { value: SportType; label: string; icon: string }[] = [
  { value: 'running', label: '跑步', icon: 'bi-person-walking' },
  { value: 'walking', label: '步行', icon: 'bi-signpost-split' },
  { value: 'cycling', label: '骑行', icon: 'bi-bicycle' },
  { value: 'strength', label: '力量', icon: 'bi-lightning-charge' },
  { value: 'swimming', label: '游泳', icon: 'bi-water' },
  { value: 'yoga', label: '瑜伽', icon: 'bi-flower1' },
  { value: 'ball', label: '球类', icon: 'bi-circle' },
  { value: 'other', label: '其他', icon: 'bi-three-dots' },
]

export function sportTypeLabel(value?: string) {
  return SPORT_TYPE_OPTIONS.find(option => option.value === value)?.label ?? '运动'
}
