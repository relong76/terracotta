import { describe, expect, it } from "vitest";

import { mountComponent } from "@/test-utils/mount";
import DefaultPill from "./DefaultPill.vue";

describe("DefaultPill", () => {
  it("shows a check and Default in a primary pill", () => {
    const wrapper = mountComponent(DefaultPill);
    const chip = wrapper.findComponent({ name: "VChip" });

    expect(chip.props("color")).toBe("primary");
    expect(chip.props("label")).toBe(false);
    expect(wrapper.find(".mdi-check").exists()).toBe(true);
    expect(wrapper.find(".default-pill__label").text()).toBe("Default");
  });

  it("passes its classes through to the chip", () => {
    const wrapper = mountComponent(DefaultPill, { attrs: { class: "ml-3" } });

    expect(wrapper.findComponent({ name: "VChip" }).classes()).toEqual(
      expect.arrayContaining(["default-pill", "ml-3"])
    );
  });
});
