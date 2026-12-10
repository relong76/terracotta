<template>
  <v-chip
    color="primary"
    variant="flat"
    density="compact"
    class="default-pill"
  >
    <v-icon>mdi-check</v-icon>
    <span class="default-pill__label">Default</span>
  </v-chip>
</template>

<script setup>
defineOptions({
  name: "DefaultPill"
});
</script>

<style scoped>
.default-pill,
.default-pill .v-icon {
  color: white;
}

.default-pill .v-icon {
  margin-right: 5px;
  font-size: 18px;
  vertical-align: text-bottom;
}
</style>
