package com.movieticket.vo;

import lombok.Data;

import java.util.List;
import java.util.Map;

@Data
public class SeatVO {
    private Long scheduleId;
    private Long hallId;
    private String hallName;
    private Integer rowCount;
    private Integer colCount;
    private List<SeatInfo> seats;

    @Data
    public static class SeatInfo {
        private Long id;
        private Integer rowNum;
        private Integer colNum;
        private Integer seatType;
        private Integer status;
    }
}
