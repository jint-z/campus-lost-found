package com.example.lostfound.vo;

import lombok.Builder;
import lombok.Data;

/**
 * 登录返回
 */
@Data
@Builder
public class LoginVO {
    private String token;
    private UserVO user;
}
