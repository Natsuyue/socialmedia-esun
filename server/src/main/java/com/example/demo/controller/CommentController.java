package com.example.demo.controller;

import com.example.demo.model.CommentCreateDTO;
import com.example.demo.model.CommentDetailDTO;
import com.example.demo.service.CommentService;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@CrossOrigin(origins = "http://localhost:5173")
@RestController
@RequestMapping("/api/posts/{postId}/comments")
public class CommentController {

    @Autowired
    private CommentService commentService;

    @PostMapping
    public ResponseEntity<String> addComment(
            @PathVariable Long postId,
            @RequestBody CommentCreateDTO dto,
            HttpServletRequest request) {

        //從JWT攔截器中取出使用者ID
        Long userId = (Long) request.getAttribute("userId");

        String result = commentService.createComment(userId, postId, dto);
        return ResponseEntity.ok(result);
    }

    @GetMapping
    public ResponseEntity<List<CommentDetailDTO>> getComments(@PathVariable Long postId) {
        return ResponseEntity.ok(commentService.getCommentsByPostId(postId));
    }
}