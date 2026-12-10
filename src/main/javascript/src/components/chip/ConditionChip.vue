<template>
  <v-chip
    :color="chipColor"
    variant="flat"
    density="compact"
    class="condition-chip"
    label
  >{{ name }}</v-chip>
</template>

<script setup>
import { computed } from "vue";
import { condition as conditionModule } from "@/store/condition.module";

defineOptions({
  name: "ConditionChip"
});

const props = defineProps({
  name: {
    type: String,
    default: ""
  },
  // leave unset to use the condition's color from the condition store. Components
  // that are handed their colors as props pass them through here instead.
  color: {
    type: String,
    default: undefined
  }
});

const chipColor = computed(() =>
  props.color !== undefined
    ? props.color
    : conditionModule().conditionColorMapping?.[props.name]
);
</script>
