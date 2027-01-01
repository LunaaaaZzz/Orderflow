package com.sky.dto;

import com.sky.valid.groups.Update;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import javax.validation.constraints.Pattern;
import javax.validation.constraints.Size;
import java.io.Serializable;

@Data
@ApiModel("Employee model")
public class EmployeeDTO implements Serializable {

    @ApiModelProperty(value = "ID", required = false)
    @NotNull(groups = Update.class, message = "Employee ID is required")
    private Long id;

    @ApiModelProperty(value = "Login username", required = true)
    @NotBlank(message = "Username is required")
    @Size(min = 3, max = 8, message = "Username must be 3 to 8 characters")
    private String username;

    @ApiModelProperty(value = "Username", required = true)
    @NotBlank(message = "Name is required")
    @Size(min = 2, max = 4, message = "Name must be 2 to 4 characters")
    private String name;

    @ApiModelProperty(value = "Phone number", required = true)
    @NotBlank(message = "Phone number is required")
    @Pattern(regexp = "^1(3[0-9]|5[0-3,5-9]|7[1-3,5-8]|8[0-9])\\d{8}$", message = "Invalid phone number format")
    private String phone;

    @ApiModelProperty(value = "Gender", allowableValues = "0, 1")
    @NotBlank(message = "Gender is required")
    @Pattern(regexp = "[0-1]", message = "Invalid gender")
    private String sex;

    @ApiModelProperty("ID card number")
    @Pattern(regexp = "^[1-9][0-9]{16}[0-9xX]$", message = "Invalid ID card number format")
    @NotBlank(message = "ID card number is required")
    private String idNumber;

}
