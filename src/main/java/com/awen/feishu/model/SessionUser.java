package com.awen.feishu.model;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;


@Data
@NoArgsConstructor
@AllArgsConstructor
public class SessionUser {
    private String openId;
    private String unionId;
    private String name;
    private String avatarUrl;
    private String email;
}