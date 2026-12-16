<template>
  <div>
    <h2>Submission Details</h2>
    <v-divider />
    <v-list density="compact">
      <v-list-item>
        <template #prepend><strong>Time</strong></template>
        <template #append><span>{{ timeBeforeSubmission }}</span></template>
      </v-list-item>
      <v-list-item>
        <template #prepend><strong>Allowed Attempts</strong></template>
        <template #append><span>{{ allowedAttempts }}</span></template>
      </v-list-item>
      <v-list-item>
        <template #prepend><strong>Submitted</strong></template>
        <template #append><span>{{ dateSubmitted }}</span></template>
      </v-list-item>
      <v-list-item>
        <template #prepend>
          <strong>Current Score</strong>
          <!-- styled like the Only One Version chip -->
          <v-chip
            v-if="scoreStatus"
            color="#616161"
            variant="tonal"
            density="compact"
            class="score-status ml-3"
          >{{ scoreStatus }}</v-chip>
        </template>
        <template #append><span>{{ currentScore }}</span></template>
      </v-list-item>
      <v-list-item>
        <template #prepend><strong>Kept Score</strong></template>
        <template #append><span>{{ keptScore }}</span></template>
      </v-list-item>
    </v-list>
    <v-divider />
  </div>
</template>

<script setup>
defineProps({
  timeBeforeSubmission: { type: String, default: "" },
  allowedAttempts: { type: [String, Number], default: " - " },
  dateSubmitted: { type: String, default: "" },
  currentScore: { type: String, default: "" },
  keptScore: { type: String, default: "" },
  // a tag next to Current Score, e.g. "Not yet graded" or "Grade not posted yet"
  scoreStatus: { type: String, default: "" }
});
</script>

<style scoped>
.score-status {
  text-transform: none;
}
</style>
