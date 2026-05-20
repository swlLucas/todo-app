<template>
  <div style="min-height:100vh;">
    <div class="container-fluid py-4 px-4" style="max-width:960px;">

      <!-- 导航 -->
      <nav class="masthead-admin glass-strong" style="border-radius:var(--radius-lg);">
        <div class="d-flex align-items-center gap-2">
          <i class="bi bi-shield-check" style="color:var(--accent);font-size:18px;"></i>
          <span class="font-head" style="font-weight:800;letter-spacing:.1em;">管理后台</span>
        </div>
        <div class="ms-auto d-flex align-items-center gap-3">
          <span class="font-mono" style="font-size:12px;color:var(--ink-3);">
            <i class="bi bi-person me-1"></i>{{ authStore.currentUser?.username }}
          </span>
          <RouterLink to="/" class="btn btn-sm btn-outline-dark">
            <i class="bi bi-arrow-left me-1"></i>返回
          </RouterLink>
        </div>
      </nav>

      <!-- 统计行 -->
      <div class="row g-3 mb-4">
        <div class="col-6 col-md-3">
          <div class="card border-0 shadow-sm">
            <div class="card-body p-3">
              <div class="font-mono mb-1" style="font-size:10px;letter-spacing:.1em;color:var(--ink-3);">总用户</div>
              <div style="font-size:2rem;font-weight:700;font-family:var(--font-head);color:var(--ink);">{{ dashboard?.totalUsers ?? users.length }}</div>
            </div>
          </div>
        </div>
        <div class="col-6 col-md-3">
          <div class="card border-0 shadow-sm">
            <div class="card-body p-3">
              <div class="font-mono mb-1" style="font-size:10px;letter-spacing:.1em;color:var(--ink-3);">总任务</div>
              <div style="font-size:2rem;font-weight:700;font-family:var(--font-head);color:var(--accent);">
                {{ dashboard?.totalTasks ?? '—' }}
              </div>
            </div>
          </div>
        </div>
        <div class="col-6 col-md-3">
          <div class="card border-0 shadow-sm">
            <div class="card-body p-3">
              <div class="font-mono mb-1" style="font-size:10px;letter-spacing:.1em;color:var(--ink-3);">今日活跃</div>
              <div style="font-size:2rem;font-weight:700;font-family:var(--font-head);color:#e05c5c;">
                {{ dashboard?.todayActiveUsers ?? '—' }}
              </div>
            </div>
          </div>
        </div>
        <div class="col-6 col-md-3">
          <div class="card border-0 shadow-sm">
            <div class="card-body p-3">
              <div class="font-mono mb-1" style="font-size:10px;letter-spacing:.1em;color:var(--ink-3);">邀请码</div>
              <div style="font-size:2rem;font-weight:700;font-family:var(--font-head);color:var(--ink);">
                {{ inviteCodes.filter(c => !c.used && !c.expired).length }}
              </div>
            </div>
          </div>
        </div>
      </div>

      <!-- ===== 系统通知 ===== -->
      <div class="card border-0 shadow-sm mb-4">
        <div class="card-header py-3">
          <span style="font-weight:600;font-size:14px;">
            <i class="bi bi-megaphone me-2" style="color:var(--accent);"></i>系统通知广播
          </span>
        </div>
        <div class="card-body p-4">
          <div class="row g-3">
            <div class="col-12 col-md-4">
              <label class="font-mono mb-1" style="font-size:10px;color:var(--ink-3);display:block;">标题</label>
              <input v-model="broadcastTitle" class="form-control form-control-sm" maxlength="80" placeholder="系统通知" />
            </div>
            <div class="col-12 col-md-8">
              <label class="font-mono mb-1" style="font-size:10px;color:var(--ink-3);display:block;">内容</label>
              <textarea v-model="broadcastContent" class="form-control form-control-sm" rows="3" maxlength="500" placeholder="将发送给所有启用用户"></textarea>
            </div>
          </div>
          <div class="d-flex align-items-center justify-content-between gap-3 mt-3 flex-wrap">
            <span class="font-mono" style="font-size:12px;color:var(--ink-3);">{{ broadcastMsg }}</span>
            <button class="btn btn-sm btn-dark" :disabled="broadcasting || !broadcastTitle || !broadcastContent" @click="sendBroadcast">
              <span v-if="broadcasting" class="spinner-border spinner-border-sm me-1"></span>
              发送广播
            </button>
          </div>
        </div>
      </div>

      <!-- ===== 用户列表 ===== -->
      <div class="card border-0 shadow-sm mb-4">
        <div class="card-header d-flex align-items-center justify-content-between py-3">
          <span style="font-weight:600;font-size:14px;">
            <i class="bi bi-people me-2" style="color:var(--accent);"></i>用户列表
          </span>
          <button class="btn btn-sm btn-outline-dark" :disabled="loading" @click="loadUsers">
            <span v-if="loading" class="spinner-border spinner-border-sm me-1"></span>
            <i v-else class="bi bi-arrow-clockwise me-1"></i>刷新
          </button>
        </div>
        <div class="card-body p-0">
          <div v-if="loading" class="text-center py-5">
            <div class="spinner-border" style="color:var(--accent);"></div>
          </div>
          <div v-else class="table-responsive">
            <table class="admin-table w-100">
              <thead>
                <tr>
                  <th>ID</th>
                  <th>用户名</th>
                  <th>邮箱</th>
                  <th>角色</th>
                  <th>状态</th>
                  <th style="text-align:right;">操作</th>
                </tr>
              </thead>
              <tbody>
                <tr v-for="user in users" :key="user.id"
                    :class="{ 'row-me': user.id === authStore.currentUser?.id, 'row-disabled': !user.enabled }">
                  <td class="font-mono" style="color:var(--ink-3);font-size:12px;">{{ user.id }}</td>
                  <td>
                    <span style="font-weight:500;">{{ user.username }}</span>
                    <span v-if="user.id === authStore.currentUser?.id"
                          class="font-mono ms-2" style="font-size:10px;color:var(--ink-3);">（我）</span>
                  </td>
                  <td style="color:var(--ink-2);font-size:13px;">{{ user.email }}</td>
                  <td>
                    <span class="role-badge"
                          :class="user.role === 'admin' ? 'role-admin' : user.role === 'user' ? 'role-user' : 'role-guest'">
                      {{ user.role === 'admin' ? 'ADMIN' : user.role === 'user' ? 'USER' : 'GUEST' }}
                    </span>
                  </td>
                  <td>
                    <span :class="user.enabled ? 'status-enabled' : 'status-disabled'">
                      {{ user.enabled ? '正常' : '已禁用' }}
                    </span>
                  </td>
                  <td style="text-align:right;">
                    <template v-if="user.id !== authStore.currentUser?.id">
                      <div class="d-flex align-items-center justify-content-end gap-2">
                        <select class="role-select"
                                :disabled="updating === user.id"
                                :value="user.role"
                                @change="setRole(user, ($event.target as HTMLSelectElement).value as 'admin'|'user'|'guest')">
                          <option value="admin">ADMIN</option>
                          <option value="user">USER</option>
                          <option value="guest">GUEST</option>
                        </select>
                        <button v-if="user.enabled"
                                class="btn btn-xs btn-outline-danger"
                                :disabled="updating === user.id"
                                @click="toggleEnabled(user)">禁用</button>
                        <button v-else
                                class="btn btn-xs btn-outline-accent"
                                :disabled="updating === user.id"
                                @click="toggleEnabled(user)">启用</button>
                        <span v-if="updating === user.id" class="spinner-border spinner-border-sm" style="width:12px;height:12px;"></span>
                      </div>
                    </template>
                    <span v-else style="font-size:12px;color:var(--ink-3);">—</span>
                  </td>
                </tr>
              </tbody>
            </table>
          </div>
          <div v-if="!loading && !users.length" class="text-center py-5" style="color:var(--ink-3);">暂无用户数据</div>
        </div>
      </div>

      <!-- ===== 注册设置 ===== -->
      <div class="card border-0 shadow-sm mb-4">
        <div class="card-header py-3">
          <span style="font-weight:600;font-size:14px;">
            <i class="bi bi-person-plus me-2" style="color:var(--accent);"></i>注册设置
          </span>
        </div>
        <div class="card-body p-4">
          <div class="d-flex align-items-center justify-content-between gap-4 flex-wrap mb-3">
            <div>
              <div style="font-size:14px;font-weight:500;color:var(--ink);">开放公开注册</div>
              <div style="font-size:12px;color:var(--ink-3);margin-top:4px;">关闭后新用户无法自行创建账号</div>
            </div>
            <div class="d-flex align-items-center gap-3">
              <span :class="regOpen ? 'reg-status-open' : 'reg-status-closed'">{{ regOpen ? '已开放' : '已关闭' }}</span>
              <button class="btn btn-sm"
                      :class="regOpen ? 'btn-outline-danger' : 'btn-outline-accent'"
                      :disabled="regUpdating"
                      @click="toggleRegistration">
                <span v-if="regUpdating" class="spinner-border spinner-border-sm me-1"></span>
                {{ regOpen ? '关闭注册' : '开放注册' }}
              </button>
            </div>
          </div>
          <div class="d-flex align-items-center justify-content-between gap-4 flex-wrap">
            <div>
              <div style="font-size:14px;font-weight:500;color:var(--ink);">强制邀请码注册</div>
              <div style="font-size:12px;color:var(--ink-3);margin-top:4px;">开启后注册必须提供有效邀请码</div>
            </div>
            <div class="d-flex align-items-center gap-3">
              <span :class="inviteRequired ? 'reg-status-closed' : 'reg-status-open'">
                {{ inviteRequired ? '必填邀请码' : '无需邀请码' }}
              </span>
              <button class="btn btn-sm"
                      :class="inviteRequired ? 'btn-outline-danger' : 'btn-outline-accent'"
                      :disabled="regUpdating"
                      @click="toggleInviteRequired">
                <span v-if="regUpdating" class="spinner-border spinner-border-sm me-1"></span>
                {{ inviteRequired ? '关闭邀请码' : '开启邀请码' }}
              </button>
            </div>
          </div>
        </div>
      </div>

      <!-- ===== 邀请码管理 ===== -->
      <div class="card border-0 shadow-sm mb-4">
        <div class="card-header d-flex align-items-center justify-content-between py-3">
          <span style="font-weight:600;font-size:14px;">
            <i class="bi bi-ticket-perforated me-2" style="color:var(--accent);"></i>邀请码管理
          </span>
          <div class="d-flex gap-2">
            <button class="btn btn-sm btn-outline-dark" @click="loadInviteCodes">
              <i class="bi bi-arrow-clockwise me-1"></i>刷新
            </button>
            <button class="btn btn-sm btn-outline-accent" @click="showGenForm = !showGenForm">
              <i class="bi bi-plus me-1"></i>生成邀请码
            </button>
          </div>
        </div>

        <!-- 生成表单 -->
        <div v-if="showGenForm" class="px-4 pt-3 pb-1 border-bottom" style="border-color:var(--border)!important;background:rgba(37,99,235,.03);">
          <div class="d-flex align-items-center gap-3 flex-wrap">
            <div>
              <label class="font-mono mb-1" style="font-size:10px;color:var(--ink-3);display:block;">数量</label>
              <input v-model.number="genCount" type="number" min="1" max="20"
                     class="form-control form-control-sm" style="width:70px;" />
            </div>
            <div>
              <label class="font-mono mb-1" style="font-size:10px;color:var(--ink-3);display:block;">过期时间（可选）</label>
              <input v-model="genExpiry" type="datetime-local"
                     class="form-control form-control-sm" style="width:180px;" />
            </div>
            <div style="padding-top:20px;">
              <button class="btn btn-sm btn-dark" :disabled="generating" @click="generateCodes">
                <span v-if="generating" class="spinner-border spinner-border-sm me-1"></span>
                生成
              </button>
            </div>
          </div>
        </div>

        <div class="card-body p-0">
          <div v-if="inviteLoading" class="text-center py-4">
            <div class="spinner-border" style="color:var(--accent);"></div>
          </div>
          <div v-else-if="!inviteCodes.length" class="text-center py-5" style="color:var(--ink-3);font-size:13px;">
            暂无邀请码
          </div>
          <div v-else class="table-responsive">
            <table class="admin-table w-100">
              <thead>
                <tr>
                  <th>邀请码</th>
                  <th>状态</th>
                  <th>使用者</th>
                  <th>过期时间</th>
                  <th>创建时间</th>
                  <th style="text-align:right;">操作</th>
                </tr>
              </thead>
              <tbody>
                <tr v-for="code in inviteCodes" :key="code.id">
                  <td>
                    <code class="font-mono" style="font-size:12px;color:var(--accent);letter-spacing:.05em;">
                      {{ code.code }}
                    </code>
                    <button class="btn btn-xs ms-2" style="padding:0 4px;font-size:11px;"
                            @click="copyCode(code.code)">
                      <i class="bi bi-copy"></i>
                    </button>
                  </td>
                  <td>
                    <span v-if="code.used" class="invite-badge invite-used">已使用</span>
                    <span v-else-if="code.expired" class="invite-badge invite-expired">已过期</span>
                    <span v-else class="invite-badge invite-valid">有效</span>
                  </td>
                  <td style="font-size:13px;color:var(--ink-2);">{{ code.usedByUsername ?? '—' }}</td>
                  <td style="font-size:12px;color:var(--ink-3);">{{ code.expiresAt ? fmtDt(code.expiresAt) : '永不过期' }}</td>
                  <td style="font-size:12px;color:var(--ink-3);">{{ fmtDt(code.createdAt) }}</td>
                  <td style="text-align:right;">
                    <button v-if="!code.used"
                            class="btn btn-xs btn-outline-danger"
                            @click="revokeCode(code)">撤销</button>
                    <span v-else style="font-size:12px;color:var(--ink-3);">—</span>
                  </td>
                </tr>
              </tbody>
            </table>
          </div>
        </div>
      </div>

      <!-- ===== 审计日志 ===== -->
      <div class="card border-0 shadow-sm mb-4">
        <div class="card-header d-flex align-items-center justify-content-between py-3 flex-wrap gap-2">
          <span style="font-weight:600;font-size:14px;">
            <i class="bi bi-journal-text me-2" style="color:var(--accent);"></i>审计日志
          </span>
          <div class="d-flex align-items-center gap-2 flex-wrap">
            <select v-model="auditFilter" class="role-select" @change="loadAuditLogs(1)">
              <option value="">全部操作</option>
              <option value="LOGIN">登录</option>
              <option value="LOGIN_FAIL">登录失败</option>
              <option value="REGISTER">注册</option>
              <option value="USER_DISABLE">禁用账户</option>
              <option value="USER_ENABLE">启用账户</option>
            </select>
            <button class="btn btn-sm btn-outline-dark" @click="loadAuditLogs(1)">
              <i class="bi bi-arrow-clockwise me-1"></i>刷新
            </button>
          </div>
        </div>
        <div class="card-body p-0">
          <div v-if="auditLoading" class="text-center py-4">
            <div class="spinner-border" style="color:var(--accent);"></div>
          </div>
          <div v-else-if="!auditLogs.length" class="text-center py-5" style="color:var(--ink-3);font-size:13px;">
            暂无日志记录
          </div>
          <div v-else class="table-responsive">
            <table class="admin-table w-100">
              <thead>
                <tr>
                  <th>时间</th>
                  <th>操作者</th>
                  <th>动作</th>
                  <th>对象</th>
                  <th>IP</th>
                </tr>
              </thead>
              <tbody>
                <tr v-for="log in auditLogs" :key="log.id">
                  <td class="font-mono" style="font-size:11px;color:var(--ink-3);white-space:nowrap;">{{ fmtDt(log.createdAt) }}</td>
                  <td style="font-size:13px;">
                    <span v-if="log.username">{{ log.username }}</span>
                    <span v-else style="color:var(--ink-3);">—</span>
                  </td>
                  <td>
                    <span class="action-badge" :class="actionClass(log.action)">{{ log.action }}</span>
                  </td>
                  <td style="font-size:12px;color:var(--ink-3);">
                    {{ log.entityType ? `${log.entityType}#${log.entityId}` : '—' }}
                  </td>
                  <td class="font-mono" style="font-size:11px;color:var(--ink-3);">{{ log.ip ?? '—' }}</td>
                </tr>
              </tbody>
            </table>
          </div>
          <!-- 分页 -->
          <div v-if="auditTotal > auditSize" class="d-flex justify-content-center align-items-center gap-2 py-3">
            <button class="btn btn-sm btn-outline-dark"
                    :disabled="auditPage <= 1"
                    @click="loadAuditLogs(auditPage - 1)">
              <i class="bi bi-chevron-left"></i>
            </button>
            <span class="font-mono" style="font-size:12px;color:var(--ink-3);">
              第 {{ auditPage }} / {{ Math.ceil(auditTotal / auditSize) }} 页
            </span>
            <button class="btn btn-sm btn-outline-dark"
                    :disabled="auditPage >= Math.ceil(auditTotal / auditSize)"
                    @click="loadAuditLogs(auditPage + 1)">
              <i class="bi bi-chevron-right"></i>
            </button>
          </div>
        </div>
      </div>

    </div>
  </div>
</template>

<script setup lang="ts">
import { ref, onMounted } from 'vue'
import { RouterLink } from 'vue-router'
import { useAuthStore } from '@/stores/auth'
import { adminApi } from '@/api/admin'
import { inviteCodeApi } from '@/api/inviteCode'
import { auditApi } from '@/api/audit'
import type { AdminDashboardSummary, AdminUser, InviteCode, AuditLog } from '@/types'

const authStore   = useAuthStore()
const users       = ref<AdminUser[]>([])
const dashboard   = ref<AdminDashboardSummary | null>(null)
const loading     = ref(false)
const updating    = ref<number | null>(null)
const regOpen     = ref(true)
const inviteRequired = ref(false)
const regUpdating = ref(false)

// 邀请码
const inviteCodes  = ref<InviteCode[]>([])
const inviteLoading = ref(false)
const showGenForm  = ref(false)
const genCount     = ref(1)
const genExpiry    = ref('')
const generating   = ref(false)

// 审计日志
const auditLogs   = ref<AuditLog[]>([])
const auditLoading = ref(false)
const auditPage   = ref(1)
const auditSize   = 50
const auditTotal  = ref(0)
const auditFilter = ref('')

// 系统通知
const broadcastTitle = ref('')
const broadcastContent = ref('')
const broadcasting = ref(false)
const broadcastMsg = ref('')

async function loadUsers() {
  loading.value = true
  try {
    const [userList, regStatus, dashboardSummary] = await Promise.all([
      adminApi.listUsers(),
      adminApi.getRegistrationStatus(),
      adminApi.dashboard(),
    ])
    users.value = userList
    regOpen.value = regStatus.open
    inviteRequired.value = regStatus.inviteRequired
    dashboard.value = dashboardSummary
  } finally {
    loading.value = false
  }
}

async function setRole(user: AdminUser, role: 'admin' | 'user' | 'guest') {
  if (!confirm(`确定将「${user.username}」的角色改为 ${role}？`)) return
  updating.value = user.id
  try {
    await adminApi.updateRole(user.id, role)
    user.role = role
  } finally {
    updating.value = null
  }
}

async function toggleEnabled(user: AdminUser) {
  const action = user.enabled ? '禁用' : '启用'
  if (!confirm(`确定${action}账户「${user.username}」？`)) return
  updating.value = user.id
  try {
    if (user.enabled) {
      await adminApi.disableUser(user.id)
      user.enabled = false
    } else {
      await adminApi.enableUser(user.id)
      user.enabled = true
    }
  } finally {
    updating.value = null
  }
}

async function toggleRegistration() {
  regUpdating.value = true
  try {
    await adminApi.setRegistrationStatus({ open: !regOpen.value })
    regOpen.value = !regOpen.value
  } finally {
    regUpdating.value = false
  }
}

async function toggleInviteRequired() {
  regUpdating.value = true
  try {
    await adminApi.setRegistrationStatus({ inviteRequired: !inviteRequired.value })
    inviteRequired.value = !inviteRequired.value
  } finally {
    regUpdating.value = false
  }
}

// ---- 邀请码 ----
async function loadInviteCodes() {
  inviteLoading.value = true
  try {
    inviteCodes.value = await inviteCodeApi.list()
  } finally {
    inviteLoading.value = false
  }
}

async function generateCodes() {
  generating.value = true
  try {
    const newCodes = await inviteCodeApi.generate({
      count: genCount.value,
      expiresAt: genExpiry.value ? new Date(genExpiry.value).toISOString() : undefined,
    })
    inviteCodes.value = [...newCodes, ...inviteCodes.value]
    showGenForm.value = false
    genCount.value = 1
    genExpiry.value = ''
  } finally {
    generating.value = false
  }
}

async function revokeCode(code: InviteCode) {
  if (!confirm(`确定撤销邀请码 ${code.code}？`)) return
  await inviteCodeApi.revoke(code.id)
  inviteCodes.value = inviteCodes.value.filter(c => c.id !== code.id)
}

async function copyCode(code: string) {
  await navigator.clipboard.writeText(code).catch(() => {})
}

// ---- 审计日志 ----
async function loadAuditLogs(page = 1) {
  auditLoading.value = true
  auditPage.value = page
  try {
    const result = await auditApi.list({
      action: auditFilter.value || undefined,
      page,
      size: auditSize,
    })
    auditLogs.value = result.records
    auditTotal.value = result.total
  } finally {
    auditLoading.value = false
  }
}

async function sendBroadcast() {
  if (!confirm(`确定向所有启用用户发送「${broadcastTitle.value}」？`)) return
  broadcasting.value = true
  broadcastMsg.value = ''
  try {
    const result = await adminApi.broadcast(broadcastTitle.value, broadcastContent.value)
    broadcastMsg.value = `已发送给 ${result.sent} 位用户`
    broadcastTitle.value = ''
    broadcastContent.value = ''
  } catch (e) {
    broadcastMsg.value = e instanceof Error ? e.message : '广播发送失败'
  } finally {
    broadcasting.value = false
  }
}

// ---- 工具 ----
function fmtDt(dt: string) {
  if (!dt) return '—'
  return new Date(dt).toLocaleString('zh-CN', {
    month: '2-digit', day: '2-digit',
    hour: '2-digit', minute: '2-digit',
  })
}

function actionClass(action: string) {
  if (action === 'LOGIN_FAIL') return 'action-fail'
  if (action === 'LOGIN') return 'action-ok'
  if (action === 'REGISTER') return 'action-info'
  if (action === 'USER_DISABLE') return 'action-warn'
  return 'action-default'
}

onMounted(() => {
  loadUsers()
  loadInviteCodes()
  loadAuditLogs()
})
</script>

<style scoped>
.font-mono { font-family: var(--font-mono) !important; }

.masthead-admin {
  display: flex; align-items: center;
  padding: 14px 20px; margin-bottom: 24px;
  background: rgba(255,255,255,.95); backdrop-filter: blur(12px);
  border: 1px solid var(--border); border-radius: 12px;
}

/* 表格 */
.admin-table { border-collapse: collapse; }
.admin-table th {
  padding: 10px 16px; font-size: 11px; font-family: var(--font-mono);
  letter-spacing: .08em; color: var(--ink-3);
  border-bottom: 1px solid var(--border); font-weight: 500; white-space: nowrap;
}
.admin-table td { padding: 12px 16px; font-size: 13px; color: var(--ink); border-bottom: 1px solid var(--border); }
.admin-table tr:last-child td { border-bottom: none; }
.admin-table tr:hover td { background: var(--bg2); }
.row-me td { background: rgba(37,99,235,.03) !important; }
.row-disabled td { opacity: .55; }

/* 角色徽章 */
.role-badge { font-family: var(--font-mono); font-size: 10px; letter-spacing: .08em; padding: 2px 8px; border-radius: 4px; border: 1px solid; }
.role-admin { color: var(--accent); border-color: rgba(37,99,235,.3); background: rgba(37,99,235,.08); }
.role-user  { color: #7ea8f8; border-color: rgba(126,168,248,.3); background: rgba(126,168,248,.07); }
.role-guest { color: var(--ink-3); border-color: var(--border); background: transparent; }

/* 用户状态 */
.status-enabled  { font-size: 11px; font-family: var(--font-mono); color: var(--accent); }
.status-disabled { font-size: 11px; font-family: var(--font-mono); color: #e05c5c; }

/* 邀请码状态 */
.invite-badge { font-size: 10px; font-family: var(--font-mono); letter-spacing: .06em; padding: 2px 6px; border-radius: 4px; border: 1px solid; }
.invite-valid   { color: var(--accent); border-color: rgba(37,99,235,.3); background: rgba(37,99,235,.08); }
.invite-used    { color: var(--ink-3); border-color: var(--border); background: transparent; }
.invite-expired { color: #e05c5c; border-color: rgba(224,92,92,.3); background: rgba(224,92,92,.06); }

/* 审计动作 */
.action-badge { font-size: 10px; font-family: var(--font-mono); letter-spacing: .06em; padding: 2px 6px; border-radius: 4px; border: 1px solid; }
.action-ok      { color: var(--accent); border-color: rgba(37,99,235,.3); background: rgba(37,99,235,.06); }
.action-fail    { color: #e05c5c; border-color: rgba(224,92,92,.3); background: rgba(224,92,92,.06); }
.action-info    { color: #7ea8f8; border-color: rgba(126,168,248,.3); background: rgba(126,168,248,.06); }
.action-warn    { color: #f0a045; border-color: rgba(240,160,69,.3); background: rgba(240,160,69,.06); }
.action-default { color: var(--ink-3); border-color: var(--border); background: transparent; }

/* 角色下拉 */
.role-select { font-size: 12px; font-family: var(--font-mono); padding: 3px 8px; border-radius: 6px; border: 1px solid var(--border); background: rgba(255,255,255,.8); color: var(--ink-2); cursor: pointer; }
.role-select:disabled { opacity: .5; cursor: not-allowed; }

/* 注册状态 */
.reg-status-open   { font-size: 12px; font-family: var(--font-mono); color: var(--accent); letter-spacing: .06em; }
.reg-status-closed { font-size: 12px; font-family: var(--font-mono); color: #e05c5c; letter-spacing: .06em; }

/* 按钮 */
.btn-xs { font-size: 11px; padding: 2px 8px; }
.btn-outline-accent {
  color: var(--accent); border: 1px solid rgba(37,99,235,.3);
  background: transparent; border-radius: 6px; cursor: pointer;
  transition: background .15s; font-family: var(--font-ui);
}
.btn-outline-accent:hover { background: rgba(37,99,235,.08); }
.btn-outline-accent:disabled { opacity: .5; cursor: not-allowed; }
</style>
