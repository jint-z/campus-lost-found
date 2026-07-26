package com.example.lostfound.vo;

import lombok.Data;

import java.time.LocalDateTime;

/**
 * 用户信息返回（不包含敏感字段）
 */
@Data
public class UserVO {
    private Long id;
    private String username;
    private String nickname;
    private String phone;
    private String email;
    private String avatar;
    private LocalDateTime createTime;
}
