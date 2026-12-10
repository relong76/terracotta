<template>
  <v-card
    class="info-note d-flex flex-column justify-center pa-5 mx-auto rounded-lg"
    variant="outlined"
  >
    <slot />
  </v-card>
</template>

<script setup>
defineOptions({
  name: "InfoNote"
});
</script>

<style lang="scss" scoped>
// the background is set here because bg-blue-lighten-5 (a Vuetify color utility
// class) never generates any CSS in this project's build
.info-note {
  background-color: map.get($blue, "lighten-5") !important;
  border-color: rgba(29, 157, 255, 0.6) !important;

  // the global styles give every paragraph a top margin and bottom padding, which
  // would pull the text off center
  :slotted(p) {
    margin-top: 0 !important;
    margin-bottom: 0 !important;
    padding-bottom: 0 !important;
  }
}
</style>
