import { beforeEach, describe, expect, it } from "vitest";
import { createPinia, setActivePinia } from "pinia";

import { mountComponent } from "@/test-utils/mount";
import { exposures as exposuresModule } from "@/store/exposures.module";
import ConditionChip from "./ConditionChip.vue";

describe("ConditionChip", () => {
  let pinia;

  beforeEach(() => {
    pinia = createPinia();
    setActivePinia(pinia);
  });

  const mount = props => mountComponent(ConditionChip, {
    props,
    global: { plugins: [pinia] }
  });

  it("shows the condition name as a flat, compact label chip", () => {
    const chip = mount({ name: "Condition A", color: "#FFCCBC" }).findComponent({ name: "VChip" });

    expect(chip.text()).toBe("Condition A");
    expect(chip.props("variant")).toBe("flat");
    expect(chip.props("density")).toBe("compact");
    expect(chip.props("label")).toBe(true);
  });

  it("uses the color it is given", () => {
    const chip = mount({ name: "Condition A", color: "#FFCCBC" }).findComponent({ name: "VChip" });

    expect(chip.props("color")).toBe("#FFCCBC");
  });

  it("looks up the condition's color in the store when no color is given", () => {
    exposuresModule().exposures = [
      {
        groupConditionList: [
          { conditionName: "Condition A" },
          { conditionName: "Condition B" }
        ]
      }
    ];

    const chips = ["Condition A", "Condition B"].map(name =>
      mount({ name }).findComponent({ name: "VChip" }).props("color")
    );

    expect(chips[0]).toBeTruthy();
    expect(chips[1]).toBeTruthy();
    expect(chips[0]).not.toBe(chips[1]);
  });

  it("keeps an explicit null color rather than falling back to the store", () => {
    const chip = mount({ name: "Condition A", color: null }).findComponent({ name: "VChip" });

    expect(chip.props("color")).toBe(null);
  });
});
