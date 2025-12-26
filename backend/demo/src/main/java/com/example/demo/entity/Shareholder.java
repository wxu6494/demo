package com.example.demo.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

@Data
@TableName("shareholder")
public class Shareholder {
    @TableId(value = "id", type = IdType.AUTO)
    private Long id;

    private String name;
}
