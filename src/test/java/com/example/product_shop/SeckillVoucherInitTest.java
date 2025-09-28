package com.example.product_shop;

import com.example.product_shop.Mapper.VoucherMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.data.redis.core.RedisTemplate;

// 加上@SpringBootTest注解，才能正常加载Spring上下文和注入Bean
@SpringBootTest
public class SeckillVoucherInitTest {

    @Autowired
    private RedisTemplate<Object,Object> redisTemplate;  // 建议指定泛型

    @Autowired
    private VoucherMapper voucherMapper;

    // 测试方法需要单独定义，并且添加@Test注解
    @Test
    public void initVoucherStockToRedis() {
        try {
            // 1. 获取秒杀券ID和库存数量（假设你的Mapper有这两个方法）
            Integer voucherId = voucherMapper.getvoucherid();  // 注意方法名规范，首字母小写
            Integer stockNumber = voucherMapper.getvoucherNumber(voucherId);  // 建议传入ID获取对应库存

            // 2. 验证数据有效性
            if (voucherId == null || stockNumber == null || stockNumber <= 0) {
                System.out.println("秒杀券数据无效，无法初始化Redis库存");
                return;
            }

            // 3. 定义Redis键（使用规范的业务前缀）
            String stockKey = "seckill:voucher:stock:" + voucherId;

            // 4. 存入Redis（建议设置过期时间，避免长期占用内存）
            redisTemplate.opsForValue().set(stockKey, stockNumber);

            System.out.println("秒杀券库存初始化成功！券ID：" + voucherId + "，库存数量：" + stockNumber);
        } catch (Exception e) {
            System.err.println("初始化秒杀券库存失败：" + e.getMessage());
            e.printStackTrace();
        }
    }
}
