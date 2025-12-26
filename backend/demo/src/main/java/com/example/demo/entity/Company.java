package com.example.demo.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

@Data
@TableName("company") // 对应数据库表名
public class Company {

    /**
     * 股票代码
     * type = IdType.INPUT: 意思是插入时，会手动给它赋值，不用数据库自增
     */
    @TableId(value = "code", type = IdType.INPUT)
    private String code;

    private String name;
}