import { createStore } from 'vuex'
import { getToken, getUserInfo, setToken, setUserInfo, removeToken } from '@/utils/auth'

export default createStore({
  state: {
    token: getToken() || '',
    userInfo: getUserInfo() || null
  },
  mutations: {
    SET_TOKEN(state, token) {
      state.token = token
      setToken(token)
    },
    SET_USER_INFO(state, userInfo) {
      state.userInfo = userInfo
      setUserInfo(userInfo)
    },
    REMOVE_TOKEN(state) {
      state.token = ''
      state.userInfo = null
      removeToken()
    }
  },
  actions: {
    // 登录
    login({ commit }, { token, userInfo }) {
      commit('SET_TOKEN', token)
      commit('SET_USER_INFO', userInfo)
    },
    // 退出登录
    logout({ commit }) {
      commit('REMOVE_TOKEN')
    }
  },
  getters: {
    token: state => state.token,
    userInfo: state => state.userInfo,
    permissions: state => state.userInfo?.permissions || [],
    roles: state => state.userInfo?.roles || [],
    gradeCode: state => state.userInfo?.gradeCode || null
  }
})

