<script setup>
import { ref, onMounted } from 'vue';
import api from '../utils/axios';
import { useRouter } from 'vue-router';

const router = useRouter();
const posts = ref([]);
const newPostContent = ref('');
const commentInputs = ref({});
const currentUserId = ref(null);// 存儲當前使用者的 ID
const editingPostId = ref(null);// 紀錄目前正在編輯哪一篇
const editContent = ref('');// 編輯中的暫存內容
const currentUserName = ref('');// 存儲目前使用者的名字

// 個人資料
const getMyInfo = () => {
  const token = localStorage.getItem('jwtToken');
  const savedName = localStorage.getItem('userName');
  
  if (token && savedName) {
    const base64Url = token.split('.')[1];
    const payload = JSON.parse(window.atob(base64Url));
    currentUserId.value = parseInt(payload.sub);
    currentUserName.value = savedName;
  }
};

//抓取文章與留言 (N+1 優化版)
const fetchPosts = async () => {
  try {
    const response = await api.get('/posts');
    const rawPosts = response.data;
    
    // 同步抓取每篇貼文的留言
    const postsWithComments = await Promise.all(rawPosts.map(async (post) => {
      const commentRes = await api.get(`/posts/${post.post_id}/comments`);
      return { ...post, comments: commentRes.data };
    }));
    
    posts.value = postsWithComments;
  } catch (error) {
    console.error('抓取資料失敗', error);
  }
};

// 新增發文
const handleCreatePost = async () => {
  if (!newPostContent.value.trim()) return;
  try {
    await api.post('/posts', { content: newPostContent.value });
    newPostContent.value = '';
    await fetchPosts(); 
    alert('貼文已發佈！');
  } catch (error) {
    alert('發佈失敗');
  }
};

// 開啟編輯模式
const startEdit = (post) => {
  editingPostId.value = post.post_id;
  editContent.value = post.content;
};

// 取消編輯
const cancelEdit = () => {
  editingPostId.value = null;
  editContent.value = '';
};

// 送出更新
const handleUpdatePost = async (postId) => {
  try {
    await api.put(`/posts/${postId}`, { content: editContent.value });
    alert('更新成功！');
    editingPostId.value = null; // 關閉編輯模式
    fetchPosts();               // 重新抓取
  } catch (error) {
    alert(error.response?.data || '更新失敗');
  }
};

// 刪除貼文 (權限控管測試)
const handleDeletePost = async (postId) => {
  if (!confirm('確定要刪除這篇貼文嗎？')) return;
  try {
    await api.delete(`/posts/${postId}`);
    await fetchPosts();
    alert('貼文已刪除');
  } catch (error) {
    alert(error.response?.data || '刪除失敗，您可能沒有權限');
  }
};

// 新增留言
const handleAddComment = async (postId) => {
  const content = commentInputs.value[postId];
  if (!content || !content.trim()) return;
  try {
    await api.post(`/posts/${postId}/comments`, { content });
    commentInputs.value[postId] = '';
    
    // 局部更新該貼文的留言
    const commentRes = await api.get(`/posts/${postId}/comments`);
    const post = posts.value.find(p => p.post_id === postId);
    if (post) post.comments = commentRes.data;
  } catch (error) {
    alert('留言失敗');
  }
};

const handleLogout = () => {
  localStorage.removeItem('jwtToken');
  router.push('/login');
};

onMounted(() => {
  getMyInfo();
  fetchPosts();
});
</script>

<template>
  <div class="container">
    <nav class="navbar">
    <div class="logo">🚀 SocialDev</div>
    <div class="nav-right">
        <div class="user-profile" :title="currentUserName">
        <div class="nav-avatar">
            {{ currentUserName ? currentUserName.charAt(0) : '?' }}
        </div>
        </div>
        
        <button @click="handleLogout" class="btn-logout">登出</button>
    </div>
    </nav>

    <div class="card create-post">
      <textarea v-model="newPostContent" placeholder="今天想分享什麼技術心得？"></textarea>
      <div class="actions">
        <button @click="handleCreatePost" class="btn-primary" :disabled="!newPostContent.trim()">發佈貼文</button>
      </div>
    </div>

    <div v-for="post in posts" :key="post.post_id" class="card post">
      <div class="post-header">
        <div class="user-info">
          <div class="avatar">{{ post.user_name.charAt(0) }}</div>
          <div>
            <div class="username">{{ post.user_name }}</div>
            <div class="date">{{ new Date(post.created_at).toLocaleString() }}</div>
          </div>
        </div>
        
        <button 
          v-if="post.user_id === currentUserId" 
          @click="handleDeletePost(post.post_id)" 
          class="btn-icon-delete"
          title="刪除貼文"
        >
          🗑️
        </button>
        </div>

        <div v-if="editingPostId !== post.post_id">
        <p class="post-content">{{ post.content }}</p>
        </div>

        <div v-else class="edit-box">
        <textarea v-model="editContent" class="edit-textarea"></textarea>
        <div class="edit-actions">
            <button @click="handleUpdatePost(post.post_id)" class="btn-save">儲存</button>
            <button @click="cancelEdit" class="btn-cancel">取消</button>
        </div>
        </div>

        <div class="post-header">
        <div v-if="post.user_id === currentUserId && editingPostId !== post.post_id">
            <button @click="startEdit(post)" class="btn-icon">✏️ 編輯</button>
            <button @click="handleDeletePost(post.post_id)" class="btn-icon-delete">🗑️</button>
        </div>
        </div>
        
        <div class="comments-list" v-if="post.comments && post.comments.length > 0">
            <div v-for="c in post.comments" :key="c.comment_id" class="comment-item">
            <span class="comment-user">{{ c.user_name }}：</span>
            <span class="comment-text">{{ c.content }}</span>
            </div>
        </div>
        
        <div class="comment-input-group">
            <input 
            v-model="commentInputs[post.post_id]" 
            placeholder="留言..." 
            @keyup.enter="handleAddComment(post.post_id)"
            />
            <button @click="handleAddComment(post.post_id)" class="btn-send">送出</button>
        </div>
    </div>
  </div>
</template>

<style scoped>
.container { max-width: 650px; margin: 0 auto; padding: 20px; color: #1c1e21; }
.navbar { display: flex; justify-content: space-between; align-items: center; margin-bottom: 30px; }
.logo { font-size: 1.5rem; font-weight: bold; color: #1877f2; }

.card { background: white; padding: 20px; border-radius: 12px; margin-bottom: 20px; box-shadow: 0 1px 2px rgba(0,0,0,0.2); }
.create-post textarea { 
  width: 100%; height: 100px; border: none; font-size: 1.1rem; resize: none; outline: none;
  border-bottom: 1px solid #ddd; margin-bottom: 10px;
}
.actions { display: flex; justify-content: flex-end; }

.post-header { display: flex; justify-content: space-between; align-items: flex-start; margin-bottom: 15px; }
.user-info { display: flex; gap: 12px; }
.avatar { 
  width: 40px; height: 40px; background: #e4e6eb; border-radius: 50%; 
  display: flex; align-items: center; justify-content: center; font-weight: bold;
}
.username { font-weight: bold; font-size: 1rem; }
.date { color: #65676b; font-size: 0.85rem; }

.post-content { font-size: 1.1rem; line-height: 1.5; margin-bottom: 15px; white-space: pre-wrap; }

.comments-list { background: #f0f2f5; padding: 12px; border-radius: 8px; margin-bottom: 15px; }
.comment-item { margin-bottom: 6px; font-size: 0.95rem; }
.comment-user { font-weight: bold; }

.comment-input-group { display: flex; gap: 8px; }
.comment-input-group input { 
  flex: 1; background: #f0f2f5; border: none; padding: 10px 15px; border-radius: 20px; outline: none;
}
.btn-send { background: none; border: none; color: #1877f2; font-weight: bold; cursor: pointer; }

.btn-primary { background: #1877f2; color: white; border: none; padding: 8px 24px; border-radius: 6px; font-weight: bold; cursor: pointer; }
.btn-primary:disabled { background: #e4e6eb; color: #bcc0c4; cursor: not-allowed; }
.btn-logout { background: #e4e6eb; border: none; padding: 8px 16px; border-radius: 6px; cursor: pointer; font-weight: bold; }
.btn-icon-delete { background: none; border: none; cursor: pointer; font-size: 1.2rem; opacity: 0.6; transition: 0.3s; }
.btn-icon-delete:hover { opacity: 1; transform: scale(1.1); }

.edit-textarea { width: 100%; height: 80px; padding: 10px; border: 1px solid #ddd; border-radius: 8px; margin-bottom: 10px; }
.edit-actions { display: flex; gap: 10px; justify-content: flex-end; }
.btn-save { background: #1877f2; color: white; border: none; padding: 5px 15px; border-radius: 4px; cursor: pointer; }
.btn-cancel { background: #e4e6eb; border: none; padding: 5px 15px; border-radius: 4px; cursor: pointer; }
.btn-icon { background: none; border: none; color: #65676b; cursor: pointer; font-size: 0.9rem; margin-right: 10px; }
.nav-right {
  display: flex;
  align-items: center;
  gap: 15px; /* 圖示與按鈕的間距 */
}

.user-profile {
  cursor: pointer;
}

.nav-avatar {
  width: 35px;
  height: 35px;
  background: #1877f2; /* 藍色底 */
  color: white;
  border-radius: 50%;
  display: flex;
  align-items: center;
  justify-content: center;
  font-weight: bold;
  font-size: 0.9rem;
  box-shadow: 0 2px 4px rgba(0,0,0,0.1);
  transition: transform 0.2s;
}

.nav-avatar:hover {
  transform: scale(1.1); /* 移上去微放大 */
}
</style>