package com.movieticket.controller.user;

import com.movieticket.common.Result;
import com.movieticket.service.SeatService;
import com.movieticket.vo.SeatVO;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/seat")
@RequiredArgsConstructor
public class SeatController {

    private final SeatService seatService;

    @GetMapping("/{scheduleId}")
    public Result<SeatVO> getSeatMap(@PathVariable Long scheduleId) {
        return Result.success(seatService.getSeatMap(scheduleId));
    }

    @PostMapping("/lock")
    public Result<?> lockSeats(
            @RequestBody Map<String, Object> params,
            @AuthenticationPrincipal UserDetails userDetails) {
        Long scheduleId = Long.valueOf(params.get("scheduleId").toString());
        @SuppressWarnings("unchecked")
        List<Long> seatIds = (List<Long>) params.get("seatIds");
        boolean success = seatService.lockSeats(scheduleId, seatIds, userDetails.getUsername());
        return success ? Result.success() : Result.error("座位已被选择");
    }

    @PostMapping("/unlock")
    public Result<?> unlockSeats(
            @RequestBody Map<String, Object> params,
            @AuthenticationPrincipal UserDetails userDetails) {
        Long scheduleId = Long.valueOf(params.get("scheduleId").toString());
        @SuppressWarnings("unchecked")
        List<Long> seatIds = (List<Long>) params.get("seatIds");
        seatService.unlockSeats(scheduleId, seatIds, userDetails.getUsername());
        return Result.success();
    }
}
