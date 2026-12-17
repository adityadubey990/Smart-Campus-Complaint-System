import { useCallback, useEffect, useState } from 'react';
import { api } from '../api/client.js';
import StatusBadge, { fmt } from '../components/StatusBadge.jsx';
import ComplaintDetails from '../components/ComplaintDetails.jsx';

export default function StudentHome({ user }) {
  const [view, setView] = useState('mine');
  const [complaints, setComplaints] = useState([]);
  const [categories, setCategories] = useState([]);
  const [selected, setSelected] = useState(null);
  const [form, setForm] = useState({ title: '', categoryId: '', location: '', description: '' });
  const [msg, setMsg] = useState(null);
  const [trackId, setTrackId] = useState('');
  const [tracked, setTracked] = useState(null);

  const load = useCallback(async () => {
    try {
      setComplaints(await api.complaints());
    } catch (e) {
      setMsg({ type: 'error', text: e.message });
    }
  }, []);

  useEffect(() => {
    load();
    api.categories().then(setCategories).catch(() => {});
  }, [load]);

  const set = (k) => (e) => setForm({ ...form, [k]: e.target.value });

  async function submit(e) {
    e.preventDefault();
    setMsg(null);
    try {
      const c = await api.submitComplaint({ ...form, categoryId: Number(form.categoryId) });
      setMsg({ type: 'success', text: `Complaint submitted! Your complaint ID is ${c.complaintId}` });
      setForm({ title: '', categoryId: '', location: '', description: '' });
      load();
      setView('mine');
    } catch (err) {
      setMsg({ type: 'error', text: err.message });
    }
  }

  async function track(e) {
    e.preventDefault();
    setMsg(null);
    setTracked(null);
    try {
      setTracked(await api.complaint(trackId.trim()));
    } catch (err) {
      setMsg({ type: 'error', text: err.message });
    }
  }

  const count = (s) => complaints.filter((c) => c.status === s).length;

  return (
    <>
      <h2>Welcome, {user.name.split(' ')[0]} 👋</h2>
      <div className="stat-row">
        <div className="stat"><b>{complaints.length}</b><span>My complaints</span></div>
        <div className="stat warn"><b>{count('PENDING')}</b><span>Pending</span></div>
        <div className="stat info"><b>{count('IN_PROGRESS')}</b><span>In progress</span></div>
        <div className="stat ok"><b>{count('RESOLVED')}</b><span>Resolved</span></div>
      </div>

      <div className="tabs wide">
        <button className={view === 'mine' ? 'active' : ''} onClick={() => setView('mine')}>My Complaints</button>
        <button className={view === 'new' ? 'active' : ''} onClick={() => setView('new')}>+ New Complaint</button>
        <button className={view === 'track' ? 'active' : ''} onClick={() => setView('track')}>Track by ID</button>
      </div>

      {msg && <div className={`alert ${msg.type}`}>{msg.text}</div>}

      {view === 'new' && (
        <form className="card" onSubmit={submit}>
          <h3>Register a complaint</h3>
          <label>Title<input required maxLength={150} value={form.title} onChange={set('title')} placeholder="e.g. Projector not working" /></label>
          <div className="row">
            <label>Category
              <select required value={form.categoryId} onChange={set('categoryId')}>
                <option value="">Select category…</option>
                {categories.map((c) => <option key={c.id} value={c.id}>{c.name}</option>)}
              </select>
            </label>
            <label>Location<input required maxLength={150} value={form.location} onChange={set('location')} placeholder="e.g. Block A, Room 204" /></label>
          </div>
          <label>Description<textarea required rows={4} maxLength={2000} value={form.description} onChange={set('description')} /></label>
          <button className="btn primary">Submit complaint</button>
        </form>
      )}

      {view === 'mine' && (
        <div className="card">
          <h3>My complaints</h3>
          <ComplaintTable rows={complaints} onOpen={setSelected} />
        </div>
      )}

      {view === 'track' && (
        <div className="card">
          <h3>Track a complaint</h3>
          <form className="inline" onSubmit={track}>
            <input required value={trackId} onChange={(e) => setTrackId(e.target.value)} placeholder="Enter complaint ID, e.g. CMP-2026-00001" />
            <button className="btn primary">Track</button>
          </form>
          {tracked && <ComplaintTable rows={[tracked]} onOpen={setSelected} />}
        </div>
      )}

      {selected && <ComplaintDetails complaint={selected} onClose={() => setSelected(null)} />}
    </>
  );
}

function ComplaintTable({ rows, onOpen }) {
  if (!rows.length) return <p className="muted">No complaints to show.</p>;
  return (
    <div className="table-wrap">
      <table>
        <thead>
          <tr><th>ID</th><th>Title</th><th>Category</th><th>Location</th><th>Status</th><th>Assigned to</th><th>Submitted</th><th /></tr>
        </thead>
        <tbody>
          {rows.map((c) => (
            <tr key={c.id}>
              <td><b>{c.complaintId}</b></td>
              <td>{c.title}</td>
              <td>{c.category}</td>
              <td>{c.location}</td>
              <td><StatusBadge status={c.status} /></td>
              <td>{c.staffName || '—'}</td>
              <td>{fmt(c.createdAt)}</td>
              <td><button className="btn small" onClick={() => onOpen(c)}>Track</button></td>
            </tr>
          ))}
        </tbody>
      </table>
    </div>
  );
}
