import request from '@/utils/request'

export function createTicket(data) {
    return request({ url: '/ticket/create', method: 'post', data })
}

export function revokeTicket(id) {
    return request({ url: `/ticket/revoke/${id}`, method: 'post' })
}

export function getMyTickets() {
    return request({ url: '/ticket/my', method: 'get' })
}

export function getAllTickets() {
    return request({ url: '/ticket/all', method: 'get' })
}

export function assignTicket(data) {
    return request({ url: '/ticket/assign', method: 'post', data })
}

export function approveTicket(id) {
    return request({ url: `/ticket/approve/${id}`, method: 'post' })
}

export function rejectTicket(id) {
    return request({ url: `/ticket/reject/${id}`, method: 'post' })
}

export function getMyTasks() {
    return request({ url: '/ticket/tasks', method: 'get' })
}

export function resolveTicket(data) {
    return request({ url: '/ticket/resolve', method: 'post', data })
}

export function getTicketDetail(id) {
    return request({ url: `/ticket/detail/${id}`, method: 'get' })
}