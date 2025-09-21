package com.example.product_shop.service;


import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.example.product_shop.Mapper.VoucherMapper;
import com.example.product_shop.pojo.Voucher;
import com.example.product_shop.service.VoucherService;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.Collection;

@Service
public class VoucherServiceImpl extends ServiceImpl<VoucherMapper, Voucher> implements VoucherService {

    @Override
    public boolean save(Voucher voucher) {
        // 强制设置当前时间，覆盖null值（无论自动填充是否生效）
        LocalDateTime now = LocalDateTime.now();
        voucher.setCreateTime(now);
        voucher.setUpdateTime(now);

        // 调用父类保存方法
        return super.save(voucher);
    }

}