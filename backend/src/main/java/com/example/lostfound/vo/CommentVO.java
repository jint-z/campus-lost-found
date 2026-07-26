package com.example.lostfound.vo;

import lombok.Data;

import java.time.LocalDateTime;

/**
 * 留言返回
 */
@Data
public class CommentVO {
    private Long id;
    private Long itemId;
    private Long userId;
    /** 留言者昵称 */
    private String nickname;
    private String content;
    private LocalDateTime createTime;
}
