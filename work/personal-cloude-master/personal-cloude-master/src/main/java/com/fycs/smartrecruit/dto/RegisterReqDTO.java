package com.fycs.smartrecruit.dto;

import lombok.Data;

@Data
public class RegisterReqDTO {
    private String username;
    private String password;
    private String phone;
    private String email;
}
