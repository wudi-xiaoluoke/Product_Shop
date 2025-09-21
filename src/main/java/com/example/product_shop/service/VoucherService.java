package com.example.product_shop.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.example.product_shop.pojo.Voucher;
import org.springframework.stereotype.Service;


public interface VoucherService extends IService<Voucher> {
    boolean save(Voucher voucher);
}
