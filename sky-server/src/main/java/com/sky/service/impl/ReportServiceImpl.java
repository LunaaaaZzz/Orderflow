package com.sky.service.impl;

import com.sky.exception.BusinessException;
import com.sky.mapper.OrderMapper;
import com.sky.mapper.UserMapper;
import com.sky.service.ReportService;
import com.sky.vo.*;
import lombok.Cleanup;
import lombok.Data;
import lombok.SneakyThrows;
import org.apache.poi.xssf.usermodel.XSSFSheet;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import javax.servlet.ServletOutputStream;
import javax.servlet.http.HttpServletResponse;
import java.io.InputStream;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.*;

@Service
public class ReportServiceImpl implements ReportService {

    @Autowired
    private OrderMapper orderMapper;

    @Autowired
    private UserMapper userMapper;

    @Override
    public TurnoverReportVO getTurnoverStatistics(LocalDate begin, LocalDate end) {
        DateRange dateRange = checkDate(begin, end);
        begin = dateRange.getBegin();
        end = dateRange.getEnd();

        List<TurnoverDate> turnoverDates = orderMapper.getTurnoverList(begin, end);
        // Build the dateList string of TurnoverReportVO
        StringJoiner dateList = new StringJoiner(",");
        // Build the turnoverList string of TurnoverReportVO
        StringJoiner turnoverList = new StringJoiner(",");

        for (TurnoverDate turnover : turnoverDates) {
            dateList.add(turnover.date.toString());
            turnoverList.add(turnover.totalAmount.toString());
        }

        return TurnoverReportVO.builder()
                .dateList(dateList.toString())
                .turnoverList(turnoverList.toString())
                .build();
    }

    @Override
    public UserReportVO getUserStatistics(LocalDate begin, LocalDate end) {
        DateRange dateRange = checkDate(begin, end);
        begin = dateRange.getBegin();
        end = dateRange.getEnd();

        StringJoiner dateList = new StringJoiner(",");
        StringJoiner totalUserList = new StringJoiner(",");
        StringJoiner newUserList = new StringJoiner(",");

        List<UserDate> userDateList = userMapper.getUserStatistics(begin, end);
        for (UserDate userDate : userDateList) {
            dateList.add(userDate.date.toString());
            newUserList.add(userDate.dailyNewUsers.toString());
            totalUserList.add(userDate.cumulativeUsers.toString());
        }

        return UserReportVO.builder()
                .dateList(dateList.toString())
                .totalUserList(totalUserList.toString())
                .newUserList(newUserList.toString())
                .build();
    }

    @Override
    public OrderReportVO getOrdersStatistics(LocalDate begin, LocalDate end) {
        DateRange dateRange = checkDate(begin, end);
        begin = dateRange.getBegin();
        end = dateRange.getEnd();

        StringJoiner dateList = new StringJoiner(",");
        StringJoiner orderCountList = new StringJoiner(",");
        StringJoiner validOrderCountList = new StringJoiner(",");
        BigDecimal totalOrderCount = BigDecimal.ZERO;
        BigDecimal validOrderCount = BigDecimal.ZERO;

        List<OrderDate> orderDateList = orderMapper.getOrdersStatistics(begin, end);
        for (OrderDate orderDate : orderDateList) {
            totalOrderCount = totalOrderCount.add(new BigDecimal(orderDate.dailyNewOrders));
            validOrderCount = validOrderCount.add(new BigDecimal(orderDate.dailyEffectiveNewOrders));
            dateList.add(orderDate.date.toString());
            orderCountList.add(orderDate.dailyNewOrders.toString());
            validOrderCountList.add(orderDate.dailyEffectiveNewOrders.toString());
        }
        // Keep 4 decimal places, round half up
        // Use BigDecimal to avoid losing precision
        BigDecimal orderCompletionRate = totalOrderCount.signum() == 0
                ? BigDecimal.ZERO
                : validOrderCount.divide(totalOrderCount, 4, RoundingMode.HALF_UP);
        return OrderReportVO.builder()
                .dateList(dateList.toString())
                .totalOrderCount(totalOrderCount.intValue())
                .validOrderCount(validOrderCount.intValue())
                .orderCompletionRate(orderCompletionRate.doubleValue())
                .orderCountList(orderCountList.toString())
                .validOrderCountList(validOrderCountList.toString())
                .build();
    }

    @Override
    public SalesTop10ReportVO getSalesTop10(LocalDate begin, LocalDate end) {
        DateRange dateRange = checkDate(begin, end);
        begin = dateRange.getBegin();
        end = dateRange.getEnd();

        StringJoiner nameList = new StringJoiner(",");
        StringJoiner numberList = new StringJoiner(",");

        // Get the top 10
        List<SalesTop10> salesTop10DishList = orderMapper.getSaleDishTop10(begin, end);
        List<SalesTop10> salesTop10SetMealList = orderMapper.getSaleSetMealTop10(begin, end);

        Map<String, Integer> map = new HashMap<>();
        salesTop10DishList.forEach(item -> {
            map.merge(item.name, item.count, Integer::sum);
        });
        salesTop10SetMealList.forEach(item -> {
            map.merge(item.name, item.count, Integer::sum);
        });
        List<Map.Entry<String, Integer>> sorted10 = new ArrayList<>(map.entrySet());
        sorted10.sort((o1, o2) -> o2.getValue() - o1.getValue());

        for (int i = 0; i < sorted10.size(); i++) {
            if (i == 10) {
                break;
            }
            nameList.add(sorted10.get(i).getKey());
            numberList.add(sorted10.get(i).getValue().toString());
        }

        return SalesTop10ReportVO.builder()
                .nameList(nameList.toString())
                .numberList(numberList.toString())
                .build();
    }

    @Override
    @SneakyThrows
    public void exportExcel(HttpServletResponse httpServletResponse) {
        LocalDate begin = LocalDate.now().minusDays(30);
        LocalDate end = LocalDate.now().minusDays(1);
        BusinessDataVO businessData = orderMapper.getBusinessData(begin, end);

        @Cleanup InputStream in = this.getClass().getClassLoader().getResourceAsStream("template/business-data-report-template.xlsx");
        if (in == null) {
            throw new BusinessException("Template file does not exist");
        }
        @Cleanup XSSFWorkbook workbook = new XSSFWorkbook(in);
        XSSFSheet sheet = workbook.getSheet("Sheet1");
        sheet.getRow(1).getCell(1).setCellValue("Period: " + begin + "~" + end);
        sheet.getRow(3).getCell(2).setCellValue(businessData.getTurnover());
        sheet.getRow(3).getCell(4).setCellValue(businessData.getOrderCompletionRate());
        sheet.getRow(3).getCell(6).setCellValue(businessData.getNewUsers());
        sheet.getRow(4).getCell(2).setCellValue(businessData.getValidOrderCount());
        sheet.getRow(4).getCell(4).setCellValue(businessData.getUnitPrice());

        // Get the daily BusinessDataVO
        List<BusinessDataVO> businessDataVOList = orderMapper.getBusinessDataList(begin, end);
        for (int i = 0; i < businessDataVOList.size(); i++) {
            // Set date
            sheet.getRow(7 + i).getCell(1).setCellValue(begin.plusDays(i).toString());
            // Set turnover
            sheet.getRow(7 + i).getCell(2).setCellValue(businessDataVOList.get(i).getTurnover());
            // Set valid orders
            sheet.getRow(7 + i).getCell(3).setCellValue(businessDataVOList.get(i).getValidOrderCount());
            // Set order completion rate
            sheet.getRow(7 + i).getCell(4).setCellValue(businessDataVOList.get(i).getOrderCompletionRate());
            // Set average order value
            sheet.getRow(7 + i).getCell(5).setCellValue(businessDataVOList.get(i).getUnitPrice());
            // Set new users
            sheet.getRow(7 + i).getCell(6).setCellValue(businessDataVOList.get(i).getNewUsers());
        }

        httpServletResponse.setContentType("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet");
        httpServletResponse.setHeader("Content-Disposition", "attachment; filename=" + java.net.URLEncoder.encode("business-data-report.xlsx", "UTF-8"));
        @Cleanup ServletOutputStream outputStream = httpServletResponse.getOutputStream();
        workbook.write(outputStream);
    }

    private DateRange checkDate(LocalDate begin, LocalDate end) {
        if (begin == null && end == null) {
            throw new BusinessException("Range too large, please limit the time range");
        }
        if (begin == null) {
            // If the begin date is empty, default to 30 days before end
            begin = end.minusDays(29);
        }
        if (end == null) {
            // If the end date is empty, default to 30 days after begin
            end = begin.plusDays(29);
        }
        if (begin.isAfter(end)) {
            throw new BusinessException("Invalid time range");
        }
        if (ChronoUnit.DAYS.between(begin, end) > 30) {
            throw new BusinessException("Range exceeds 30 days, not supported");
        }
        return new DateRange(begin, end);
    }

    @Data
    static class DateRange {
        private final LocalDate begin;
        private final LocalDate end;
    }

    @Data
    public static class TurnoverDate {
        private LocalDate date;
        private Double totalAmount;
    }

    @Data
    public static class UserDate {
        private LocalDate date;
        private Integer dailyNewUsers;
        private Integer cumulativeUsers;
    }

    @Data
    public static class OrderDate {
        private LocalDate date;
        private Integer dailyNewOrders;
        private Integer dailyEffectiveNewOrders;
    }

    @Data
    public static class SalesTop10 {
        private String name;
        private Integer count;
    }
}

