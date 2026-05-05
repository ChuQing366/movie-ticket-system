package com.movieticket.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.movieticket.entity.Schedule;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.time.LocalDateTime;
import java.util.List;

public interface ScheduleMapper extends BaseMapper<Schedule> {

    @Select("SELECT * FROM schedule WHERE hall_id = #{hallId} " +
            "AND start_time < #{endTime} AND end_time > #{startTime} AND status = 1")
    List<Schedule> findConflictingSchedules(
            @Param("hallId") Long hallId,
            @Param("startTime") LocalDateTime startTime,
            @Param("endTime") LocalDateTime endTime);

    @Select("SELECT s.* FROM schedule s " +
            "INNER JOIN movie m ON s.movie_id = m.id " +
            "WHERE m.id = #{movieId} AND s.start_time >= #{startTime} " +
            "AND s.start_time < #{endTime} AND s.status = 1 " +
            "ORDER BY s.start_time")
    List<Schedule> findByMovieAndDate(
            @Param("movieId") Long movieId,
            @Param("startTime") LocalDateTime startTime,
            @Param("endTime") LocalDateTime endTime);
}
