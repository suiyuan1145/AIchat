import request from '../utils/request'
export const sendmessageApi = (data) => request.post('/chatWindow',data)
export const judgeDirectionApi = (data) => request.post('/chatWindow/judge', data)
export const directionHistoryApi = (userId) => request.get(`/chatWindow/history/${userId}`)
