package com.sky.controller.user;

import com.sky.context.BaseContext;
import com.sky.entity.AddressBook;
import com.sky.result.Result;
import com.sky.service.AddressService;
import com.sky.valid.groups.Add;
import com.sky.valid.groups.Update;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import io.swagger.annotations.ApiParam;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@Slf4j
@Api(tags = "Address book APIs")
@Validated
@RequestMapping("/user/addressBook")
public class AddressController {

    @Autowired
    private AddressService addressService;

    @PostMapping
    @ApiOperation("Add address")
    public Result<?> saveAddress(@RequestBody @Validated(Add.class) AddressBook addressBook) {
        log.info("Add address: {}", addressBook);
        boolean result = addressService.saveAddress(addressBook);
        return result ? Result.success() : Result.error("Add failed");
    }

    @GetMapping("/list")
    @ApiOperation("Get all addresses of the current user")
    public Result<List<AddressBook>> getAllAddress() {
        log.info("Get all addresses of the current user, user ID: {}", BaseContext.getCurrentId());
        List<AddressBook> addresses = addressService.getAllAddress();
        return Result.success(addresses);
    }

    @GetMapping("/default")
    @ApiOperation("Get default address")
    public Result<AddressBook> getDefaultAddress() {
        log.info("Get the default address of the current user, Current user ID: {}", BaseContext.getCurrentId());
        AddressBook defaultAddress = addressService.getDefaultAddress();
        return Result.success(defaultAddress);
    }

    @PutMapping("/default")
    @ApiOperation("Set as default address")
    public Result<?> setDefaultAddress(@RequestBody AddressBook addressBook) {
        log.info("Set default address, address ID: {}", addressBook.getId());
        boolean result = addressService.setDefaultAddress(addressBook.getId());
        return result ? Result.success() : Result.error("Update failed");
    }

    @GetMapping("/{id}")
    @ApiOperation("Get address by ID")
    public Result<AddressBook> getAddressById(@PathVariable @ApiParam(value = "Address ID", required = true) Long id) {
        log.info("Get address by ID, ID: {}", id);
        AddressBook addressBook = addressService.getAddressById(id);
        return Result.success(addressBook);
    }

    @DeleteMapping
    @ApiOperation("Delete address by ID")
    public Result<?> deleteAddressById(@RequestParam @ApiParam(value = "Address ID", required = true) Long id) {
        log.info("Delete address by ID, ID: {}", id);
        boolean result = addressService.deleteAddressById(id);
        return result ? Result.success() : Result.error("Delete failed");
    }

    @PutMapping
    @ApiOperation("Update address")
    public Result<?> updateAddress(@RequestBody @Validated(Update.class) AddressBook addressBook) {
        log.info("Update address: {}", addressBook);
        boolean result = addressService.updateAddress(addressBook);
        return result ? Result.success() : Result.error("Update failed");
    }
}
