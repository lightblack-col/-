/**
 * 权限工具类
 */

// 获取token
export function getToken() {
  return localStorage.getItem('token')
}

// 设置token
export function setToken(token) {
  localStorage.setItem('token', token)
}

// 移除token
export function removeToken() {
  localStorage.removeItem('token')
  localStorage.removeItem('userInfo')
}

// 获取用户信息
export function getUserInfo() {
  const userInfo = localStorage.getItem('userInfo')
  return userInfo ? JSON.parse(userInfo) : null
}

// 设置用户信息
export function setUserInfo(userInfo) {
  localStorage.setItem('userInfo', JSON.stringify(userInfo))
}

const gradeOrder = {
  A1: 1,
  A2: 2,
  A3: 3,
  A4: 4,
  A5: 5,
  A6: 6,
  A7: 7,
  A8: 8,
  A9: 9
}

export function getGradeCode() {
  const userInfo = getUserInfo()
  return userInfo?.gradeCode || null
}

// 检查是否有权限
export function hasPermission(permission) {
  const userInfo = getUserInfo()
  if (!userInfo) {
    return false
  }

  // 超级管理员或拥有通配权限时直接放行
  if (userInfo.roles && userInfo.roles.includes('ADMIN')) {
    return true
  }
  if (userInfo.permissions && userInfo.permissions.includes('*')) {
    return true
  }

  if (!userInfo.permissions) {
    return false
  }
  return userInfo.permissions.includes(permission)
}

// 检查是否有角色
export function hasRole(role) {
  const userInfo = getUserInfo()
  if (!userInfo || !userInfo.roles) {
    return false
  }
  return userInfo.roles.includes(role)
}

export function hasGradeAtLeast(requiredGrade) {
  const current = getGradeCode()
  if (!current || !requiredGrade) {
    return false
  }
  const currentRank = gradeOrder[current] || 0
  const requiredRank = gradeOrder[requiredGrade] || 0
  return currentRank >= requiredRank
}

export function hasExactGrade(grade) {
  return getGradeCode() === grade
}

