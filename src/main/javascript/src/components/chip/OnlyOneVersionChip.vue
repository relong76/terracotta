<template>
  <v-chip
    color="lightgrey"
    variant="flat"
    density="compact"
    class="only-one-version-chip"
    label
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
