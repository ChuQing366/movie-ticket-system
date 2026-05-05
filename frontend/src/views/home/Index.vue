<template>
  <div class="home-page">
    <el-carousel height="400px" class="banner">
      <el-carousel-item v-for="movie in hotMovies" :key="movie.id">
        <div class="banner-item" @click="$router.push(`/movies/${movie.id}`)">
          <img :src="movie.poster || '/default-poster.jpg'" :alt="movie.title" />
          <div class="banner-overlay">
            <h2>{{ movie.title }}</h2>
            <p>{{ movie.type }} | {{ movie.duration }}分钟</p>
          </div>
        </div>
      </el-carousel-item>
    </el-carousel>

    <section class="movie-section">
      <div class="section-header">
        <h2>正在热映</h2>
        <el-button type="primary" text @click="$router.push('/movies')">查看更多</el-button>
      </div>
      <div class="movie-grid">
        <div v-for="movie in hotMovies" :key="movie.id" class="movie-card" @click="$router.push(`/movies/${movie.id}`)">
          <img :src="movie.poster || '/default-poster.jpg'" :alt="movie.title" />
          <div class="movie-info">
            <h3>{{ movie.title }}</h3>
            <p>{{ movie.score ? movie.score + '分' : '暂无评分' }}</p>
          </div>
        </div>
      </div>
    </section>

    <section class="movie-section">
      <div class="section-header">
        <h2>即将上映</h2>
      </div>
      <div class="movie-grid">
        <div v-for="movie in comingMovies" :key="movie.id" class="movie-card" @click="$router.push(`/movies/${movie.id}`)">
          <img :src="movie.poster || '/default-poster.jpg'" :alt="movie.title" />
          <div class="movie-info">
            <h3>{{ movie.title }}</h3>
            <p>{{ movie.releaseDate }} 上映</p>
          </div>
        </div>
      </div>
    </section>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { getHotMovies, getComingMovies } from '../../api/movie'

const hotMovies = ref([])
const comingMovies = ref([])

onMounted(async () => {
  const hotRes = await getHotMovies({ page: 1, size: 8 })
  hotMovies.value = hotRes.data.records
  const comingRes = await getComingMovies({ page: 1, size: 8 })
  comingMovies.value = comingRes.data.records
})
</script>

<style scoped>
.home-page {
  max-width: 1200px;
  margin: 0 auto;
}

.banner {
  border-radius: 8px;
  overflow: hidden;
  margin-bottom: 30px;
}

.banner-item {
  height: 400px;
  position: relative;
  cursor: pointer;
}

.banner-item img {
  width: 100%;
  height: 100%;
  object-fit: cover;
}

.banner-overlay {
  position: absolute;
  bottom: 0;
  left: 0;
  right: 0;
  background: linear-gradient(transparent, rgba(0,0,0,0.8));
  padding: 40px 20px 20px;
  color: #fff;
}

.section-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 20px;
}

.movie-grid {
  display: grid;
  grid-template-columns: repeat(auto-fill, minmax(180px, 1fr));
  gap: 20px;
  margin-bottom: 40px;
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
  margin: 0;
}
</style>
