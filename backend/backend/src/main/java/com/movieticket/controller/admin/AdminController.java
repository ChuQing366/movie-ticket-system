package com.movieticket.controller.admin;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.movieticket.common.PageResult;
import com.movieticket.common.Result;
import com.movieticket.entity.Cinema;
import com.movieticket.entity.Hall;
import com.movieticket.entity.Movie;
import com.movieticket.entity.Schedule;
import com.movieticket.service.*;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/admin")
@RequiredArgsConstructor
public class AdminController {

    private final MovieService movieService;
    private final ScheduleService scheduleService;
    private final CinemaService cinemaService;
    private final HallService hallService;
    private final OrderService orderService;

    @PostMapping("/movie")
    public Result<?> addMovie(@Valid @RequestBody Movie movie) {
        movieService.save(movie);
        return Result.success();
    }

    @PutMapping("/movie/{id}")
    public Result<?> updateMovie(@PathVariable Long id, @RequestBody Movie movie) {
        movie.setId(id);
        movieService.updateById(movie);
        return Result.success();
    }

    @DeleteMapping("/movie/{id}")
    public Result<?> deleteMovie(@PathVariable Long id) {
        movieService.removeById(id);
        return Result.success();
    }

    @GetMapping("/movie/list")
    public Result<PageResult<Movie>> movieList(
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "10") int size) {
        Page<Movie> p = movieService.page(new Page<>(page, size),
                new LambdaQueryWrapper<Movie>().orderByDesc(Movie::getCreatedAt));
        return Result.success(PageResult.of(p.getTotal(), p.getCurrent(), p.getSize(), p.getRecords()));
    }

    @PostMapping("/cinema")
    public Result<?> addCinema(@RequestBody Cinema cinema) {
        cinemaService.save(cinema);
        return Result.success();
    }

    @GetMapping("/cinema/list")
    public Result<PageResult<Cinema>> cinemaList(
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "10") int size) {
        Page<Cinema> p = cinemaService.page(new Page<>(page, size));
        return Result.success(PageResult.of(p.getTotal(), p.getCurrent(), p.getSize(), p.getRecords()));
    }

    @PostMapping("/hall")
    public Result<?> addHall(@RequestBody Hall hall) {
        hallService.save(hall);
        return Result.success();
    }

    @GetMapping("/hall/list")
    public Result<List<Hall>> hallList(@RequestParam Long cinemaId) {
        return Result.success(hallService.list(
                new LambdaQueryWrapper<Hall>().eq(Hall::getCinemaId, cinemaId)));
    }

    @PostMapping("/schedule")
    public Result<?> addSchedule(@RequestBody Schedule schedule) {
        if (!scheduleService.checkScheduleConflict(
                schedule.getHallId(), schedule.getStartTime(), schedule.getEndTime())) {
            return Result.error("排片时间冲突");
        }
        scheduleService.save(schedule);
        return Result.success();
    }

    @PutMapping("/schedule/{id}")
    public Result<?> updateSchedule(@PathVariable Long id, @RequestBody Schedule schedule) {
        schedule.setId(id);
        scheduleService.updateById(schedule);
        return Result.success();
    }

    @DeleteMapping("/schedule/{id}")
    public Result<?> deleteSchedule(@PathVariable Long id) {
        Schedule schedule = scheduleService.getById(id);
        if (schedule != null) {
            schedule.setStatus(0);
            scheduleService.updateById(schedule);
        }
        return Result.success();
    }

    @GetMapping("/order/list")
    public Result<?> orderList(
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(required = false) Integer status) {
        return Result.success(orderService.getUserOrders(null, page, size, status));
    }
}
