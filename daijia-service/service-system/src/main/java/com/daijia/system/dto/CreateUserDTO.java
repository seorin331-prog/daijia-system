package com.daijia.system.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

import java.util.List;

@Data
public class CreateUserDTO {
    @NotBlank
    private String username;
    @NotBlank
    private String password;
    private String realName;
    private String email;
    private String phone;
    private List<Long> roleIds;
}
