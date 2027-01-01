package com.sky.utils;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.sky.exception.OrderBusinessException;
import com.sky.properties.BaiduProperties;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.util.HashMap;

@Component
@Slf4j
public class DistanceUtil {

    private final String ak;
    private final String distanceUrl;
    private final String locationUrl;
    @Value("${sky.shop.location.lng}")
    private String originLng;
    @Value("${sky.shop.location.lat}")
    private String originLat;

    private DistanceUtil(BaiduProperties baiduProperties) {
        this.ak = baiduProperties.getAk();
        this.distanceUrl = baiduProperties.getDistanceUrl();
        this.locationUrl = baiduProperties.getLocationUrl();
    }

    public String getAddressLocation(String address) {
        HashMap<String, String> queryParams = new HashMap<>();
        queryParams.put("ak", ak);
        queryParams.put("address", address);
        queryParams.put("output", "json");
        String res = HttpClientUtil.doGet(locationUrl, queryParams);
        JSONObject jsonObject = JSON.parseObject(res);
        JSONObject location = jsonObject == null || jsonObject.getJSONObject("result") == null
                ? null
                : jsonObject.getJSONObject("result").getJSONObject("location");
        if (location == null) {
            log.error("Failed to geocode address, address: {}, response: {}", address, res);
            throw new OrderBusinessException("Failed to resolve the delivery address, please check that it is correct");
        }
        return location.getString("lat") + "," + location.getString("lng");
    }

    public Double getDistance(String destination) {
        String destinationCoordinate = getAddressLocation(destination);
        HashMap<String, String> queryParams = new HashMap<>();
        queryParams.put("ak", ak);
        queryParams.put("origin", originLat + "," + originLng);
        queryParams.put("destination", destinationCoordinate);
        queryParams.put("steps_info", "0");
        queryParams.put("riding_type", "1");
        String res = HttpClientUtil.doGet(distanceUrl, queryParams);
        JSONObject jsonObject = JSON.parseObject(res);
        log.info("Distance info: {}", jsonObject);
        if (jsonObject == null) {
            throw new OrderBusinessException("Failed to calculate delivery distance, please try again later");
        }
        int status = jsonObject.getIntValue("status");
        if (status == 2002) {
            throw new OrderBusinessException("Out of delivery range");
        }
        if (status == 1000) {
            // means same location
            return 0d;
        }
        JSONObject result = jsonObject.getJSONObject("result");
        JSONArray routes = result == null ? null : result.getJSONArray("routes");
        if (routes == null || routes.isEmpty()) {
            throw new OrderBusinessException("Failed to calculate delivery distance, please try again later");
        }
        return routes.getJSONObject(0).getDouble("distance");
    }
}
