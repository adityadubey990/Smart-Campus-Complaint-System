import { useState } from 'react';
import { api, setCredentials, clearCredentials } from '../api/client.js';

const empty = { name: '', email: '', rollNumber: '', phone: '', department: '', password: '' };

export default function AuthPage({ onLogin }) {
  const [mode, setMode] = useState('login');
  const [form, setForm] = useState(empty);
  const [error, setError] = useState('');
  const [info, setInfo] = useState('');
  const [busy, setBusy] = useState(false);

  const set = (k) => (e) => setForm({ ...form, [k]: e.target.value });

  async function submit(e) {
    e.preventDefault();
    setError('');
    setInfo('');
    setBusy(true);
    try {
      if (mode === 'register') {
        await api.register(form);
        setInfo('Registration successful! Please log in.');
        setForm({ ...empty, email: form.email });
        setMode('login');
      } else {
        const user = await api.login({ email: form.email, password: form.password });
        setCredentials(form.email, form.password);
        onLogin(user);
      }
    } catch (err) {
      clearCredentials();
      setError(err.message);
    } finally {
      setBusy(false);
    }
  }

  return (
    <div className="auth-wrap">
      <form className="card auth-card" onSubmit={submit}>
        <div className="auth-title">
          <span className="logo big">🏫</span>
          <h2>Smart Campus Complaint System</h2>
          <p className="muted">Report campus issues and track them until they are resolved.</p>
        </div>

        <div className="tabs">
          <button type="button" className={mode === 'login' ? 'active' : ''} onClick={() => setMode('login')}>Login</button>
          <button type="button" className={mode === 'register' ? 'active' : ''} onClick={() => setMode('register')}>Student Registration</button>
        </div>

        {error && <div className="alert error">{error}</div>}
        {info && <div className="alert success">{info}</div>}

        {mode === 'register' && (
          <>
            <label>Full name<input required value={form.name} onChange={set('name')} /></label>
            <div className="row">
              <label>Roll number<input required value={form.rollNumber} onChange={set('rollNumber')} /></label>
              <label>Phone<input value={form.phone} onChange={set('phone')} maxLength={10} placeholder="10 digits" /></label>
            </div>
            <label>Department<input value={form.department} onChange={set('department')} placeholder="e.g. CSE" /></label>
          </>
        )}
        <label>Email<input type="email" required value={form.email} onChange={set('email')} /></label>
        <label>Password<input type="password" required minLength={mode === 'register' ? 6 : 1} value={form.password} onChange={set('password')} /></label>

        <button className="btn primary block" disabled={busy}>
          {busy ? 'Please wait…' : mode === 'login' ? 'Login' : 'Create account'}
        </button>
        {mode === 'login' && <p className="hint">Admin demo login: admin@lnct.ac.in / Admin@123</p>}
      </form>
    </div>
  );
}
