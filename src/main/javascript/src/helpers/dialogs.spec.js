import { beforeEach, describe, expect, it, vi } from "vitest";

const swalFire = vi.fn();

vi.mock("sweetalert2", () => ({
  default: {
    fire: (...args) => swalFire(...args)
  }
}));

import { confirmDelete } from "./dialogs.js";

describe("confirmDelete", () => {
  beforeEach(() => {
    swalFire.mockReset();
  });

  it("asks the question with the shared delete buttons", async () => {
    swalFire.mockResolvedValue({ isConfirmed: true });

    await confirmDelete("Delete it?");

    expect(swalFire).toHaveBeenCalledWith({
      icon: "question",
      text: "Delete it?",
      showCancelButton: true,
      confirmButtonText: "Yes, delete it",
      cancelButtonText: "No, cancel"
    });
  });

  it("resolves to whether the user confirmed", async () => {
    swalFire.mockResolvedValueOnce({ isConfirmed: true });
    swalFire.mockResolvedValueOnce({ isConfirmed: false });
    swalFire.mockResolvedValueOnce(undefined);

    expect(await confirmDelete("a")).toBe(true);
    expect(await confirmDelete("b")).toBe(false);
    expect(await confirmDelete("c")).toBe(false);
  });

  it("layers custom options over the delete settings", async () => {
    swalFire.mockResolvedValue({ isConfirmed: false });
    const didOpen = vi.fn();

    await confirmDelete({ html: "<div id='x'></div>", didOpen });

    expect(swalFire).toHaveBeenCalledWith(expect.objectContaining({
      icon: "question",
      html: "<div id='x'></div>",
      didOpen,
      confirmButtonText: "Yes, delete it"
    }));
    expect(swalFire.mock.calls[0][0]).not.toHaveProperty("text");
  });
});
