package com.movieticket.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.movieticket.entity.Cinema;
import com.movieticket.mapper.CinemaMapper;
import com.movieticket.service.CinemaService;
import org.springframework.stereotype.Service;

@Service
public class CinemaServiceImpl extends ServiceImpl<CinemaMapper, Cinema> implements CinemaService {
}
