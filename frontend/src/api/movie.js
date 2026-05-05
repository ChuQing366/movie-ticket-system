import request from '../utils/request'

export const getMovieList = (params) => request.get('/movie/list', { params })
export const getHotMovies = (params) => request.get('/movie/hot', { params })
export const getComingMovies = (params) => request.get('/movie/coming', { params })
export const getMovieDetail = (id) => request.get(`/movie/${id}`)
