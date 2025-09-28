package com.example.product_shop.controller;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.example.product_shop.pojo.Result;
import com.example.product_shop.pojo.Voucher;
import com.example.product_shop.service.VoucherService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.List;
import java.util.concurrent.TimeUnit;

@RestController
@RequestMapping("api/voucher")
public class VoucherController {

    @Autowired
    private VoucherService voucherService;

    //创建秒杀卷
    @PostMapping
    public Result save(@RequestBody Voucher voucher){


        boolean success = voucherService.save(voucher);
        return  success?  Result.success(1): Result.success(0);
    }

    @GetMapping
    // 查询所有秒杀券
    public Result<List<Voucher>> getAllVoucher() {
        // 创建查询条件构造器
        QueryWrapper<Voucher> queryWrapper = new QueryWrapper<>();
        // 假设秒杀券的类型字段为 type，且值为 1 代表秒杀券
        queryWrapper.eq("type", 1); // 只查询类型为秒杀券的数据

        // 调用 MyBatis-Plus 的 list 方法查询
        return Result.success(voucherService.list(queryWrapper));
    }

    /**
     * 抢秒杀卷
     */

    @PostMapping("/put/{vouCherId}")
    public Result getVoucher(@PathVariable Long vouCherId ){
        boolean voucher = voucherService.getVoucher(vouCherId);
        if (voucher){
            return Result.success();
        }else{
            return Result.error("秒杀卷已空");
        }

    }
}
