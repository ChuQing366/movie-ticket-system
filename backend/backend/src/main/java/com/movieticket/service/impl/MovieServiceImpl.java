package com.movieticket.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.movieticket.common.BusinessException;
import com.movieticket.common.PageResult;
import com.movieticket.entity.Movie;
import com.movieticket.mapper.MovieMapper;
import com.movieticket.service.MovieService;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

@Service
public class MovieServiceImpl extends ServiceImpl<MovieMapper, Movie> implements MovieService {

    @Override
    public PageResult<Movie> getMovieList(int page, int size, Integer status, String keyword) {
        LambdaQueryWrapper<Movie> wrapper = new LambdaQueryWrapper<>();
        if (status != null) {
            wrapper.eq(Movie::getStatus, status);
        }
        if (StringUtils.hasText(keyword)) {
            wrapper.like(Movie::getTitle, keyword);
        }
        wrapper.orderByDesc(Movie::getSortOrder)
               .orderByDesc(Movie::getReleaseDate);

        Page<Movie> moviePage = this.page(new Page<>(page, size), wrapper);
        return PageResult.of(moviePage.getTotal(), moviePage.getCurrent(), moviePage.getSize(), moviePage.getRecords());
    }

    @Override
    public Movie getMovieDetail(Long id) {
        Movie movie = this.getById(id);
        if (movie == null) {
            throw new BusinessException("电影不存在");
        }
        return movie;
    }
}
