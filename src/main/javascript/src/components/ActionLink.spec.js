import { describe, expect, it, vi } from "vitest";

import { mountComponent } from "@/test-utils/mount";
import ActionLink from "./ActionLink.vue";

const mountLink = onClick => mountComponent(ActionLink, {
  attrs: { onClick, class: "my-link" },
  slots: { default: "edit" }
});

describe("ActionLink", () => {
  it("renders a focusable button-role anchor with its content and classes", () => {
    const link = mountLink(vi.fn()).find("a");

    expect(link.text()).toBe("edit");
    expect(link.attributes("role")).toBe("button");
    expect(link.attributes("tabindex")).toBe("0");
    expect(link.attributes("href")).toBeUndefined();
    expect(link.classes()).toContain("my-link");
  });

  it("runs its click handler when clicked", async () => {
    const onClick = vi.fn();
    await mountLink(onClick).find("a").trigger("click");

    expect(onClick).toHaveBeenCalledTimes(1);
  });

  it.each(["Enter", "Space"])("runs its click handler on %s", async key => {
    const onClick = vi.fn();
    const link = mountLink(onClick).find("a");

    await link.trigger("keydown", { key: key === "Space" ? " " : key, code: key });

    expect(onClick).toHaveBeenCalledTimes(1);
  });

  it("ignores other keys", async () => {
    const onClick = vi.fn();
    await mountLink(onClick).find("a").trigger("keydown", { key: "a" });

    expect(onClick).not.toHaveBeenCalled();
  });
});
