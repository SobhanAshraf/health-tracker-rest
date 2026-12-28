<template id="activities-page">
  <app-layout>
    <h4>Log an activity</h4>
    <div class="alert alert-danger" v-if="error">{{ error }}</div>
    <form class="row g-2 mb-3" @submit.prevent="add">
      <div class="col-md-3"><input class="form-control" v-model="form.description" placeholder="Description" required></div>
      <div class="col-md-2"><input class="form-control" type="number" min="1" v-model.number="form.duration" placeholder="Minutes" required></div>
      <div class="col-md-2"><input class="form-control" type="number" min="0" v-model.number="form.calories" placeholder="Calories" required></div>
      <div class="col-md-3"><input class="form-control" type="datetime-local" v-model="form.started" required></div>
      <div class="col-md-2"><button class="btn btn-primary">Add</button></div>
    </form>
    <p v-if="activities.length === 0">No activities yet.</p>
    <ul class="list-group">
      <li class="list-group-item d-flex justify-content-between" v-for="activity in activities" :key="activity.id">
        <span>{{ new Date(activity.started).toLocaleString() }}: {{ activity.description }}, {{ activity.duration }} min, {{ activity.calories }} kcal</span>
        <button class="btn btn-sm btn-outline-danger" @click="remove(activity)">Delete</button>
      </li>
    </ul>
  </app-layout>
</template>

<script>
app.component("activities-page", {
  template: "#activities-page",
  data: () => ({userId: null, activities: [], error: "", form: {}}),
  created() {
    axios.get("/api/auth/me").then(res => {
      this.userId = res.data.id;
      this.load();
    });
  },
  methods: {
    load() {
      axios.get(`/api/users/${this.userId}/activities`)
          .then(res => this.activities = res.data)
          .catch(() => this.activities = []);
    },
    add() {
      const activity = {...this.form, started: new Date(this.form.started).toISOString(), userId: this.userId};
      axios.post("/api/activities", activity)
          .then(() => {
            this.form = {};
            this.error = "";
            this.load();
          })
          .catch(() => this.error = "Could not add the activity");
    },
    remove(activity) {
      axios.delete(`/api/activities/${activity.id}`).then(this.load);
    }
  }
});
</script>
