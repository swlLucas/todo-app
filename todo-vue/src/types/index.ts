// ======= 认证 =======
export interface User {
  id: number
  username: string
  email: string
  avatarUrl?: string
  role: 'admin' | 'user' | 'guest'
}

export interface TokenStore {
  accessToken: string
  refreshToken: string
  user: User
}

export interface LoginRequest {
  username: string
  password: string
}

export interface RegisterRequest {
  username: string
  email: string
  password: string
  inviteCode?: string
}

export interface TokenResponse {
  accessToken: string
  refreshToken: string
  tokenType: string
  expiresIn: number
  user: User
}

export interface ForgotPasswordResponse {
  message: string
  resetUrl?: string
}

export interface WechatBindingStatus {
  bound: boolean
  nickname?: string
  avatarUrl?: string
}

// ======= 子任务 =======
export interface SubTask {
  id: number
  taskId: number
  text: string
  done: boolean
  sortOrder: number
  createdAt: string
  updatedAt: string
}

// ======= 任务 =======
export interface ImageItem {
  id: number
  url: string
  filename?: string
  size?: number
}

export interface LinkItem {
  id: number
  url: string
  title?: string
}

export interface AnimeInfo {
  id: number
  name: string
  coverUrl?: string
  siteUrl?: string
  weekday?: number
  currentEp: number
  totalEp?: number
  status: string
}

export interface Task {
  id: number
  text: string
  done: boolean
  taskDate: string | null
  animeId?: number
  anime?: AnimeInfo
  iceCream?: number
  isSports?: boolean
  sportType?: SportType
  calories?: number
  duration?: number
  priority?: TaskPriority
  sortOrder?: number
  remindAt?: string
  remindedAt?: string
  reminderEnabled?: boolean
  images: ImageItem[]
  links: LinkItem[]
  tags?: Tag[]
  createdAt: string
  updatedAt: string
}

export interface TaskListResponse {
  items: Task[]
  total: number
  page: number
  size: number
  totalPages: number
}

export interface TaskStats {
  total: number
  active: number
  done: number
}

export interface CreateTaskRequest {
  text: string
  done?: boolean
  taskDate?: string
  animeId?: number
  isSports?: boolean
  sportType?: SportType
  calories?: number
  duration?: number
  priority?: TaskPriority
  remindAt?: string
  reminderEnabled?: boolean
  images?: { url: string; filename?: string; size?: number }[]
  links?: { url: string; title?: string }[]
  tagIds?: number[]
}

export interface UpdateTaskRequest {
  text?: string
  done?: boolean
  taskDate?: string
  isSports?: boolean
  sportType?: SportType
  calories?: number
  duration?: number
  priority?: TaskPriority
  remindAt?: string
  reminderEnabled?: boolean
  images?: { url: string; filename?: string; size?: number }[]
  links?: { url: string; title?: string }[]
  tagIds?: number[]   // null 表示不动，[] 表示清空，[1,2] 替换
}

export type BulkAction = 'complete' | 'uncomplete' | 'delete' | 'change-date' | 'add-tag' | 'remove-tag'
export type TaskPriority = 'low' | 'medium' | 'high' | 'urgent'
export type SportType = 'running' | 'walking' | 'cycling' | 'strength' | 'swimming' | 'yoga' | 'ball' | 'other'

export interface BulkActionRequest {
  taskIds: number[]
  action: BulkAction
  newDate?: string
  tagId?: number
}

// ======= API =======
export interface ApiResponse<T> {
  code: number
  message: string
  data: T
}

export type FilterType = 'all' | 'active' | 'done'

// ======= 草稿图片 =======
export interface DraftImage {
  tempId: string
  dataUrl: string
  uploading: boolean
  url?: string
  filename?: string
  size?: number
}

// ======= 统计 =======
export interface DayStats {
  date: string
  totalIceCream: number
  totalCalories: number
  totalDuration: number
  completedCount: number
}

// ======= 动漫番表 =======
export type AnimeStatus = 'watching' | 'completed'

export interface Anime {
  id: number
  name: string
  coverUrl?: string
  siteUrl?: string
  weekday: number        // 1=周一 ... 7=周日
  currentEp: number
  totalEp?: number
  status: AnimeStatus
  remark?: string
  bgmSubjectId?: number
  createdAt: string
  updatedAt: string
}

export interface AnimeGrouped {
  [weekday: number]: Anime[]
}

export interface AnimeGroupedResponse {
  groups: AnimeGrouped
}

export interface AnimeSaveRequest {
  name: string
  coverUrl?: string
  siteUrl?: string
  weekday: number
  currentEp?: number
  totalEp?: number
  status?: AnimeStatus
  remark?: string
  bgmSubjectId?: number
}

export interface WatchOneResponse {
  anime: Anime
  task: Task
  autoArchived: boolean
}

// ======= 标签 =======
export type TagColor = 'gray' | 'red' | 'orange' | 'yellow' | 'green' | 'blue' | 'purple' | 'pink'

export const TAG_COLORS: TagColor[] = [
  'gray', 'red', 'orange', 'yellow', 'green', 'blue', 'purple', 'pink'
]

export interface Tag {
  id: number
  name: string
  color: TagColor
}

export interface TagSaveRequest {
  name: string
  color: TagColor
}

// ======= 任务模板 =======
export type RecurrenceType = 'daily' | 'weekly' | 'monthly'

export interface TaskTemplate {
  id: number
  name: string
  text: string
  isSports: boolean
  sportType?: SportType
  calories?: number
  duration?: number
  recurrenceType: RecurrenceType
  weekdays?: number[]   // 1=周一…7=周日
  dayOfMonth?: number
  createdAt: string
  updatedAt: string
}

export interface TemplateSaveRequest {
  name: string
  text: string
  isSports?: boolean
  sportType?: SportType
  calories?: number
  duration?: number
  recurrenceType: RecurrenceType
  weekdays?: number[]
  dayOfMonth?: number
}

export interface GenerateResult {
  generated: number
  tasks: Task[]
}

// ======= 数据导出/导入 =======
export interface ExportImage { url: string; filename?: string }
export interface ExportLink  { url: string; title?: string }
export interface ExportTask {
  text: string
  done: boolean
  taskDate: string | null
  isSports: boolean
  sportType?: SportType
  calories?: number
  duration?: number
  images: ExportImage[]
  links: ExportLink[]
  tags: string[]
  createdAt: string
}
export interface JsonExport {
  exportedAt: string
  version: number
  tasks: ExportTask[]
}
export interface ImportResult {
  imported: number
  tagsCreated: number
}

// ======= 全文搜索（v3.8） =======
export interface SearchResult {
  items: Task[]
  total: number
  query: string
  maxRank: number
}

// ======= 管理员 =======
export interface AdminUser {
  id: number
  username: string
  email: string
  avatarUrl?: string
  role: 'admin' | 'user' | 'guest'
  enabled: boolean
}

export interface AdminDashboardSummary {
  totalUsers: number
  enabledUsers: number
  disabledUsers: number
  totalTasks: number
  todayActiveUsers: number
}

export interface AdminBroadcastResult {
  sent: number
}

// ======= 邀请码 =======
export interface InviteCode {
  id: number
  code: string
  createdBy: number
  createdByUsername?: string
  usedBy?: number
  usedByUsername?: string
  expiresAt?: string
  usedAt?: string
  createdAt: string
  expired: boolean
  used: boolean
}

export interface GenerateInviteRequest {
  count: number
  expiresAt?: string
}

// ======= 审计日志 =======
export interface AuditLog {
  id: number
  userId?: number
  username?: string
  action: string
  entityType?: string
  entityId?: number
  detail?: string
  ip?: string
  createdAt: string
}

export interface AuditLogPage {
  records: AuditLog[]
  total: number
  current: number
  size: number
  pages: number
}

// ======= 统计看板 =======
export type StatsRange = '7d' | '30d' | '90d' | 'all'

export interface HeatmapDay {
  date: string
  count: number
}

export interface DailySports {
  date: string
  minutes: number
  calories: number
}

export interface SportTypeSummary {
  sportType: SportType
  totalMinutes: number
  totalCalories: number
  taskCount: number
}

export interface CompletionStats {
  totalTasks: number
  doneTasks: number
  completionRate: number
  currentStreak: number
  longestStreak: number
  heatmap: HeatmapDay[]
}

export interface SportsStats {
  totalMinutes: number
  totalCalories: number
  activeDays: number
  daily: DailySports[]
  byType?: SportTypeSummary[]
}

export interface AnimeStats {
  watching: number
  completed: number
  dropped: number
  plan: number
  totalEpisodesWatched: number
}

export interface DashboardStats {
  range: StatsRange
  sinceDate: string
  untilDate: string
  completion: CompletionStats
  sports: SportsStats
  anime: AnimeStats
}
