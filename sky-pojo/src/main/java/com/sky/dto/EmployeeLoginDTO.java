package com.sky.dto;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.validation.constraints.NotBlank;
import java.io.Serializable;

@Data
@ApiModel(description = "Data sent when an employee logs in")
public class EmployeeLoginDTO implements Serializable {

    @ApiModelProperty("Username")
    @NotBlank(message = "Username is required")
    private String username;

    @ApiModelProperty("Password")
    @NotBlank(message = "Password is required")
    private String password;

}
