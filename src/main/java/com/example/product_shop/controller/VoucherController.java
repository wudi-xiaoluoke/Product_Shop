package com.example.product_shop.controller;

import com.example.product_shop.pojo.Result;
import com.example.product_shop.pojo.Voucher;
import com.example.product_shop.service.VoucherService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDateTime;
import java.util.concurrent.TimeUnit;

@RestController
@RequestMapping("api/voucher")
public class VoucherController {
    @Autowired
    private VoucherService voucherService;
    @PostMapping
    public Result save(@RequestBody Voucher voucher){


        boolean success = voucherService.save(voucher);
        return  success?  Result.success(1): Result.success(0);
    }
}
