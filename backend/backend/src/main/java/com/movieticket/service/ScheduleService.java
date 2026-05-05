package com.movieticket.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.movieticket.entity.Schedule;

import java.time.LocalDateTime;
import java.util.List;

public interface ScheduleService extends IService<Schedule> {
    List<Schedule> getSchedulesByMovie(Long movieId, LocalDateTime date);
    boolean checkScheduleConflict(Long hallId, LocalDateTime startTime, LocalDateTime endTime);
}
