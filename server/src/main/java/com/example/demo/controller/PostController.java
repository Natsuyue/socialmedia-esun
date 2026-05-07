package com.example.demo.controller;

import com.example.demo.model.PostCreateDTO;
import com.example.demo.model.PostDetailDTO;
import com.example.demo.service.PostService;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@CrossOrigin(origins = "http://localhost:5173")
@RestController
@RequestMapping("/api/posts")
public class PostController {

    @Autowired
    private PostService postService;

    @PostMapping
    public ResponseEntity<String> createPost(@RequestBody PostCreateDTO dto, HttpServletRequest request) {
        // 從 request 中拿出剛才警衛 (Interceptor) 驗證後塞進去的 userId
        Long userId = (Long) request.getAttribute("userId");

        String result = postService.createPost(userId, dto);
        return ResponseEntity.ok(result);
    }
    // [GET] 取得所有發文
    @GetMapping
    public ResponseEntity<List<PostDetailDTO>> getAllPosts() {
        // 取得所有文章不需要檢查 userId，大家都能看
        return ResponseEntity.ok(postService.getAllPosts());
    }

    @PutMapping("/{postId}")
    public ResponseEntity<String> updatePost(
            @PathVariable Long postId,
            @RequestBody PostCreateDTO dto,
            HttpServletRequest request) {

        Long userId = (Long) request.getAttribute("userId");
        String result = postService.updatePost(postId, userId, dto);

        if (result.contains("失敗")) return ResponseEntity.status(403).body(result);
        return ResponseEntity.ok(result);
    }

    // [DELETE] 刪除發文 (網址設計為 /api/posts/{postId})
    @DeleteMapping("/{postId}")
    public ResponseEntity<String> deletePost(@PathVariable Long postId, HttpServletRequest request) {
        // 刪除需要權限！從 JWT 拿出 userId
        Long userId = (Long) request.getAttribute("userId");

        String result = postService.deletePost(postId, userId);

        if (result.contains("失敗")) {
            return ResponseEntity.status(403).body(result); // 403 Forbidden
        }
        return ResponseEntity.ok(result);
    }
}