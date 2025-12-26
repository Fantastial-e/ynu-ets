import request from '@/utils/request'


export function getUserList() {
    return request({ url: '/user/list', method: 'get' })
}

export function getUserDetail(id) {
    return request({ url: `/user/${id}`, method: 'get' })
}

export function addUser(data) {
    return request({ url: '/user/add', method: 'post', data })
}

export function updateUser(data) {
    return request({ url: '/user/update', method: 'put', data })
}

export function deleteUser(id) {
    return request({ url: `/user/delete/${id}`, method: 'delete' })
}

export function uploadAvatar(formData) {
    return request({
        url: '/user/upload/avatar', // 需后端支持该路径，或根据实际 OSS 路径调整
        method: 'post',
        data: formData,
        headers: { 'Content-Type': 'multipart/form-data' }
    })
}