<template id="profile-page">
  <app-layout>
    <h4>My profile</h4>
    <p v-if="user">Name: {{ user.name }}<br>Email: {{ user.email }}</p>
  </app-layout>
</template>

<script>
app.component("profile-page", {
  template: "#profile-page",
  data: () => ({user: null}),
  created() {
    axios.get("/api/auth/me").then(res => this.user = res.data);
  }
});
</script>
