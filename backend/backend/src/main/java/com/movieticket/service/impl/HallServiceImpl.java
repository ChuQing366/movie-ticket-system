package com.movieticket.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.movieticket.entity.Hall;
import com.movieticket.mapper.HallMapper;
import com.movieticket.service.HallService;
import org.springframework.stereotype.Service;

@Service
public class HallServiceImpl extends ServiceImpl<HallMapper, Hall> implements HallService {
}
