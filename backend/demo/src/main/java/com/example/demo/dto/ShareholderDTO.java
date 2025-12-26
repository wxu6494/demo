package com.example.demo.dto;
import lombok.Data;

@Data
public class ShareholderDTO {
    private Long shareholderId;
    private String shareholderName;
    private Integer shareCount;
}