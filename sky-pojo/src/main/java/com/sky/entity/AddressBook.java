package com.sky.entity;

import com.sky.valid.groups.Update;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.hibernate.validator.constraints.Range;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import javax.validation.constraints.Pattern;
import java.io.Serializable;

/**
 * Address book
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@ApiModel("Delivery address")
public class AddressBook implements Serializable {

    private static final long serialVersionUID = 1L;

    @ApiModelProperty("Delivery address ID")
    @NotNull(groups = Update.class, message = "Address ID is required")
    private Long id;

    //User id
    @ApiModelProperty(value = "User ID", hidden = true)
    private Long userId;

    //Consignee
    @ApiModelProperty(value = "Consignee name", required = true)
    @NotBlank(message = "Consignee name is required")
    private String consignee;

    //Phone number
    @ApiModelProperty(value = "Phone number", required = true)
    @NotBlank(message = "Phone number is required")
    private String phone;

    //Gender: 0 female, 1 male
    @ApiModelProperty(value = "Gender", required = true)
    @Pattern(regexp = "[0-1]", message = "Invalid gender")
    private String sex = "1";

    //Province code
    @ApiModelProperty(value = "Province code", required = true)
    @NotBlank(message = "provinceCode is required")
    private String provinceCode;

    //Province name
    @ApiModelProperty(value = "Province name", required = true)
    @NotBlank(message = "Province name is required")
    private String provinceName;

    //City code
    @ApiModelProperty(value = "City code", required = true)
    @NotBlank(message = "cityCode is required")
    private String cityCode;

    //City name
    @ApiModelProperty(value = "City name", required = true)
    @NotBlank(message = "City name is required")
    private String cityName;

    //District code
    @ApiModelProperty(value = "District code", required = true)
    @NotBlank(message = "districtCode is required")
    private String districtCode;

    //District name
    @ApiModelProperty(value = "District name", required = true)
    @NotBlank(message = "District name is required")
    private String districtName;

    //Detailed address
    @ApiModelProperty(value = "Detailed address", required = true)
    @NotBlank(message = "Detailed address is required")
    private String detail;

    //Label
    @ApiModelProperty("Address label")
    private String label;

    //Default: 0 no, 1 yes
    @ApiModelProperty(value = "Whether this is the default address", required = true)
    @Range(max = 1L, message = "isDefault is invalid")
    private Integer isDefault = 0;

    public String detailedAddress() {
        return provinceName + cityName + districtName + detail;
    }
}
