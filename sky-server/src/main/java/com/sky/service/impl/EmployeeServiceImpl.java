package com.sky.service.impl;

import com.github.pagehelper.Page;
import com.github.pagehelper.PageHelper;
import com.sky.constant.MessageConstant;
import com.sky.constant.PasswordConstant;
import com.sky.constant.StatusConstant;
import com.sky.dto.EmployeeDTO;
import com.sky.dto.EmployeeLoginDTO;
import com.sky.dto.EmployeePageQueryDTO;
import com.sky.entity.Employee;
import com.sky.exception.AccountLockedException;
import com.sky.exception.AccountNotFoundException;
import com.sky.exception.BusinessException;
import com.sky.exception.PasswordErrorException;
import com.sky.mapper.EmployeeMapper;
import com.sky.result.PageResult;
import com.sky.service.EmployeeService;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.util.DigestUtils;
import java.util.Objects;

@Service
public class EmployeeServiceImpl implements EmployeeService {

    @Autowired
    private EmployeeMapper employeeMapper;

    /**
     * Employee login
     *
     * @param employeeLoginDTO
     * @return
     */
    public Employee login(EmployeeLoginDTO employeeLoginDTO) {
        String username = employeeLoginDTO.getUsername();
        String password = DigestUtils.md5DigestAsHex(employeeLoginDTO.getPassword().getBytes());

        //1. Query the employee by username
        Employee employee = employeeMapper.getByUsername(username);

        //2. Handle error cases (username not found, wrong password, account locked)
        if (employee == null) {
            //Account does not exist
            throw new AccountNotFoundException(MessageConstant.ACCOUNT_NOT_FOUND);
        }

        //Compare passwords
        if (!password.equals(employee.getPassword())) {
            //Incorrect password
            throw new PasswordErrorException(MessageConstant.PASSWORD_ERROR);
        }

        if (Objects.equals(employee.getStatus(), StatusConstant.DISABLE)) {
            //Account is locked
            throw new AccountLockedException(MessageConstant.ACCOUNT_LOCKED);
        }

        //3. Return the entity
        return employee;
    }

    @Override
    public boolean save(EmployeeDTO employeeDTO) {

        // Check whether the username to add is already taken
        Employee em = employeeMapper.getByUsername(employeeDTO.getUsername());
        if (em != null) {
            throw new BusinessException(employeeDTO.getUsername() + "Username is already registered");
        }

        Employee employee = new Employee();
        BeanUtils.copyProperties(employeeDTO, employee);

//        LocalDateTime now = LocalDateTime.now();
//        employee.setCreateTime(now);
//        employee.setUpdateTime(now);

        // Set the default password
        employee.setPassword(DigestUtils.md5DigestAsHex(PasswordConstant.DEFAULT_PASSWORD.getBytes()));
        // The database default status is 1

        // threadLocal Get the current logged-in user
//        Long empId = BaseContext.getCurrentId();
//        employee.setCreateUser(empId);
//        employee.setUpdateUser(empId);
        return employeeMapper.insertEmployee(employee) > 0;
    }

    @Override
    public PageResult<Employee> listEmployee(EmployeePageQueryDTO employeePageQueryDTO) {
        Page<Employee> employeePage = PageHelper.startPage(employeePageQueryDTO.getPage(), employeePageQueryDTO.getPageSize())
                .doSelectPage(() -> employeeMapper.listEmployee(employeePageQueryDTO));
        return new PageResult<>(employeePage.getTotal(), employeePage.getResult(), employeePage.getPageSize(), employeePage.getPageNum());
    }

    @Override
    public void changeEmployeeStatus(Integer status, Long id) {
        Employee employee = getEmployeeById(id);

        employee.setStatus(status);
//        employee.setUpdateUser(BaseContext.getCurrentId());
//        employee.setUpdateTime(LocalDateTime.now());

        employeeMapper.update(employee);
    }

    @Override
    public Employee getEmployeeById(Long id) {
        Employee employee = employeeMapper.getById(id);
        if (employee == null){
            throw new BusinessException("Employee id does not exist");
        }
        return employee;
    }

    @Override
    public void updateEmployee(EmployeeDTO employeeDTO) {
        Employee employee = getEmployeeById(employeeDTO.getId());

        BeanUtils.copyProperties(employeeDTO, employee);
//        employee.setUpdateUser(BaseContext.getCurrentId());
//        employee.setUpdateTime(LocalDateTime.now());

        employeeMapper.update(employee);
    }

}
