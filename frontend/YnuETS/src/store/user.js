import { defineStore } from 'pinia'

export const useUserStore = defineStore('user', {
    state: () => {

        let savedUserInfo = {}
        try {
            const info = localStorage.getItem('userInfo')
            savedUserInfo = info ? JSON.parse(info) : {}
        } catch (e) {
            savedUserInfo = {}
        }

        return {
            token: localStorage.getItem('token') || '',
            userInfo: savedUserInfo
        }
    },

    actions: {

        setAuth(token, rawData) {
            console.log('[DEBUG-AUTH] 准备存储原始数据:', rawData)
            this.token = token

            let userObj = {}


            if (rawData && typeof rawData === 'object') {
                const actualData = rawData.data ? rawData.data : rawData
                userObj = { ...actualData }
            }


            userObj.id = userObj.id || userObj._id || userObj.userId


            if (!userObj.id && token) {
                try {
                    const base64Url = token.split('.')[1]
                    const base64 = base64Url.replace(/-/g, '+').replace(/_/g, '/')
                    const payload = JSON.parse(window.atob(base64))
                    userObj.id = payload.userId || payload.id || payload.sub
                    console.log('[DEBUG-AUTH] 成功从 Token 中解构出 ID:', userObj.id)
                } catch (e) {
                    console.error('[DEBUG-AUTH] Token 解析失败:', e)
                }
            }


            userObj.username = userObj.username || userObj.account

            this.userInfo = userObj
            localStorage.setItem('token', token)
            localStorage.setItem('userInfo', JSON.stringify(userObj))
            console.log('[DEBUG-AUTH] 最终存入 Store 的对象:', this.userInfo)
        },


        updateUserInfo(partialData) {
            console.log('[Store] 接收到部分更新请求:', partialData)

            this.userInfo = { ...this.userInfo, ...partialData }

            localStorage.setItem('userInfo', JSON.stringify(this.userInfo))
        },

        clearAuth() {
            this.token = ''
            this.userInfo = {}
            localStorage.clear()
        }
    },

    getters: {

        isAdmin: (state) => state.userInfo?.roleId === 1,
        currentUserId: (state) => state.userInfo?.id ? String(state.userInfo.id) : null,

        avatarUrl: (state) => state.userInfo?.avatar || '',
        displayName: (state) => state.userInfo?.nickName || state.userInfo?.username || '用户'
    }
})