<template id="goals-page">
  <app-layout>
    <h4>{{ editingId ? "Edit goal" : "New goal" }}</h4>
    <div class="alert alert-danger" v-if="error">{{ error }}</div>
    <form class="row g-2 mb-3" @submit.prevent="save">
      <div class="col-md-3"><input class="form-control" v-model="form.title" placeholder="Title" required></div>
      <div class="col-md-2">
        <select class="form-select" v-model="form.metric">
          <option value="DURATION">Minutes</option>
          <option value="CALORIES">Calories</option>
          <option value="SESSIONS">Sessions</option>
        </select>
      </div>
      <div class="col-md-2"><input class="form-control" type="number" min="1" v-model.number="form.target" placeholder="Target" required></div>
      <div class="col-md-2"><input class="form-control" type="date" v-model="form.startDate" required></div>
      <div class="col-md-2"><input class="form-control" type="date" v-model="form.endDate" required></div>
      <div class="col-md-1"><button class="btn btn-primary">Save</button></div>
    </form>

    <div v-for="section in sections" :key="section.title">
      <h5>{{ section.title }}</h5>
      <p v-if="section.goals.length === 0">None.</p>
      <ul class="list-group mb-3">
        <li class="list-group-item d-flex justify-content-between" v-for="goal in section.goals" :key="goal.id">
          <span>{{ goal.title }}: {{ goal.target }} {{ goal.metric.toLowerCase() }}, {{ goal.startDate }} to {{ goal.endDate }}</span>
          <span>
            <button class="btn btn-sm btn-outline-primary me-2" @click="edit(goal)">Edit</button>
            <button class="btn btn-sm btn-outline-danger" @click="remove(goal)">Delete</button>
          </span>
        </li>
      </ul>
    </div>
  </app-layout>
</template>

<script>
app.component("goals-page", {
  template: "#goals-page",
  data: () => ({goals: [], editingId: null, error: "", form: {metric: "DURATION"}}),
  computed: {
    sections() {
      const today = new Date().toLocaleDateString("en-CA");
      return [
        {title: "Current and upcoming", goals: this.goals.filter(g => g.endDate >= today)},
        {title: "Previous", goals: this.goals.filter(g => g.endDate < today)}
      ];
    }
  },
  created() {
    this.load();
  },
  methods: {
    load() {
      axios.get("/api/goals").then(res => this.goals = res.data);
    },
    save() {
      const request = this.editingId
          ? axios.patch(`/api/goals/${this.editingId}`, this.form)
          : axios.post("/api/goals", this.form);
      request.then(() => {
        this.form = {metric: "DURATION"};
        this.editingId = null;
        this.error = "";
        this.load();
      }).catch(e => this.error = e.response?.data?.error ?? "Could not save the goal");
    },
    edit(goal) {
      this.editingId = goal.id;
      this.form = {...goal};
    },
    remove(goal) {
      if (confirm("Delete this goal?")) axios.delete(`/api/goals/${goal.id}`).then(this.load);
    }
  }
});
</script>
