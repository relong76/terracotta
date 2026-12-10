import { describe, expect, it } from "vitest";

import { mountComponent } from "@/test-utils/mount";
import OnlyOneVersionChip from "./OnlyOneVersionChip.vue";

describe("OnlyOneVersionChip", () => {
  it("shows Only One Version as a grey, tonal, compact pill", () => {
    const chip = mountComponent(OnlyOneVersionChip).findComponent({ name: "VChip" });

    expect(chip.text()).toBe("Only One Version");
    // a hex value: Vuetify doesn't understand CSS color names like "lightgrey" and
    // falls back to its dark surface color
    expect(chip.props("color")).toBe("#616161");
    expect(chip.props("variant")).toBe("tonal");
    expect(chip.props("density")).toBe("compact");
    expect(chip.props("label")).toBe(false);
    expect(chip.classes()).toContain("only-one-version-chip");
  });
});
