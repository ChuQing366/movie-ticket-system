package com.movieticket.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.movieticket.common.PageResult;
import com.movieticket.entity.Movie;

public interface MovieService extends IService<Movie> {
    PageResult<Movie> getMovieList(int page, int size, Integer status, String keyword);
    Movie getMovieDetail(Long id);
}
