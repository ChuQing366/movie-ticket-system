package com.movieticket.controller.user;

import com.movieticket.common.Result;
import com.movieticket.entity.Schedule;
import com.movieticket.service.ScheduleService;
import lombok.RequiredArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.List;

@RestController
@RequestMapping("/api/schedule")
@RequiredArgsConstructor
public class ScheduleController {

    private final ScheduleService scheduleService;

    @GetMapping("/list")
    public Result<List<Schedule>> list(
            @RequestParam Long movieId,
            @RequestParam @DateTimeFormat(pattern = "yyyy-MM-dd") LocalDateTime date) {
        return Result.success(scheduleService.getSchedulesByMovie(movieId, date));
    }

    @GetMapping("/{id}")
    public Result<Schedule> detail(@PathVariable Long id) {
        return Result.success(scheduleService.getById(id));
    }
}
