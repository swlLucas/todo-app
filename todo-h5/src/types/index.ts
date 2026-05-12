// Shared types — copied from todo-vue/src/types/index.ts
// ======= 认证 =======
export interface User { id: number; username: string; email: string; avatarUrl?: string; role: 'admin' | 'user' | 'guest' }
export interface TokenStore { accessToken: string; refreshToken: string; user: User }
export interface LoginRequest { username: string; password: string }
export interface TokenResponse { accessToken: string; refreshToken: string; tokenType: string; expiresIn: number; user: User }

// ======= 子任务 =======
export interface SubTask { id: number; taskId: number; text: string; done: boolean; sortOrder: number; createdAt: string; updatedAt: string }

// ======= 任务 =======
export interface ImageItem { id: number; url: string; filename?: string; size?: number }
export interface LinkItem { id: number; url: string; title?: string }
export interface AnimeInfo { id: number; name: string; coverUrl?: string; siteUrl?: string; weekday?: number; currentEp: number; totalEp?: number; status: string }
export interface Task {
  id: number; text: string; done: boolean; taskDate: string | null; animeId?: number; anime?: AnimeInfo
  iceCream?: number; isSports?: boolean; calories?: number; duration?: number
  images: ImageItem[]; links: LinkItem[]; tags?: Tag[]; createdAt: string; updatedAt: string
}
export interface TaskListResponse { items: Task[]; total: number; page: number; size: number; totalPages: number }
export interface TaskStats { total: number; active: number; done: number }
export interface CreateTaskRequest { text: string; done?: boolean; taskDate?: string; isSports?: boolean; calories?: number; duration?: number; images?: { url: string; filename?: string; size?: number }[]; links?: { url: string; title?: string }[]; tagIds?: number[] }
export interface UpdateTaskRequest { text?: string; done?: boolean; taskDate?: string; isSports?: boolean; calories?: number; duration?: number; images?: { url: string; filename?: string; size?: number }[]; links?: { url: string; title?: string }[]; tagIds?: number[] }
export type BulkAction = 'complete' | 'uncomplete' | 'delete' | 'change-date' | 'add-tag' | 'remove-tag'

// ======= API =======
export interface ApiResponse<T> { code: number; message: string; data: T }
export type FilterType = 'all' | 'active' | 'done'

// ======= 统计 =======
export interface DayStats { date: string; totalIceCream: number; totalCalories: number; totalDuration: number; completedCount: number }
export interface CompletionStats { totalTasks: number; doneTasks: number; completionRate: number; currentStreak: number; longestStreak: number }
export interface DashboardStats { completion: CompletionStats; sports: { totalMinutes: number; totalCalories: number; activeDays: number } }

// ======= 标签 =======
export type TagColor = 'gray' | 'red' | 'orange' | 'yellow' | 'green' | 'blue' | 'purple' | 'pink'
export interface Tag { id: number; name: string; color: TagColor }

// ======= 通知 =======
export interface Notification { id: number; type: string; title: string; content: string; taskId?: number; isRead: boolean; createdAt: string }
export interface NotificationListResponse { items: Notification[]; total: number; unreadCount: number }

// ======= 微信公众号 =======
export interface WxMpLoginRequest { code: string; state?: string }
export interface WxMpLoginResponse { token: TokenResponse; newUser: boolean; nickname?: string; avatarUrl?: string }
