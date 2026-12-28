<template id="app-layout">
  <div class="container">
    <nav class="navbar navbar-light bg-light mb-3 px-3">
      <div class="d-flex gap-3">
        <a href="/">Dashboard</a>
        <a href="/goals">Goals</a>
        <a href="/activities">Activities</a>
        <a href="/profile">My profile</a>
      </div>
      <button class="btn btn-sm btn-outline-secondary" @click="logout">Log out</button>
    </nav>
    <slot></slot>
  </div>
</template>

<script>
app.component("app-layout", {
  template: "#app-layout",
  created() {
    axios.get("/api/auth/me").catch(() => window.location.href = "/login");
  },
  methods: {
    logout() {
      axios.post("/api/auth/logout").then(() => window.location.href = "/login");
    }
  }
});
</script>
