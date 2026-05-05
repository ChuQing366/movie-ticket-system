package com.movieticket.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@TableName("hall")
public class Hall {
    @TableId(type = IdType.AUTO)
    private Long id;

    private Long cinemaId;

    private String name;

    private Integer rowCount;

    private Integer colCount;

    private Integer seatCount;

    private Integer status;

    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createdAt;

    @TableField(fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updatedAt;
}
