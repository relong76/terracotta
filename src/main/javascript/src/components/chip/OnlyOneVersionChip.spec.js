import { describe, expect, it } from "vitest";

import { mountComponent } from "@/test-utils/mount";
import OnlyOneVersionChip from "./OnlyOneVersionChip.vue";

describe("OnlyOneVersionChip", () => {
  it("shows Only One Version as a grey, flat, compact label chip", () => {
    const chip = mountComponent(OnlyOneVersionChip).findComponent({ name: "VChip" });

    expect(chip.text()).toBe("Only One Version");
    expect(chip.props("color")).toBe("lightgrey");
    expect(chip.props("variant")).toBe("flat");
    expect(chip.props("density")).toBe("compact");
    expect(chip.props("label")).toBe(true);
    expect(chip.classes()).toContain("only-one-version-chip");
  });
});
