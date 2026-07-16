package com.linxian.user.dto;

public class AuthResult {

    private String token;
    private UserVO userInfo;

    public AuthResult(String token, UserVO userInfo) {
        this.token = token;
        this.userInfo = userInfo;
    }

    public String getToken() { return token; }
    public void setToken(String token) { this.token = token; }
    public UserVO getUserInfo() { return userInfo; }
    public void setUserInfo(UserVO userInfo) { this.userInfo = userInfo; }
}
