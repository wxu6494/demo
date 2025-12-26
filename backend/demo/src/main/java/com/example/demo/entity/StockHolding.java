package com.example.demo.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

/**
 * 持股关系表
 */
@Data
@TableName("stock_holding")
public class StockHolding {
    
    @TableId(type = IdType.AUTO)
    private Long id;
    
    private String companyCode;
    
    private Long shareholderId;
    
    private Integer shareCount;
}
