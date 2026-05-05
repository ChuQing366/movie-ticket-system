package com.movieticket.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.movieticket.entity.Schedule;
import com.movieticket.mapper.ScheduleMapper;
import com.movieticket.service.ScheduleService;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class ScheduleServiceImpl extends ServiceImpl<ScheduleMapper, Schedule> implements ScheduleService {

    @Override
    public List<Schedule> getSchedulesByMovie(Long movieId, LocalDateTime date) {
        LocalDateTime startOfDay = date.toLocalDate().atStartOfDay();
        LocalDateTime endOfDay = startOfDay.plusDays(1);
        return this.getBaseMapper().findByMovieAndDate(movieId, startOfDay, endOfDay);
    }

    @Override
    public boolean checkScheduleConflict(Long hallId, LocalDateTime startTime, LocalDateTime endTime) {
        List<Schedule> conflicts = this.getBaseMapper().findConflictingSchedules(hallId, startTime, endTime);
        return conflicts.isEmpty();
    }
}
