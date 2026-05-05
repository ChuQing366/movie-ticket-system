import request from '../utils/request'

export const getSchedules = (params) => request.get('/schedule/list', { params })
export const getScheduleDetail = (id) => request.get(`/schedule/${id}`)
export const getSeatMap = (scheduleId) => request.get(`/seat/${scheduleId}`)
export const lockSeats = (data) => request.post('/seat/lock', data)
export const unlockSeats = (data) => request.post('/seat/unlock', data)
