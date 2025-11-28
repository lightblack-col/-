const API_BASE = '/api'

const state = {
  user: null,
  metrics: {
    total: 0,
    active: 0,
    idle: 0,
    repairing: 0
  },
  todos: [],
  approvals: [],
  assets: []
}

const selectors = {
  metrics: {
    total: document.querySelector('[data-field="total"]'),
    active: document.querySelector('[data-field="active"]'),
    idle: document.querySelector('[data-field="idle"]'),
    repairing: document.querySelector('[data-field="repairing"]')
  },
  userBlock: document.getElementById('userBlock'),
  todoList: document.getElementById('todoList'),
  approvalList: document.getElementById('approvalList'),
  assetList: document.getElementById('assetList'),
  refreshBtn: document.getElementById('refreshBtn'),
  quickGrid: document.getElementById('quickGrid')
}

async function fetchJSON(url, options = {}) {
  const res = await fetch(url, {
    credentials: 'include',
    headers: {
      'Content-Type': 'application/json'
    },
    ...options
  })
  if (!res.ok) {
    throw new Error(`请求失败：${res.status}`)
  }
  return res.json()
}

async function loadUserInfo() {
  try {
    const data = await fetchJSON(`${API_BASE}/auth/profile`)
    if (data?.code === 200) {
      state.user = data.data
      selectors.userBlock.textContent = `您好，${state.user.realName || state.user.username}`
    }
  } catch (error) {
    selectors.userBlock.textContent = '您好，访客'
  }
}

function pickTagType(status) {
  switch (status) {
    case '等待处理':
    case '待审批':
    case '待投票':
      return 'warning'
    case '已通过':
    case '已完成':
      return 'success'
    case '已驳回':
    case '已拒绝':
      return 'danger'
    default:
      return ''
  }
}

async function loadDashboard() {
  try {
    const data = await fetchJSON(`${API_BASE}/dashboard/overview`)
    if (data?.code === 200) {
      const overview = data.data
      state.metrics = {
        total: overview.totalAsset || 0,
        active: overview.activeAsset || 0,
        idle: overview.idleAsset || 0,
        repairing: overview.repairingAsset || 0
      }
      updateMetrics()
    }
  } catch (error) {
    console.warn('加载仪表盘数据失败', error)
  }
}

async function loadTodos() {
  try {
    const data = await fetchJSON(`${API_BASE}/todo/summary`)
    if (data?.code === 200) {
      state.todos = data.data?.groups?.flatMap(group =>
        group.items.map(item => ({
          id: item.id,
          title: item.title,
          desc: `${group.name} · ${item.deadline || '尽快处理'}`
        }))
      ).slice(0, 4) || []
      updateTodos()
    }
  } catch (error) {
    console.warn('加载待办失败', error)
    state.todos = []
    updateTodos()
  }
}

async function loadApprovals() {
  try {
    const data = await fetchJSON(`${API_BASE}/approval/tasks`)
    if (data?.code === 200) {
      const pending = data.data?.pendingTasks || data.data?.tasks || data.data || []
      state.approvals = pending.slice(0, 4).map(item => ({
        id: item.businessId || item.id,
        title: item.title || item.businessTitle || '审批事项',
        module: item.moduleName || item.module || '审批',
        status: item.statusText || item.status || '待审批',
        submitter: item.initiatorName || item.applicantName || '',
        submittedAt: item.createTime || item.submitTime
      }))
      updateApprovals()
    }
  } catch (error) {
    console.warn('加载审批失败', error)
    state.approvals = []
    updateApprovals()
  }
}

async function loadAssets() {
  try {
    const data = await fetchJSON(`${API_BASE}/asset/ledger/list?pageNum=1&pageSize=5`)
    if (data?.code === 200) {
      state.assets = data.data?.records?.map(item => ({
        id: item.assetId,
        name: item.assetName,
        category: item.categoryName,
        status: item.statusText,
        updatedAt: item.lastOperateTime
      })) || []
      updateAssets()
    }
  } catch (error) {
    console.warn('加载资产动态失败', error)
    state.assets = []
    updateAssets()
  }
}

function updateMetrics() {
  Object.entries(state.metrics).forEach(([key, value]) => {
    if (selectors.metrics[key]) {
      selectors.metrics[key].textContent = value
    }
  })
}

function updateTodos() {
  const { todoList } = selectors
  todoList.innerHTML = ''
  if (!state.todos.length) {
    const li = document.createElement('li')
    li.className = 'empty'
    li.textContent = '暂无待办，保持高效~'
    todoList.appendChild(li)
    return
  }
  state.todos.forEach(item => {
    const li = document.createElement('li')
    li.className = 'todo-item'
    li.innerHTML = `
      <div>
        <div class="title">${item.title}</div>
        <div class="desc">${item.desc}</div>
      </div>
      <span class="tag">待处理</span>
    `
    todoList.appendChild(li)
  })
}

function updateApprovals() {
  const { approvalList } = selectors
  approvalList.innerHTML = ''
  if (!state.approvals.length) {
    const li = document.createElement('li')
    li.className = 'empty'
    li.textContent = '暂无审批，请稍后刷新'
    approvalList.appendChild(li)
    return
  }
  state.approvals.forEach(item => {
    const li = document.createElement('li')
    li.className = 'todo-item'
    const tagClass = pickTagType(item.status)
    li.innerHTML = `
      <div>
        <div class="title">${item.title}</div>
        <div class="desc">${item.module} · ${item.submitter || '系统'} · ${item.submittedAt || '刚刚'}</div>
      </div>
      <span class="tag ${tagClass}">${item.status}</span>
    `
    approvalList.appendChild(li)
  })
}

function updateAssets() {
  const { assetList } = selectors
  assetList.innerHTML = ''
  if (!state.assets.length) {
    const li = document.createElement('li')
    li.className = 'empty'
    li.textContent = '暂无最新动态'
    assetList.appendChild(li)
    return
  }
  state.assets.forEach(item => {
    const li = document.createElement('li')
    li.className = 'asset-item'
    li.innerHTML = `
      <div class="content">
        <div class="name">${item.name}</div>
        <div class="meta">${item.category || ''} · 更新于 ${item.updatedAt || '未知'}</div>
      </div>
      <span class="tag status">${item.status || '在用'}</span>
    `
    assetList.appendChild(li)
  })
}

async function init() {
  await Promise.all([loadUserInfo(), loadDashboard(), loadTodos(), loadApprovals(), loadAssets()])
}

selectors.refreshBtn.addEventListener('click', () => {
  selectors.refreshBtn.setAttribute('disabled', 'disabled')
  selectors.refreshBtn.textContent = '刷新中...'
  init().finally(() => {
    selectors.refreshBtn.removeAttribute('disabled')
    selectors.refreshBtn.textContent = '刷新'
  })
})

selectors.quickGrid.addEventListener('click', (event) => {
  const target = event.target.closest('.quick-item')
  if (target?.dataset?.link) {
    window.location.href = target.dataset.link
  }
})

init()

