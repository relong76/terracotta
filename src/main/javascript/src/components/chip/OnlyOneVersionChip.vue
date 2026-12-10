<template>
  <v-chip
    color="#616161"
    variant="tonal"
    density="compact"
    class="only-one-version-chip"
  >Only One Version</v-chip>
</template>

<script setup>
defineOptions({
  name: "OnlyOneVersionChip"
});
</script>

<style scoped>
.only-one-version-chip {
  text-transform: none;
}
</style>
