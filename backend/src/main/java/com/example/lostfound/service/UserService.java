package com.example.lostfound.service;

import com.example.lostfound.dto.UserLoginDTO;
import com.example.lostfound.dto.UserRegisterDTO;
import com.example.lostfound.dto.UserUpdateDTO;
import com.example.lostfound.vo.LoginVO;
import com.example.lostfound.vo.UserVO;

/**
 * 用户服务接口
 */
public interface UserService {
    /**
     * 用户注册
     */
    void register(UserRegisterDTO dto);

    /**
     * 用户登录
     */
    LoginVO login(UserLoginDTO dto);

    /**
     * 获取当前用户信息
     */
    UserVO getCurrentUser(Long userId);

    /**
     * 修改个人资料
     */
    void updateProfile(Long userId, UserUpdateDTO dto);
}
