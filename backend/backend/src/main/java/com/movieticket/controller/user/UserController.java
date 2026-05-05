package com.movieticket.controller.user;

import com.movieticket.common.Result;
import com.movieticket.dto.LoginDTO;
import com.movieticket.dto.RegisterDTO;
import com.movieticket.entity.User;
import com.movieticket.service.UserService;
import com.movieticket.vo.LoginVO;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/user")
@RequiredArgsConstructor
public class UserController {

    private final UserService userService;

    @PostMapping("/login")
    public Result<LoginVO> login(@Valid @RequestBody LoginDTO dto) {
        return Result.success(userService.login(dto));
    }

    @PostMapping("/register")
    public Result<?> register(@Valid @RequestBody RegisterDTO dto) {
        userService.register(dto);
        return Result.success();
    }

    @GetMapping("/info")
    public Result<User> getUserInfo(@AuthenticationPrincipal UserDetails userDetails) {
        User user = userService.lambdaQuery()
                .eq(User::getUsername, userDetails.getUsername())
                .one();
        user.setPassword(null);
        return Result.success(user);
    }

    @PostMapping("/logout")
    public Result<?> logout() {
        userService.logout();
        return Result.success();
    }
}
