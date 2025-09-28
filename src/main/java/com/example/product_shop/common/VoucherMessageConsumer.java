package com.example.product_shop.common;

import com.example.product_shop.Mapper.VoucherMapper;
import com.example.product_shop.Mapper.userVoucherMapper;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Component;

import javax.annotation.PostConstruct;
import java.util.Map;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;

@Component
public class VoucherMessageConsumer {
    private static final String VOUCHER_QUEUE_KEY = "queue:voucher:success"; // 与生产者一致

    @Autowired
    private RedisTemplate<String, Object> redisTemplate;

    @Autowired
    private VoucherMapper voucherMapper;

    @Autowired
    private userVoucherMapper userVoucherMapper;

    private final ObjectMapper objectMapper = new ObjectMapper();
    private final ExecutorService executor = Executors.newFixedThreadPool(5);

    @PostConstruct
    public void startConsumer() {
        executor.execute(() -> {
            while (true) {
                try {
                    // 关键：使用 List 的 rightPop 阻塞获取消息，替代 Stream 的读取
                    Object message = redisTemplate.opsForList().rightPop(VOUCHER_QUEUE_KEY, 3, TimeUnit.SECONDS);

                    if (message != null) {
                        // 处理消息（转换为 Map）
                        Map<String, Object> msgMap = (Map<String, Object>) message;
                        Long voucherId = Long.parseLong(msgMap.get("voucherId").toString());
                        Long userId = Long.parseLong(msgMap.get("userId").toString());

                        // 扣减数据库库存
                        int rows = voucherMapper.decrementStock(voucherId);
                        if (rows > 0) {
                            // 插入用户优惠券记录
                            userVoucherMapper.insertUserVoucher(1L, voucherId);
                            System.out.println("用户" + userId + "成功领取优惠券" + voucherId);
                        }
                    }
                } catch (Exception e) {
                    System.err.println("消息处理异常：" + e.getMessage());
                    try {
                        Thread.sleep(1000);
                    } catch (InterruptedException ie) {
                        Thread.currentThread().interrupt();
                    }
                }
            }
        });
    }
}