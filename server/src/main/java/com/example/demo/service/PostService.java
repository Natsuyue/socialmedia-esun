package com.example.demo.service;

import com.example.demo.model.PostCreateDTO;
import com.example.demo.model.PostDetailDTO;
import com.example.demo.repository.PostRepository;
import jakarta.transaction.Transactional;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class PostService {

    @Autowired
    private PostRepository postRepository;

    public String createPost(Long userId, PostCreateDTO dto) {
        Long postId = postRepository.createPostSP(userId, dto.getContent(), dto.getImageUrl());
        return "發文成功！文章 ID 為：" + postId;
    }

    // 取得所有發文
    public List<PostDetailDTO> getAllPosts() {
        return postRepository.getAllPostsSP();
    }

    //編輯發文
    @Transactional
    public String updatePost(Long postId, Long userId, PostCreateDTO dto) {
        Integer result = postRepository.updatePostSP(postId, userId, dto.getContent());
        return result == 1 ? "更新成功" : "更新失敗：無權限或文章不存在";
    }

    // 刪除發文 (加入 @Transactional 標籤確保資料庫異動安全)
    @Transactional
    public String deletePost(Long postId, Long userId) {
        Integer result = postRepository.deletePostSP(postId, userId);
        if (result == 1) {
            return "刪除成功！";
        } else {
            return "刪除失敗：找不到該文章，或您無權限刪除別人的文章！";
        }
    }
}