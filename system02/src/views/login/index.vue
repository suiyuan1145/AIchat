<script setup>
import { ref } from 'vue'
import { loginApi } from '../../api/login'
import { ElMessage } from 'element-plus'
import { useRouter } from 'vue-router'
import { registerApi } from '../../api/login'
import router from '../../router'

const loginForm = ref({account: '', password: ''})
const registerForm = ref({name: '', account: '', email: '', password: ''})
const confirmPassword = ref('')

const login = async () => { 
    const result = await loginApi(loginForm.value);
    if(result.code){
        ElMessage.success('登录成功~');
        localStorage.setItem('loginUser',JSON.stringify(result.data));
        router.push('/');
    }else{
        ElMessage.error(result.msg);
    }
}
const register = async () => { 
    if(registerForm.value.password !== confirmPassword.value){
        ElMessage.error('两次输入的密码不一致喵');
        return;
    }
    if(!/^[\u4e00-\u9fa5A-Za-z0-9_]{2,20}$/.test(registerForm.value.name)){
        ElMessage.error('昵称格式不符合：请输入2-20位中文、字母、数字或下划线');
        return;
    }
    if(!/^[A-Za-z0-9_]{3,20}$/.test(registerForm.value.account)){
        ElMessage.error('账号格式不符合：请输入3-20位字母、数字或下划线');
        return;
    }
    if(registerForm.value.email && !/^[^\s@]+@[^\s@]+\.[^\s@]+$/.test(registerForm.value.email)){
        ElMessage.error('邮箱格式不符合');
        return;
    }
    if(registerForm.value.password.length < 6 || registerForm.value.password.length > 32){
        ElMessage.error('密码格式不符合：请输入6-32位密码');
        return;
    }
    const result = await registerApi(registerForm.value);
    if(result.code){
        ElMessage.success('注册成功~');
        localStorage.setItem('loginUser',JSON.stringify(result.data));
        router.push('/');
    }else{
        ElMessage.error(result.msg);
    }
}
</script>

<template>
<div class="wrapper">
        <div class="card-switch">
            <label class="switch">
               <input type="checkbox" class="toggle">
               <span class="slider"></span>
               <span class="card-side"></span>
               <div class="flip-card__inner">
                  <div class="flip-card__front">
                     <div class="title">Log in</div>
                     <form class="flip-card__form" @submit.prevent="login">
                        <input class="flip-card__input" name="account" placeholder="Account" v-model="loginForm.account">
                        <input class="flip-card__input" name="password" placeholder="Password" v-model="loginForm.password">
                        <button class="flip-card__btn">Let`s go!</button>
                     </form>
                  </div>
                  <div class="flip-card__back">
                     <div class="title">Sign up</div>
                     <form class="flip-card__form" @submit.prevent="register">
                        <input class="flip-card__input" name="name" placeholder="Nickname" v-model="registerForm.name">
                        <input class="flip-card__input" name="account" placeholder="Account" v-model="registerForm.account">
                        <input class="flip-card__input" name="email" placeholder="Email" v-model="registerForm.email">
                        <input class="flip-card__input" name="password" placeholder="Password" v-model="registerForm.password">
                        <input class="flip-card__input" name="confirmPassword" placeholder="Confirm Password" v-model="confirmPassword">
                        <button class="flip-card__btn">Confirm!</button>
                     </form>
                  </div>
               </div>
            </label>
        </div>   
   </div>
</template>

<style scoped>
/* From Uiverse.io by andrew-demchenk0 */ 
.wrapper {
  --input-focus: #2d8cf0;
  --font-color: #323232;
  --font-color-sub: #666;
  --bg-color: #fff;
  --bg-color-alt: #666;
  --main-color: #323232;
    display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  min-height: 100vh;
}
/* switch card */
.switch {
  transform: translateY(-350px);
  position: relative;
  display: flex;
  flex-direction: column;
  justify-content: center;
  align-items: center;
  gap: 30px;
  width: 50px;
  height: 20px;
}

.card-side::before {
  position: absolute;
  content: 'Log in';
  left: -70px;
  top: 0;
  width: 100px;
  text-decoration: underline;
  color: var(--font-color);
  font-weight: 600;
}

.card-side::after {
  position: absolute;
  content: 'Sign up';
  left: 70px;
  top: 0;
  width: 100px;
  text-decoration: none;
  color: var(--font-color);
  font-weight: 600;
}

.toggle {
  opacity: 0;
  width: 0;
  height: 0;
}

.slider {
  box-sizing: border-box;
  border-radius: 5px;
  border: 2px solid var(--main-color);
  box-shadow: 4px 4px var(--main-color);
  position: absolute;
  cursor: pointer;
  top: 0;
  left: 0;
  right: 0;
  bottom: 0;
  background-color: var(--bg-color);
  transition: 0.3s;
}

.slider:before {
  box-sizing: border-box;
  position: absolute;
  content: "";
  height: 20px;
  width: 20px;
  border: 2px solid var(--main-color);
  border-radius: 5px;
  left: -2px;
  bottom: 2px;
  background-color: var(--bg-color);
  box-shadow: 0 3px 0 var(--main-color);
  transition: 0.3s;
}

.toggle:checked + .slider {
  background-color: var(--input-focus);
}

.toggle:checked + .slider:before {
  transform: translateX(30px);
}

.toggle:checked ~ .card-side:before {
  text-decoration: none;
}

.toggle:checked ~ .card-side:after {
  text-decoration: underline;
}

/* card */ 

.flip-card__inner {
  width: 300px;
  height: 410px;
  position: relative;
  background-color: transparent;
  perspective: 1000px;
    /* width: 100%;
    height: 100%; */
  text-align: center;
  transition: transform 0.8s;
  transform-style: preserve-3d;
}

.toggle:checked ~ .flip-card__inner {
  transform: rotateY(180deg);
}

.toggle:checked ~ .flip-card__front {
  box-shadow: none;
}

.flip-card__front, .flip-card__back {
  width: 100%;
  min-height: 350px;
  padding: 20px;
  position: absolute;
  display: flex;
  flex-direction: column;
  justify-content: center;
  -webkit-backface-visibility: hidden;
  backface-visibility: hidden;
  background: lightgrey;
  gap: 20px;
  border-radius: 5px;
  border: 2px solid var(--main-color);
  box-shadow: 4px 4px var(--main-color);
}

.flip-card__back {
  min-height: 410px;
  transform: rotateY(180deg);
}

.flip-card__form {
  display: flex;
  flex-direction: column;
  align-items: center;
  gap: 14px;
}

.title {
  margin: 20px 0 20px 0;
  font-size: 25px;
  font-weight: 900;
  text-align: center;
  color: var(--main-color);
}

.flip-card__input {
  width: 250px;
  height: 40px;
  border-radius: 5px;
  border: 2px solid var(--main-color);
  background-color: var(--bg-color);
  box-shadow: 4px 4px var(--main-color);
  font-size: 15px;
  font-weight: 600;
  color: var(--font-color);
  padding: 5px 10px;
  outline: none;
}

.flip-card__input::placeholder {
  color: var(--font-color-sub);
  opacity: 0.8;
}

.flip-card__input:focus {
  border: 2px solid var(--input-focus);
}

.flip-card__btn:active, .button-confirm:active {
  box-shadow: 0px 0px var(--main-color);
  transform: translate(3px, 3px);
}

.flip-card__btn {
  margin: 20px 0 20px 0;
  width: 120px;
  height: 40px;
  border-radius: 5px;
  border: 2px solid var(--main-color);
  background-color: var(--bg-color);
  box-shadow: 4px 4px var(--main-color);
  font-size: 17px;
  font-weight: 600;
  color: var(--font-color);
  cursor: pointer;
} 
</style>
