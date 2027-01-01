package com.sky.dto;

import lombok.Data;

import javax.validation.constraints.NotBlank;
import java.io.Serializable;

/**
 * C Mini-program user login
 */
@Data
public class UserLoginDTO implements Serializable {

    @NotBlank(message = "code is required")
    private String code;

}
