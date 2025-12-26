package com.example.demo.dto;
import lombok.Data;

@Data
public class ShareholderPortfolioDTO {
    private String companyCode;
    private String companyName;
    private Integer shareCount;
}