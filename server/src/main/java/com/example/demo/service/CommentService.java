package com.example.demo.service;

import com.example.demo.model.CommentCreateDTO;
import com.example.demo.model.CommentDetailDTO;
import com.example.demo.repository.CommentRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class CommentService {

    @Autowired
    private CommentRepository commentRepository;

    public String createComment(Long userId, Long postId, CommentCreateDTO dto) {
        Long commentId = commentRepository.createCommentSP(userId, postId, dto.getContent());
        return "留言成功！留言 ID 為：" + commentId;
    }

    public List<CommentDetailDTO> getCommentsByPostId(Long postId) {
        return commentRepository.getCommentsByPostIdSP(postId);
    }
}