package com.movieticket.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.movieticket.dto.LoginDTO;
import com.movieticket.dto.RegisterDTO;
import com.movieticket.entity.User;
import com.movieticket.vo.LoginVO;

public interface UserService extends IService<User> {
    LoginVO login(LoginDTO dto);
    User register(RegisterDTO dto);
    void logout();
}
