package com.movieticket.controller.user;

import com.movieticket.common.PageResult;
import com.movieticket.common.Result;
import com.movieticket.entity.Movie;
import com.movieticket.service.MovieService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/movie")
@RequiredArgsConstructor
public class MovieController {

    private final MovieService movieService;

    @GetMapping("/list")
    public Result<PageResult<Movie>> list(
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(required = false) Integer status,
            @RequestParam(required = false) String keyword) {
        return Result.success(movieService.getMovieList(page, size, status, keyword));
    }

    @GetMapping("/{id}")
    public Result<Movie> detail(@PathVariable Long id) {
        return Result.success(movieService.getMovieDetail(id));
    }

    @GetMapping("/hot")
    public Result<PageResult<Movie>> hotMovies(
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "10") int size) {
        return Result.success(movieService.getMovieList(page, size, 1, null));
    }

    @GetMapping("/coming")
    public Result<PageResult<Movie>> comingMovies(
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "10") int size) {
        return Result.success(movieService.getMovieList(page, size, 0, null));
    }
}
