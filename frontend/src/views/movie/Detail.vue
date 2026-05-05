<template>
  <div class="movie-detail-page" v-if="movie">
    <div class="movie-header">
      <img :src="movie.poster || '/default-poster.jpg'" :alt="movie.title" class="poster" />
      <div class="movie-info">
        <h1>{{ movie.title }}</h1>
        <div class="meta">
          <span>{{ movie.type }}</span>
          <span>{{ movie.duration }}分钟</span>
          <span>{{ movie.language }}</span>
          <span>{{ movie.director }}</span>
        </div>
        <div class="actors">
          <strong>主演：</strong>{{ movie.actors }}
        </div>
        <div class="score">
          <strong>评分：</strong>
          <span class="score-value">{{ movie.score || '暂无' }}</span>
          <span>({{ movie.scoreCount || 0 }}人评分)</span>
        </div>
        <el-button type="primary" size="large" @click="goToSchedule">购票</el-button>
      </div>
    </div>
    <div class="movie-description">
      <h2>剧情简介</h2>
      <p>{{ movie.description }}</p>
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { getMovieDetail } from '../../api/movie'

const route = useRoute()
const router = useRouter()
const movie = ref(null)

onMounted(async () => {
  const res = await getMovieDetail(route.params.id)
  movie.value = res.data
})

const goToSchedule = () => {
  router.push(`/schedule/${route.params.id}`)
}
</script>

<style scoped>
.movie-detail-page {
  max-width: 1000px;
  margin: 0 auto;
}

.movie-header {
  display: flex;
  gap: 30px;
  margin-bottom: 30px;
}

.poster {
  width: 300px;
  border-radius: 8px;
}

.movie-info h1 {
  font-size: 28px;
  margin: 0 0 15px;
}

.meta {
  display: flex;
  gap: 15px;
  color: #909399;
  margin-bottom: 15px;
}

.actors {
  margin-bottom: 15px;
}

.score {
  margin-bottom: 20px;
}

.score-value {
  font-size: 24px;
  color: #ff6600;
  font-weight: bold;
}

.movie-description h2 {
  border-left: 3px solid #e50914;
  padding-left: 10px;
  margin-bottom: 15px;
}
</style>
