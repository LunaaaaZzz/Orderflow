package com.sky.controller.admin;

import com.sky.constant.JwtClaimsConstant;
import com.sky.dto.EmployeeDTO;
import com.sky.dto.EmployeeLoginDTO;
import com.sky.dto.EmployeePageQueryDTO;
import com.sky.entity.Employee;
import com.sky.properties.JwtProperties;
import com.sky.result.PageResult;
import com.sky.result.Result;
import com.sky.service.EmployeeService;
import com.sky.utils.JwtUtil;
import com.sky.valid.groups.Update;
import com.sky.vo.EmployeeLoginVO;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import io.swagger.annotations.ApiParam;
import lombok.extern.slf4j.Slf4j;
import org.hibernate.validator.constraints.Range;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import javax.validation.Valid;
import javax.validation.constraints.NotNull;
import java.util.HashMap;
import java.util.Map;

/**
 * Employee management
 */
@RestController
@RequestMapping("/admin/employee")
@Slf4j
@Api(tags = "Employee APIs")
@Validated
public class EmployeeController {

    @Autowired
    private EmployeeService employeeService;
    @Autowired
    private JwtProperties jwtProperties;

    /**
     * Login
     *
     * @param employeeLoginDTO
     * @return
     */
    @PostMapping("/login")
    @ApiOperation("Employee login")
    public Result<EmployeeLoginVO> login(@RequestBody @Valid EmployeeLoginDTO employeeLoginDTO) {
        log.info("Employee login: {}", employeeLoginDTO);

        Employee employee = employeeService.login(employeeLoginDTO);

        //After successful login, generate the JWT
        Map<String, Object> claims = new HashMap<>();
        claims.put(JwtClaimsConstant.EMP_ID, employee.getId());
        String token = JwtUtil.createJWT(
                jwtProperties.getAdminSecretKey(),
                jwtProperties.getAdminTtl(),
                claims);

        EmployeeLoginVO employeeLoginVO = EmployeeLoginVO.builder()
                .id(employee.getId())
                .userName(employee.getUsername())
                .name(employee.getName())
                .token(token)
                .build();

        return Result.success(employeeLoginVO);
    }

    /**
     * Logout
     *
     * @return
     */
    @PostMapping("/logout")
    @ApiOperation("Log out")
    public Result<String> logout() {
        return Result.success();
    }

    @PostMapping
    @ApiOperation("Add employee")
    public Result<?> save(@RequestBody @Valid EmployeeDTO employeeDTO) {
        log.info("Add employee: {}", employeeDTO);
        return employeeService.save(employeeDTO) ? Result.success(null) : Result.error("Add failed");
    }

    @GetMapping("/page")
    @ApiOperation("Get employee list")
    public Result<PageResult<Employee>> listEmployee(EmployeePageQueryDTO employeePageQueryDTO) {
        log.info("Employee page query, params: {}", employeePageQueryDTO);
        PageResult<Employee> employeePageResult = employeeService.listEmployee(employeePageQueryDTO);
        return Result.success(employeePageResult);
    }

    @PostMapping("/status/{status}")
    @ApiOperation("Update employee status")
    public Result<?> changeEmployeeStatus(
            @ApiParam(value = "Employee status", required = true)
            @PathVariable
            @Range(max = 1L, message = "status is invalid")
            @NotNull(message = "status is required")
            Integer status,

            @RequestParam
            @NotNull(message = "Employee ID is required")
            @ApiParam(value = "Employee ID", required = true)
            Long id
    ) {
        log.info("Update employee status, id: {}, status: {}", id, status);
        employeeService.changeEmployeeStatus(status, id);
        return Result.success();
    }

    @GetMapping("/{id}")
    @ApiOperation("Get employee by ID")
    public Result<Employee> getEmployeeById(
            @PathVariable
            @ApiParam(value = "Employee ID", required = true)
            @NotNull(message = "Employee ID is required")
            Long id
    ) {
        log.info("Get employee info, id: {}", id);
        Employee employee = employeeService.getEmployeeById(id);
        return Result.success(employee);
    }

    @PutMapping
    @ApiOperation("Update employee info")
    public Result<?> updateEmployee(@RequestBody @Validated(Update.class) EmployeeDTO employeeDTO) {
        log.info("Edit employee info: {}", employeeDTO);
        employeeService.updateEmployee(employeeDTO);
        return Result.success();
    }
}
