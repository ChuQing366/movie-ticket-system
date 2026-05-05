package com.movieticket.vo;

import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@Data
public class OrderVO {
    private Long id;
    private String orderNo;
    private Long userId;
    private Long scheduleId;
    private String movieTitle;
    private String hallName;
    private LocalDateTime startTime;
    private LocalDateTime endTime;
    private BigDecimal totalAmount;
    private BigDecimal discountAmount;
    private BigDecimal payAmount;
    private Integer status;
    private Integer payType;
    private LocalDateTime payTime;
    private String ticketCode;
    private LocalDateTime expireTime;
    private List<String> seatInfos;
    private LocalDateTime createdAt;
}
