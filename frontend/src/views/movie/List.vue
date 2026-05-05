<template>
  <div class="movie-list-page">
    <div class="filter-bar">
      <el-input v-model="keyword" placeholder="搜索电影" prefix-icon="Search" style="width: 200px" @keyup.enter="fetchMovies" />
      <el-select v-model="status" placeholder="电影状态" style="width: 150px" @change="fetchMovies">
        <el-option label="全部" :value="null" />
        <el-option label="正在热映" :value="1" />
        <el-option label="即将上映" :value="0" />
      </el-select>
    </div>

    <div class="movie-grid">
      <div v-for="movie in movies" :key="movie.id" class="movie-card" @click="$router.push(`/movies/${movie.id}`)">
        <img :src="movie.poster || '/default-poster.jpg'" :alt="movie.title" />
        <div class="movie-info">
          <h3>{{ movie.title }}</h3>
          <p>{{ movie.type }} | {{ movie.duration }}分钟</p>
          <p>{{ movie.score ? movie.score + '分' : '暂无评分' }}</p>
        </div>
      </div>
    </div>

    <el-pagination
      v-model:current-page="page"
      v-model:page-size="size"
      :total="total"
      layout="prev, pager, next"
      @current-change="fetchMovies"
    />
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { getMovieList } from '../../api/movie'

const movies = ref([])
const page = ref(1)
const size = ref(12)
const total = ref(0)
const keyword = ref('')
const status = ref(null)

const fetchMovies = async () => {
  const res = await getMovieList({ page: page.value, size: size.value, keyword: keyword.value, status: status.value })
  movies.value = res.data.records
  total.value = res.data.total
}

onMounted(fetchMovies)
</script>

<style scoped>
.movie-list-page {
  max-width: 1200px;
  margin: 0 auto;
}

.filter-bar {
  display: flex;
  gap: 15px;
  margin-bottom: 20px;
}

.movie-grid {
  display: grid;
  grid-template-columns: repeat(auto-fill, minmax(200px, 1fr));
  gap: 20px;
  margin-bottom: 30px;
}

.movie-card {
  cursor: pointer;
  transition: transform 0.3s;
}

.movie-card:hover {
  transform: translateY(-5px);
}

.movie-card img {
  width: 100%;
  aspect-ratio: 2/3;
  object-fit: cover;
  border-radius: 8px;
}

.movie-info {
  padding: 10px 0;
}

.movie-info h3 {
  font-size: 16px;
  margin: 0 0 5px;
  white-space: nowrap;
  overflow: hidden;
  text-overflow: ellipsis;
}

.movie-info p {
  font-size: 14px;
  color: #909399;
  margin: 0 0 3px;
}

.el-pagination {
  justify-content: center;
}
</style>
