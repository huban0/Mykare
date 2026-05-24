const API_URL = import.meta.env.VITE_API_URL || "http://localhost:8080";

export async function request(path, options = {}) {
  const token = localStorage.getItem("token");
  const response = await fetch(`${API_URL}${path}`, {
    ...options,
    headers: {
      "Content-Type": "application/json",
      ...(token ? { Authorization: `Bearer ${token}` } : {}),
      ...(options.headers || {}),
    },
  });
  const body = response.status === 204 ? null : await response.json();
  if (!response.ok) {
    throw new Error(body?.message || "Request failed");
  }
  return body;
}

export const api = {
  register: (payload) => request("/api/auth/register", { method: "POST", body: JSON.stringify(payload) }),
  login: (payload) => request("/api/auth/login", { method: "POST", body: JSON.stringify(payload) }),
  slots: (doctorId) => request(`/api/slots?doctorId=${encodeURIComponent(doctorId)}`),
  appointments: () => request("/api/appointments"),
  book: (payload) => request("/api/appointments", { method: "POST", body: JSON.stringify(payload) }),
  cancel: (id) => request(`/api/appointments/${id}/cancel`, { method: "POST" }),
};
