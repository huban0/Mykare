import React, { useEffect, useMemo, useState } from "react";
import { CalendarCheck, LogOut, RefreshCw, Stethoscope, XCircle } from "lucide-react";
import { createRoot } from "react-dom/client";
import { api } from "./api/client";
import "./styles.css";

const doctors = [
  { id: "doc-1", name: "Dr. Aisha Menon", specialty: "General Medicine" },
  { id: "doc-2", name: "Dr. Meera Nair", specialty: "Pediatrics" },
  { id: "doc-3", name: "Dr. Arjun Shah", specialty: "Cardiology" },
];

function App() {
  const [user, setUser] = useState(() => JSON.parse(localStorage.getItem("user") || "null"));
  const [mode, setMode] = useState("login");
  const [form, setForm] = useState({ name: "Demo Patient", email: "patient@example.com", password: "password123" });
  const [doctorId, setDoctorId] = useState("doc-1");
  const [slots, setSlots] = useState([]);
  const [appointments, setAppointments] = useState([]);
  const [busy, setBusy] = useState("");
  const [message, setMessage] = useState("");

  const selectedDoctor = useMemo(() => doctors.find((doctor) => doctor.id === doctorId), [doctorId]);

  useEffect(() => {
    if (!user) return;
    loadData();
    const timer = setInterval(loadAppointments, 3500);
    return () => clearInterval(timer);
  }, [user, doctorId]);

  async function submitAuth(event) {
    event.preventDefault();
    setBusy(mode === "login" ? "Signing in..." : "Creating account...");
    try {
      const response = mode === "login" ? await api.login(form) : await api.register(form);
      localStorage.setItem("token", response.token);
      localStorage.setItem("user", JSON.stringify(response));
      setUser(response);
      setMessage("Ready to manage appointments");
    } catch (error) {
      setMessage(error.message);
    } finally {
      setBusy("");
    }
  }

  async function loadData() {
    setBusy("Fetching available slots...");
    try {
      const [slotData, appointmentData] = await Promise.all([api.slots(doctorId), api.appointments()]);
      setSlots(slotData);
      setAppointments(appointmentData);
      setMessage("Slots and appointment history loaded");
    } catch (error) {
      setMessage(error.message);
    } finally {
      setBusy("");
    }
  }

  async function loadAppointments() {
    try {
      setAppointments(await api.appointments());
    } catch {
      localStorage.removeItem("token");
      localStorage.removeItem("user");
      setUser(null);
    }
  }

  async function book(slot) {
    setBusy("Booking appointment...");
    try {
      await api.book({ doctorId: slot.doctorId, doctorName: slot.doctorName, slotStart: slot.start });
      setMessage("Appointment booked successfully. Processing notification event...");
      await loadData();
    } catch (error) {
      setMessage(error.message);
    } finally {
      setBusy("");
    }
  }

  async function cancel(id) {
    setBusy("Cancelling appointment...");
    try {
      await api.cancel(id);
      setMessage("Appointment cancelled. Processing notification event...");
      await loadData();
    } catch (error) {
      setMessage(error.message);
    } finally {
      setBusy("");
    }
  }

  function logout() {
    localStorage.removeItem("token");
    localStorage.removeItem("user");
    setUser(null);
  }

  if (!user) {
    return (
      <main className="auth-page">
        <section className="auth-panel">
          <div className="brand-row">
            <Stethoscope size={30} />
            <div>
              <h1>MyKare Appointments</h1>
              <p>Healthcare booking workflow</p>
            </div>
          </div>
          <form onSubmit={submitAuth} className="auth-form">
            {mode === "register" && (
              <label>
                Name
                <input value={form.name} onChange={(event) => setForm({ ...form, name: event.target.value })} />
              </label>
            )}
            <label>
              Email
              <input type="email" value={form.email} onChange={(event) => setForm({ ...form, email: event.target.value })} />
            </label>
            <label>
              Password
              <input type="password" value={form.password} onChange={(event) => setForm({ ...form, password: event.target.value })} />
            </label>
            <button type="submit">{busy || (mode === "login" ? "Login" : "Register")}</button>
          </form>
          <button className="text-button" onClick={() => setMode(mode === "login" ? "register" : "login")}>
            {mode === "login" ? "Create a new account" : "Use existing account"}
          </button>
          {message && <p className="status-text">{message}</p>}
        </section>
      </main>
    );
  }

  return (
    <main className="app-shell">
      <header className="topbar">
        <div>
          <h1>Appointment Console</h1>
          <p>{user.name} · {user.email}</p>
        </div>
        <div className="topbar-actions">
          <button title="Refresh" onClick={loadData}><RefreshCw size={18} /></button>
          <button title="Logout" onClick={logout}><LogOut size={18} /></button>
        </div>
      </header>

      <section className="workflow-banner">
        <CalendarCheck size={20} />
        <span>{busy || message || "Select an available slot to start the workflow"}</span>
      </section>

      <section className="grid">
        <div className="panel">
          <div className="panel-header">
            <h2>Available Slots</h2>
            <select value={doctorId} onChange={(event) => setDoctorId(event.target.value)}>
              {doctors.map((doctor) => <option key={doctor.id} value={doctor.id}>{doctor.name}</option>)}
            </select>
          </div>
          <p className="muted">{selectedDoctor.specialty}</p>
          <div className="slot-list">
            {slots.map((slot) => (
              <button key={slot.start} className="slot-row" disabled={!slot.available || Boolean(busy)} onClick={() => book(slot)}>
                <span>{new Date(slot.start).toLocaleString()}</span>
                <strong>{slot.available ? "Book" : "Taken"}</strong>
              </button>
            ))}
          </div>
        </div>

        <div className="panel">
          <div className="panel-header">
            <h2>Appointment History</h2>
          </div>
          <div className="appointment-list">
            {appointments.length === 0 && <p className="muted">No appointments yet.</p>}
            {appointments.map((appointment) => (
              <article className="appointment-card" key={appointment.id}>
                <div className="appointment-main">
                  <div>
                    <h3>{appointment.doctorName}</h3>
                    <p>{new Date(appointment.slotStart).toLocaleString()}</p>
                  </div>
                  <span className={`badge ${appointment.status.toLowerCase().replaceAll("_", "-")}`}>{appointment.status.replaceAll("_", " ")}</span>
                </div>
                <ol className="history">
                  {appointment.history.map((item) => (
                    <li key={`${item.createdAt}-${item.message}`}>
                      <span>{item.message}</span>
                      <time>{new Date(item.createdAt).toLocaleTimeString()}</time>
                    </li>
                  ))}
                </ol>
                {appointment.status !== "CANCELLED" && (
                  <button className="cancel-button" onClick={() => cancel(appointment.id)} disabled={Boolean(busy)}>
                    <XCircle size={16} /> Cancel
                  </button>
                )}
              </article>
            ))}
          </div>
        </div>
      </section>
    </main>
  );
}

createRoot(document.getElementById("root")).render(<App />);
