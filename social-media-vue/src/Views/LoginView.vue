<script setup>
import { ref } from 'vue';
import api from '../utils/axios';
import { useRouter } from 'vue-router';

const router = useRouter();
const phoneNumber = ref('');
const password = ref('');
const errorMsg = ref('');

const handleLogin = async () => {
  try {
    const response = await api.post('/users/login', {
      phoneNumber: phoneNumber.value,
      password: password.value
    });

    const { token, userName } = response.data;
    
    localStorage.setItem('jwtToken', token);
    localStorage.setItem('userName', userName);
    
    alert(`歡迎回來，${userName}！`);
    router.push('/');
  } catch (error) {
    errorMsg.value = error.response?.data || '登入失敗';
  }
};

</script>

<template>
  <div class="login-container">
    <div class="login-box">
      <h2>社群媒體登入</h2>
      <form @submit.prevent="handleLogin">
        <input v-model="phoneNumber" type="text" placeholder="手機號碼" required />
        <input v-model="password" type="password" placeholder="密碼" required />
        <button type="submit">登入</button>
        <hr />
        <div style="text-align: center; margin-top: 15px;">
        還沒有帳號嗎？ <router-link to="/register" style="color: #1877f2; font-weight: bold; text-decoration: none;">註冊新帳號</router-link>
        </div>
      </form>
      <p v-if="errorMsg" class="error">{{ errorMsg }}</p>
    </div>
  </div>
</template>

<style scoped>
.login-container { display: flex; justify-content: center; align-items: center; height: 100vh; }
.login-box { padding: 30px; background: white; border-radius: 8px; box-shadow: 0 4px 10px rgba(0,0,0,0.1); width: 300px; }
input { width: 100%; padding: 10px; margin: 10px 0; box-sizing: border-box; }
button { width: 100%; padding: 10px; background: #42b983; color: white; border: none; cursor: pointer; }
.error { color: red; font-size: 0.9em; margin-top: 10px; }
</style>