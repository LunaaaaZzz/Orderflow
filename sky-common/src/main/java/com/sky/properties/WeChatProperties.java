package com.sky.properties;

import lombok.Data;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

@Component
@ConfigurationProperties(prefix = "sky.wechat")
@Data
public class WeChatProperties {

    private String appid; //Mini-program appid
    private String secret; //Mini-program secret
    private String mchid; //Merchant ID
    private String mchSerialNo; //Serial number of the merchant API certificate
    private String privateKeyFilePath; //Merchant private key file
    private String apiV3Key; //Key for decrypting certificates
    private String weChatPayCertFilePath; //Platform certificate
    private String notifyUrl; //Callback URL for successful payment
    private String refundNotifyUrl; //Callback URL for successful refund

}
