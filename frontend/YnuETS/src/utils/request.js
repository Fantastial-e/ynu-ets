import axios from 'axios'
import { ElMessage } from 'element-plus'

const service = axios.create({
    baseURL: '/api',
    timeout: 15000
})


service.interceptors.request.use(
    config => {
        const token = localStorage.getItem('token')
        if (token) {

            config.headers['Authorization'] = `Bearer ${token}`
        }
        return config
    },
    error => {
        return Promise.reject(error)
    }
)


service.interceptors.response.use(
    response => {
        const res = response.data


        if (res.code !== 200) {
            ElMessage.error(res.message || '系统繁忙')


            if (res.code === 401) {
                localStorage.clear()
                window.location.href = '/login'
            }
            return Promise.reject(new Error(res.message || 'Error'))
        }
        return res
    },
    error => {
        let message = '连接服务器失败'
        if (error.response) {
            const status = error.response.status
            if (status === 401) {
                message = '登录已过期，请重新登录'
                localStorage.clear()
                window.location.href = '/login'
            } else if (status === 403) {
                message = '权限不足，拒绝访问'
            } else if (status === 500) {
                message = '服务器内部错误'
            }
        }
        ElMessage.error(message)
        return Promise.reject(error)
    }
)

export default service