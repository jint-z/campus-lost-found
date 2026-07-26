package com.example.lostfound.dto;

import lombok.Data;

/**
 * 用户资料修改请求
 */
@Data
public class UserUpdateDTO {
    private String nickname;
    private String phone;
    private String email;
}
