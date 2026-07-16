package com.linxian.user.dto;

import com.linxian.user.User;
import java.math.BigDecimal;

public class UserVO {

    private Long id;
    private String username;
    private String nickname;
    private String avatar;
    private Integer gender;
    private String realName;
    private String phone;
    private BigDecimal balance;

    public static UserVO from(User u) {
        UserVO vo = new UserVO();
        vo.id = u.getId();
        vo.username = u.getUsername();
        vo.nickname = u.getNickname();
        vo.avatar = u.getAvatar();
        vo.gender = u.getGender();
        vo.realName = u.getRealName();
        vo.phone = u.getPhone();
        vo.balance = u.getBalance();
        return vo;
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public String getUsername() { return username; }
    public void setUsername(String username) { this.username = username; }
    public String getNickname() { return nickname; }
    public void setNickname(String nickname) { this.nickname = nickname; }
    public String getAvatar() { return avatar; }
    public void setAvatar(String avatar) { this.avatar = avatar; }
    public Integer getGender() { return gender; }
    public void setGender(Integer gender) { this.gender = gender; }
    public String getRealName() { return realName; }
    public void setRealName(String realName) { this.realName = realName; }
    public String getPhone() { return phone; }
    public void setPhone(String phone) { this.phone = phone; }
    public BigDecimal getBalance() { return balance; }
    public void setBalance(BigDecimal balance) { this.balance = balance; }
}
