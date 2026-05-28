import request from '../utils/request'

export const getUserProfileApi = (id) => request.get(`/user/${id}`)
export const updateUserProfileApi = (data) => request.post('/user/profile', data)
export const updateAvatarApi = (data) => request.post('/user/avatar', data)
export const updateRobotAvatarApi = (data) => request.post('/user/robot/avatar', data)
