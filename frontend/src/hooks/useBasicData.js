import { ref } from 'vue'
import categoryApi from '@/api/category'
import deptApi from '@/api/dept'
import userApi from '@/api/user'
import assetApi from '@/api/asset'

const categoryListRef = ref([])
const categoryMapRef = ref(new Map())
const deptListRef = ref([])
const deptMapRef = ref(new Map())
const userListRef = ref([])
const userMapRef = ref(new Map())
const assetListRef = ref([])
const assetMapRef = ref(new Map())

let loadingPromise = null

const safeNumber = (value) => {
  const num = Number(value)
  return Number.isNaN(num) ? undefined : num
}

const flattenDeptTree = (tree = [], list = [], map = new Map()) => {
  tree.forEach(item => {
    const id = safeNumber(item.id)
    if (id !== undefined) {
      map.set(id, item.deptName || item.dept_name || item.name || '')
      list.push({
        id,
        parentId: safeNumber(item.parentId),
        name: item.deptName || item.dept_name || item.name || ''
      })
    }
    if (item.children && item.children.length) {
      flattenDeptTree(item.children, list, map)
    }
  })
  return { list, map }
}

const fetchBasicData = async () => {
  const [categoryRes, deptRes, userRes, assetRes] = await Promise.all([
    categoryApi.getCategoryList().catch((err) => {
      console.error('加载分类数据失败:', err)
      return { code: 500, data: [] }
    }),
    deptApi.getDeptTree().catch((err) => {
      console.error('加载部门数据失败:', err)
      return { code: 500, data: [] }
    }),
    userApi.getUserList({ pageNum: 1, pageSize: 1000 }).catch((err) => {
      console.error('加载用户数据失败:', err)
      return { code: 500, data: { list: [] } }
    }),
    assetApi.getAssetList({ pageNum: 1, pageSize: 1000 }).catch((err) => {
      console.error('加载资产数据失败:', err)
      return { code: 500, data: { list: [] } }
    })
  ])

  const categories = Array.isArray(categoryRes.data) ? categoryRes.data : []
  const categoryMap = new Map()
  categories.forEach(item => {
    const id = safeNumber(item.id)
    if (id !== undefined) {
      categoryMap.set(id, item.categoryName || item.name || '')
    }
  })
  categoryListRef.value = categories
  categoryMapRef.value = categoryMap

  const deptTree = Array.isArray(deptRes.data) ? deptRes.data : []
  const { list: deptList, map: deptMap } = flattenDeptTree(deptTree, [], new Map())
  deptListRef.value = deptList
  deptMapRef.value = deptMap
  
  // 调试信息
  if (deptRes.code !== 200) {
    console.warn('部门数据加载失败，状态码:', deptRes.code, '错误信息:', deptRes.message || deptRes.data)
  } else {
    console.log('部门数据加载成功，部门数量:', deptList.length, '映射大小:', deptMap.size)
  }

  const users = Array.isArray(userRes?.data?.list) ? userRes.data.list : []
  const userMap = new Map()
  users.forEach(item => {
    const id = safeNumber(item.id)
    if (id !== undefined) {
      userMap.set(id, item.realName || item.username || '')
    }
  })
  userListRef.value = users
  userMapRef.value = userMap

  const assets = Array.isArray(assetRes?.data?.list) ? assetRes.data.list : []
  const assetMap = new Map()
  assets.forEach(item => {
    const id = safeNumber(item.id)
    if (id !== undefined) {
      assetMap.set(id, item)
    }
  })
  assetListRef.value = assets
  assetMapRef.value = assetMap
}

export function useBasicData() {
  const loadBasicData = async () => {
    if (!loadingPromise) {
      loadingPromise = fetchBasicData().catch(error => {
        loadingPromise = null
        throw error
      })
    }
    return loadingPromise
  }

  const getCategoryName = (id) => {
    const key = safeNumber(id)
    if (key === undefined) return '-'
    return categoryMapRef.value.get(key) || '-'
  }

  const getDeptName = (id) => {
    const key = safeNumber(id)
    if (key === undefined) return '-'
    return deptMapRef.value.get(key) || '-'
  }

  const getUserName = (id) => {
    const key = safeNumber(id)
    if (key === undefined) return '-'
    return userMapRef.value.get(key) || '-'
  }

  const getAssetInfo = (id) => {
    const key = safeNumber(id)
    if (key === undefined) return undefined
    return assetMapRef.value.get(key)
  }

  const getAssetLabel = (id) => {
    const asset = getAssetInfo(id)
    if (!asset) return '-'
    return asset.assetCode ? `${asset.assetName || '-'} (${asset.assetCode})` : (asset.assetName || '-')
  }

  return {
    loadBasicData,
    categoryList: categoryListRef,
    categoryMap: categoryMapRef,
    deptList: deptListRef,
    deptMap: deptMapRef,
    userList: userListRef,
    userMap: userMapRef,
    assetList: assetListRef,
    assetMap: assetMapRef,
    getCategoryName,
    getDeptName,
    getUserName,
    getAssetInfo,
    getAssetLabel
  }
}


