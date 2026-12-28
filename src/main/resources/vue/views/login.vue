<template id="login-page">
  <div class="container mt-5" style="max-width: 400px">
    <h3>{{ registering ? "Create account" : "Log in" }}</h3>
    <div class="alert alert-danger" v-if="error">{{ error }}</div>
    <form @submit.prevent="submit">
      <input class="form-control mb-2" v-if="registering" v-model="form.name" placeholder="Name" required>
      <input class="form-control mb-2" type="email" v-model="form.email" placeholder="Email" required>
      <input class="form-control mb-2" type="password" v-model="form.password" placeholder="Password (8+ characters)" required>
      <button class="btn btn-primary w-100">{{ registering ? "Register" : "Log in" }}</button>
    </form>
    <button class="btn btn-link px-0" @click="registering = !registering">
      {{ registering ? "I already have an account" : "Create an account" }}
    </button>
  </div>
</template>

<script>
app.component("login-page", {
  template: "#login-page",
  data: () => ({registering: false, error: "", form: {name: "", email: "", password: ""}}),
  methods: {
    submit() {
      const url = this.registering ? "/api/auth/register" : "/api/auth/login";
      const {email, password} = this.form;
      axios.post(url, this.registering ? this.form : {email, password})
          .then(() => window.location.href = "/")
          .catch(e => this.error = e.response?.data?.error ?? "Something went wrong");
    }
  }
});
</script>
