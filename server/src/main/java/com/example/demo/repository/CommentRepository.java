package com.example.demo.repository;

import com.example.demo.model.Comment;
import com.example.demo.model.CommentDetailDTO;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface CommentRepository extends JpaRepository<Comment, Long> {

    @Query(value = "EXEC sp_CreateComment :userId, :postId, :content", nativeQuery = true)
    Long createCommentSP(
            @Param("userId") Long userId,
            @Param("postId") Long postId,
            @Param("content") String content
    );

    @Query(value = "EXEC sp_GetCommentsByPostId :postId", nativeQuery = true)
    List<CommentDetailDTO> getCommentsByPostIdSP(@Param("postId") Long postId);
}