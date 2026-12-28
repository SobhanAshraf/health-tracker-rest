<template id="dashboard-page">
  <app-layout>
    <h4>Goal progress</h4>
    <p v-if="goals.length === 0">No goals yet. <a href="/goals">Create one</a>.</p>
    <div v-else>
      <select class="form-select mb-2" v-model="selectedId" @change="loadProgress">
        <option v-for="goal in goals" :key="goal.id" :value="goal.id">{{ goal.title }}</option>
      </select>
      <div v-if="progress">
        <div class="progress mb-2">
          <div class="progress-bar" :style="{width: Math.min(progress.percentage, 100) + '%'}">
            {{ progress.percentage.toFixed(0) }}%
          </div>
        </div>
        <p>
          <strong>{{ progress.status }}</strong> |
          Done {{ progress.current.toFixed(0) }} |
          Remaining {{ progress.remaining.toFixed(0) }} |
          Needed per day {{ progress.requiredPerDay.toFixed(1) }} |
          Recent per day {{ progress.recentPerDay.toFixed(1) }} |
          Predicted finish {{ progress.predictedDate ?? "unknown" }}
        </p>
      </div>
      <canvas ref="goalChart" height="100"></canvas>
    </div>

    <h4 class="mt-4">Training load guard</h4>
    <div v-if="load">
      <p>
        <strong>{{ load.status }}</strong>: {{ load.advice }}<br>
        Safe minutes left in this 7 day window: {{ load.safeMinutesLeft.toFixed(0) }}
      </p>
      <label>Soreness today (1 fresh, 5 very sore)</label>
      <div class="btn-group ms-2">
        <button class="btn btn-outline-primary" v-for="n in 5" :key="n" @click="checkIn(n)">{{ n }}</button>
      </div>
      <p class="text-muted small">A rough guide, not medical advice.</p>
    </div>
    <canvas ref="loadChart" height="80"></canvas>
  </app-layout>
</template>

<script>
app.component("dashboard-page", {
  template: "#dashboard-page",
  data: () => ({goals: [], selectedId: null, progress: null, load: null}),
  mounted() {
    axios.get("/api/goals").then(res => {
      this.goals = res.data;
      if (this.goals.length > 0) {
        this.selectedId = this.goals[0].id;
        this.loadProgress();
      }
    });
    this.loadTraining();
  },
  methods: {
    loadProgress() {
      axios.get(`/api/goals/${this.selectedId}/progress`).then(res => {
        this.progress = res.data;
        this.$nextTick(this.drawGoalChart);
      });
    },
    drawGoalChart() {
      const points = this.progress.points;
      const line = (label, key) => ({label, data: points.map(p => p[key]), pointRadius: 2});
      this.goalChart?.destroy();
      this.goalChart = new Chart(this.$refs.goalChart, {
        type: "line",
        data: {
          labels: points.map(p => p.date),
          datasets: [line("Actual", "actual"), line("Required", "ideal"), line("Predicted", "predicted")]
        }
      });
    },
    loadTraining() {
      axios.get("/api/training-load").then(res => {
        this.load = res.data;
        this.$nextTick(this.drawLoadChart);
      });
    },
    drawLoadChart() {
      this.loadChart?.destroy();
      this.loadChart = new Chart(this.$refs.loadChart, {
        type: "bar",
        data: {
          labels: ["4 weeks ago", "3 weeks ago", "2 weeks ago", "Last week", "This week"],
          datasets: [{label: "Activity minutes", data: this.load.weeklyMinutes}]
        }
      });
    },
    checkIn(soreness) {
      axios.post("/api/check-ins", {soreness}).then(this.loadTraining);
    }
  }
});
</script>
