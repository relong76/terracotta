<template>
  <a
    role="button"
    tabindex="0"
    @keydown.enter.prevent="$event.currentTarget.click()"
    @keydown.space.prevent="$event.currentTarget.click()"
  ><slot /></a>
</template>

<script setup>
// a link-styled control that runs a click handler instead of navigating. A plain <a>
// without an href can't be focused or activated from the keyboard, so this one is
// focusable, announced as a button, and runs its click on Enter or Space
defineOptions({
  name: "ActionLink"
});
</script>
