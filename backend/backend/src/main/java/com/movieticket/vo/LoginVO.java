package com.movieticket.vo;

import lombok.Data;

@Data
public class LoginVO {
    private Long id;
    private String username;
    private String nickname;
    private String avatar;
    private String token;
    private String refreshToken;
}
