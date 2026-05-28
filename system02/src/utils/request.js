import axios from 'axios';
import router from '../router';
import { ElMessage } from 'element-plus';
import { showRobotError } from './robotFeedback';
const request = axios.create({
  baseURL: '/api',
  timeout: 180000
})
request.interceptors.request.use(
    (config) =>{
        const localToken = JSON.parse(localStorage.getItem('loginUser'))
        if(localToken && localToken.token){
            config.headers.token = localToken.token
        }
        return config
    },
    (error) => {
        ElMessage.error('请求超时')
        return Promise.reject(error)
    }

)
request.interceptors.response.use(
    (response) => {
        return response.data
    },  
    (error) => {
        if(error.response?.status === 401){
            const message = '登录超时,请重新登录'
            ElMessage.error(message)
            showRobotError(message)
            router.push('/login')
        } else {
            const message = error.response?.data?.msg || error.response?.data?.error || '接口访问异常'
            ElMessage.error(message)
            showRobotError(message)
        }
        return Promise.reject(error)
    }
)
export default request
