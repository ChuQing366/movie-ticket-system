package com.movieticket.service;

import com.movieticket.vo.SeatVO;

import java.util.List;

public interface SeatService {
    SeatVO getSeatMap(Long scheduleId);
    boolean lockSeats(Long scheduleId, List<Long> seatIds, String userId);
    void unlockSeats(Long scheduleId, List<Long> seatIds, String userId);
    boolean areSeatsAvailable(Long scheduleId, List<Long> seatIds);
}
