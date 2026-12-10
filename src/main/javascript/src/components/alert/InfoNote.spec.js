import { describe, expect, it } from "vitest";

import { mountComponent } from "@/test-utils/mount";
import InfoNote from "./InfoNote.vue";

describe("InfoNote", () => {
  it("renders its content in an outlined, rounded card", () => {
    const wrapper = mountComponent(InfoNote, {
      slots: { default: "<p><strong>Note:</strong> Something to know.</p>" }
    });
    const card = wrapper.findComponent({ name: "VCard" });

    expect(card.props("variant")).toBe("outlined");
    expect(card.classes()).toEqual(expect.arrayContaining(["info-note", "rounded-lg", "pa-5"]));
    expect(wrapper.find("p").text()).toBe("Note: Something to know.");
  });

  it("centers its content vertically", () => {
    const card = mountComponent(InfoNote).findComponent({ name: "VCard" });

    expect(card.classes()).toEqual(expect.arrayContaining(["d-flex", "flex-column", "justify-center"]));
  });

  it("passes its classes through to the card", () => {
    const card = mountComponent(InfoNote, { attrs: { class: "mt-6" } }).findComponent({ name: "VCard" });

    expect(card.classes()).toEqual(expect.arrayContaining(["info-note", "mt-6"]));
  });
});
