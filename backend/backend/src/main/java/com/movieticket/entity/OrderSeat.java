package com.movieticket.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;

@Data
@TableName("order_seat")
public class OrderSeat {
    @TableId(type = IdType.AUTO)
    private Long id;

    private Long orderId;

    private Long scheduleId;

    private Long seatId;

    private String seatInfo;

    private Integer status;
}
