export const APP_TIME_ZONE = 'Asia/Shanghai'

const appDateFormatter = new Intl.DateTimeFormat('en-US', {
  timeZone: APP_TIME_ZONE,
  year: 'numeric',
  month: '2-digit',
  day: '2-digit'
})

function parseDateKey(dateKey: string) {
  const match = /^(\d{4})-(\d{2})-(\d{2})$/.exec(dateKey)
  if (!match) throw new RangeError(`Invalid date key: ${dateKey}`)

  const year = Number(match[1])
  const month = Number(match[2])
  const day = Number(match[3])
  const parsed = new Date(Date.UTC(year, month - 1, day))

  if (
    parsed.getUTCFullYear() !== year
    || parsed.getUTCMonth() !== month - 1
    || parsed.getUTCDate() !== day
  ) {
    throw new RangeError(`Invalid date key: ${dateKey}`)
  }

  return { year, month, day }
}

function toDateKey(date: Date) {
  return [
    String(date.getUTCFullYear()).padStart(4, '0'),
    String(date.getUTCMonth() + 1).padStart(2, '0'),
    String(date.getUTCDate()).padStart(2, '0')
  ].join('-')
}

/** Return the application's current calendar date in Asia/Shanghai. */
export function appToday(now = new Date()) {
  const parts = appDateFormatter.formatToParts(now)
  const year = parts.find(part => part.type === 'year')?.value
  const month = parts.find(part => part.type === 'month')?.value
  const day = parts.find(part => part.type === 'day')?.value
  if (!year || !month || !day) throw new RangeError('Unable to format application date')
  return `${year}-${month}-${day}`
}

/** Add whole calendar days without letting the browser's local timezone shift the date. */
export function addDaysToDateKey(dateKey: string, offset: number) {
  if (!Number.isInteger(offset)) throw new RangeError(`Invalid day offset: ${offset}`)
  const { year, month, day } = parseDateKey(dateKey)
  return toDateKey(new Date(Date.UTC(year, month - 1, day + offset)))
}

/** Return the next requested weekday (0=Sunday ... 6=Saturday), never today. */
export function nextWeekdayDateKey(targetDay: number) {
  if (!Number.isInteger(targetDay) || targetDay < 0 || targetDay > 6) {
    throw new RangeError(`Invalid weekday: ${targetDay}`)
  }

  const today = appToday()
  const { year, month, day } = parseDateKey(today)
  const currentDay = new Date(Date.UTC(year, month - 1, day)).getUTCDay()
  const offset = (targetDay - currentDay + 7) % 7 || 7
  return addDaysToDateKey(today, offset)
}
