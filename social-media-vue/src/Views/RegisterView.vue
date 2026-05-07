<script setup>
import { ref } from 'vue';
import api from '../utils/axios';
import { useRouter } from 'vue-router';

const router = useRouter();
const phoneNumber = ref('');
const userName = ref('');
const password = ref('');
const confirmPassword = ref('');
const errorMsg = ref('');

const handleRegister = async () => {
  //基本前端驗證
  if (password.value !== confirmPassword.value) {
    errorMsg.value = '兩次輸入的密碼不一致！';
    return;
  }

  try {
    errorMsg.value = '';
    //呼叫後端 POST /api/users/register
    await api.post('/users/register', {
      phoneNumber: phoneNumber.value,
      userName: userName.value,
      password: password.value
    });

    alert('註冊成功！請重新登入');
    router.push('/login'); //註冊完跳轉到登入頁
  } catch (error) {
    //顯示後端回傳的錯誤 (例如手機號碼已存在)
    errorMsg.value = error.response?.data || '註冊失敗，請稍後再試';
  }
};
</script>

<template>
  <div class="register-container">
    <div class="register-box">
      <h2>加入 SocialDev</h2>
      <p class="subtitle">與開發者夥伴們分享生活</p>
      
      <form @submit.prevent="handleRegister">
        <div class="input-group">
          <input v-model="userName" type="text" placeholder="使用者名稱 (顯示名稱)" required />
          <input v-model="phoneNumber" type="text" placeholder="手機號碼 (登入帳號)" required />
          <input v-model="password" type="password" placeholder="設定密碼" required />
          <input v-model="confirmPassword" type="password" placeholder="確認密碼" required />
        </div>
        
        <button type="submit" class="btn-register">立即註冊</button>
      </form>

      <p v-if="errorMsg" class="error">{{ errorMsg }}</p>
      
      <hr />
      <div class="footer">
        已有帳號？ <router-link to="/login">返回登入</router-link>
      </div>
    </div>
  </div>
</template>

<style scoped>
.register-container { 
  display: flex; justify-content: center; align-items: center; 
  height: 100vh; background-color: #f0f2f5; 
}
.register-box { 
  padding: 30px; background: white; border-radius: 8px; 
  box-shadow: 0 4px 12px rgba(0,0,0,0.1); width: 350px; text-align: center;
}
h2 { color: #1877f2; margin-bottom: 5px; }
.subtitle { color: #606770; margin-bottom: 20px; font-size: 0.9rem; }

.input-group input { 
  width: 100%; padding: 12px; margin: 8px 0; 
  border: 1px solid #dddfe2; border-radius: 6px; box-sizing: border-box; font-size: 1rem;
}
.input-group input:focus { border-color: #1877f2; outline: none; }

.btn-register { 
  width: 100%; padding: 12px; background: #42b983; color: white; 
  border: none; border-radius: 6px; font-size: 1.1rem; font-weight: bold; 
  cursor: pointer; margin-top: 15px; 
}
.btn-register:hover { background: #36a472; }

.error { color: #f02849; font-size: 0.9em; margin-top: 15px; }
hr { margin: 20px 0; border: 0; border-top: 1px solid #dadde1; }
.footer { font-size: 0.9rem; }
.footer a { color: #1877f2; text-decoration: none; font-weight: bold; }
</style>