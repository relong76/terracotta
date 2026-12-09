import Swal from "sweetalert2";

/**
 * Asks the user to confirm a delete. Resolves to true only when they confirm.
 *
 * Pass a string for a plain question, or Swal options (e.g. html and didOpen for a
 * custom body), which are layered over the shared delete dialog settings.
 */
export const confirmDelete = async message => {
  const options = typeof message === "string" ? { text: message } : message;
  const result = await Swal.fire({
    icon: "question",
    showCancelButton: true,
    confirmButtonText: "Yes, delete it",
    cancelButtonText: "No, cancel",
    ...options
  });

  return Boolean(result?.isConfirmed);
};
