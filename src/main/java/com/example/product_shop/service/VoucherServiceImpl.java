package com.example.product_shop.service;


import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.example.product_shop.Mapper.VoucherMapper;
import com.example.product_shop.Mapper.userVoucherMapper;
import com.example.product_shop.pojo.Voucher;
import net.bytebuddy.asm.Advice;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;


@Service
public class VoucherServiceImpl extends ServiceImpl<VoucherMapper, Voucher> implements VoucherService {
    private static final String VOUCHER_SUCCESS_STREAM = "stream:voucher:success";
    @Autowired

    private RedisTemplate<String,Object> redisTemplate;
    @Autowired
    private VoucherMapper voucherMapper;
    @Autowired
    private userVoucherMapper userVoucherMapper;
    @Override
    public boolean save(Voucher voucher) {
        // 强制设置当前时间，覆盖null值（无论自动填充是否生效）
        LocalDateTime now = LocalDateTime.now();
        voucher.setCreateTime(now);
        voucher.setUpdateTime(now);

        // 调用父类保存方法
        return super.save(voucher);
    }

    //抢购秒杀卷
    @Override
    public boolean getVoucher(Long voucherId) {
        String Key = "voucher:"+voucherId;
//        redisTemplate.opsForValue().set(Key,voucherMapper.getvoucherNumber());
        Long currentStock = redisTemplate.opsForValue().decrement(Key);
        if (currentStock < 0 || currentStock == null){
            //库存异常，回滚
            redisTemplate.opsForValue().increment(Key);
            return false;
        }

        //加入消息队列
        sendVoucherSuccessMessage(voucherId);

        //扣减库存
        Object o = redisTemplate.opsForList().rightPop(VOUCHER_SUCCESS_STREAM);
        if (voucherMapper.getvoucherNumber(voucherId) == 0 ){
            return false;
        }
        voucherMapper.decrementStock(voucherId);

        //创建用户秒杀卷信息
        userVoucherMapper.insertUserVoucher(1L,voucherId);
        return  true;
    }
    /**
     * 发送“秒杀成功”消息到Redis Stream队列
     * @param voucherId 秒杀券ID（可根据需求补充用户ID、抢购时间等字段）
     */
    // 修改消息发送方法，使用 List 的 LPUSH
    private void sendVoucherSuccessMessage(Long voucherId) {
        Map<String, Object> message = new HashMap<>();
        message.put("voucherId", voucherId);
        message.put("userId", 1); // 确保实现此方法
        message.put("seckillTime", System.currentTimeMillis());

        // 关键：使用 List 的 leftPush 发送消息，替代 Stream 的 XADD
        redisTemplate.opsForList().leftPush(VOUCHER_SUCCESS_STREAM, message);
    }

}