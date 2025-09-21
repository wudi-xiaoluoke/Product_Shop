package com.example.product_shop.pojo;

import com.baomidou.mybatisplus.annotation.FieldFill;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
@Data
@NoArgsConstructor
@AllArgsConstructor
@TableName("voucher")
public class Voucher {
    private Integer Id ;//主键id
    private Integer ShopId;//商铺id
    private String Title;//代金卷标题
    private String SubTitle;//副标题
    private String Rules;//使用规则
    private Integer PayValue;//支付金额 单位是分 200 是2元
    private Integer ActualValue; //抵扣金额，单位是分
    private Integer Type;//0，普通卷 1，秒杀卷
    private Integer Status;//1，上架  2，下架  3，过期
    // 新增：插入时自动填充（创建时间）
    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;//创建时间

    // 新增：插入和更新时自动填充（更新时间）
    @TableField(fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updateTime;//更新时间

    private Integer VoucherNumber;//优惠卷库存

}
