package com.movieticket.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.movieticket.common.BusinessException;
import com.movieticket.dto.LoginDTO;
import com.movieticket.dto.RegisterDTO;
import com.movieticket.entity.User;
import com.movieticket.mapper.UserMapper;
import com.movieticket.service.UserService;
import com.movieticket.utils.JwtUtils;
import com.movieticket.vo.LoginVO;
import lombok.RequiredArgsConstructor;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.LockedException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Service
@RequiredArgsConstructor
public class UserServiceImpl extends ServiceImpl<UserMapper, User> implements UserService {

    private final AuthenticationManager authenticationManager;
    private final PasswordEncoder passwordEncoder;
    private final JwtUtils jwtUtils;

    @Override
    public LoginVO login(LoginDTO dto) {
        User user = this.getOne(
                new LambdaQueryWrapper<User>().eq(User::getUsername, dto.getUsername()));

        if (user == null) {
            throw new BusinessException("用户不存在");
        }

        if (user.getStatus() == 0) {
            throw new BusinessException("账户已被禁用");
        }

        if (user.getLockUntil() != null && user.getLockUntil().isAfter(LocalDateTime.now())) {
            throw new LockedException("账户已被锁定，请在" + user.getLockUntil() + "后重试");
        }

        try {
            authenticationManager.authenticate(
                    new UsernamePasswordAuthenticationToken(dto.getUsername(), dto.getPassword()));
        } catch (Exception e) {
            int failCount = user.getLoginFailCount() + 1;
            if (failCount >= 5) {
                user.setLockUntil(LocalDateTime.now().plusMinutes(15));
            }
            user.setLoginFailCount(failCount);
            this.updateById(user);
            throw new BusinessException("用户名或密码错误");
        }

        user.setLoginFailCount(0);
        user.setLockUntil(null);
        this.updateById(user);

        LoginVO vo = new LoginVO();
        vo.setId(user.getId());
        vo.setUsername(user.getUsername());
        vo.setNickname(user.getNickname());
        vo.setAvatar(user.getAvatar());
        vo.setToken(jwtUtils.generateToken(user.getId(), user.getUsername()));
        vo.setRefreshToken(jwtUtils.generateRefreshToken(user.getId()));
        return vo;
    }

    @Override
    public User register(RegisterDTO dto) {
        User existing = this.getOne(
                new LambdaQueryWrapper<User>()
                        .eq(User::getUsername, dto.getUsername()));
        if (existing != null) {
            throw new BusinessException("用户名已存在");
        }

        User user = new User();
        user.setUsername(dto.getUsername());
        user.setPassword(passwordEncoder.encode(dto.getPassword()));
        user.setNickname(dto.getNickname() != null ? dto.getNickname() : dto.getUsername());
        user.setPhone(dto.getPhone());
        user.setBalance(BigDecimal.ZERO);
        user.setStatus(1);
        user.setLoginFailCount(0);
        this.save(user);
        return user;
    }

    @Override
    public void logout() {
    }
}
