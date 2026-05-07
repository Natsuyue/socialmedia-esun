package com.example.demo.model;
import java.util.Date;

public interface CommentDetailDTO {
    Long getComment_id();
    String getUser_name();
    String getContent();
    Date getCreated_at();
}