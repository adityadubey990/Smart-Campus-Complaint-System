import { useCallback, useEffect, useState } from 'react';
import { api } from '../api/client.js';
import StatusBadge, { fmt } from '../components/StatusBadge.jsx';
import ComplaintDetails from '../components/ComplaintDetails.jsx';

const FILTERS = [
  ['', 'All'],
  ['PENDING', 'Pending'],
  ['IN_PROGRESS', 'In Progress'],
  ['RESOLVED', 'Resolved'],
];

export default function AdminHome() {
  const [stats, setStats] = useState(null);
  const [rows, setRows] = useState([]);
  const [staff, setStaff] = useState([]);
  const [filter, setFilter] = useState('');
  const [selected, setSelected] = useState(null);
  const [msg, setMsg] = useState(null);
  const [newStaff, setNewStaff] = useState({ name: '', phone: '', specialization: '' });
  const [showStaff, setShowStaff] = useState(false);

  const load = useCallback(async () => {
    try {
      const [s, r, st] = await Promise.all([api.dashboard(), api.complaints(filter), api.staff()]);
      setStats(s);
      setRows(r);
      setStaff(st);
    } catch (e) {
      setMsg({ type: 'error', text: e.message });
    }
  }, [filter]);

  useEffect(() => { load(); }, [load]);

  async function act(fn, okText) {
    setMsg(null);
    try {
      await fn();
      setMsg({ type: 'success', text: okText });
      load();
    } catch (e) {
      setMsg({ type: 'error', text: e.message });
    }
  }

  const assign = (c, staffId) => staffId && act(() => api.assign(c.id, Number(staffId)), `${c.complaintId} assigned`);

  function changeStatus(c, status) {
    const remarks = status === 'RESOLVED' ? window.prompt('Resolution remarks (optional):', c.remarks || '') : null;
    if (status === 'RESOLVED' && remarks === null) return;
    act(() => api.updateStatus(c.id, status, remarks), `${c.complaintId} marked ${status}`);
  }

  async function addStaff(e) {
    e.preventDefault();
    await act(async () => {
      await api.addStaff(newStaff);
      setNewStaff({ name: '', phone: '', specialization: '' });
    }, 'Staff member added');
  }

  return (
    <>
      <h2>Admin Dashboard</h2>
      {stats && (
        <>
          <div className="stat-row">
            <div className="stat"><b>{stats.totalComplaints}</b><span>Total complaints</span></div>
            <div className="stat warn"><b>{stats.pending}</b><span>Pending</span></div>
            <div className="stat info"><b>{stats.inProgress}</b><span>In progress</span></div>
            <div className="stat ok"><b>{stats.resolved}</b><span>Resolved</span></div>
            <div className="stat"><b>{stats.resolutionRatePercent}%</b><span>Resolution rate</span></div>
            <div className="stat"><b>{stats.averageResolutionHours}h</b><span>Avg. resolution time</span></div>
          </div>

          <div className="grid2">
            <div className="card">
              <h3>Complaints by category</h3>
              <Bars data={stats.byCategory} total={stats.totalComplaints} />
            </div>
            <div className="card">
              <h3>Workload by staff</h3>
              <Bars data={stats.byStaff} total={stats.totalComplaints} />
            </div>
          </div>
        </>
      )}

      {msg && <div className={`alert ${msg.type}`}>{msg.text}</div>}

      <div className="card">
        <div className="card-head">
          <h3>All complaints</h3>
          <div className="tabs">
            {FILTERS.map(([v, l]) => (
              <button key={v} className={filter === v ? 'active' : ''} onClick={() => setFilter(v)}>{l}</button>
            ))}
          </div>
        </div>
        {rows.length === 0 ? <p className="muted">No complaints found.</p> : (
          <div className="table-wrap">
            <table>
              <thead>
                <tr><th>ID</th><th>Title</th><th>Category</th><th>Location</th><th>Student</th><th>Status</th><th>Assign staff</th><th>Update status</th><th>Date</th></tr>
              </thead>
              <tbody>
                {rows.map((c) => (
                  <tr key={c.id}>
                    <td><a href="#!" onClick={(e) => { e.preventDefault(); setSelected(c); }}><b>{c.complaintId}</b></a></td>
                    <td>{c.title}</td>
                    <td>{c.category}</td>
                    <td>{c.location}</td>
                    <td>{c.studentName}<br /><small className="muted">{c.studentRollNumber}</small></td>
                    <td><StatusBadge status={c.status} /></td>
                    <td>
                      <select disabled={c.status === 'RESOLVED'} value={c.staffId || ''} onChange={(e) => assign(c, e.target.value)}>
                        <option value="">Select staff…</option>
                        {staff.map((s) => <option key={s.id} value={s.id}>{s.name} – {s.specialization}</option>)}
                      </select>
                    </td>
                    <td>
                      <select disabled={c.status === 'RESOLVED'} value={c.status} onChange={(e) => changeStatus(c, e.target.value)}>
                        <option value="PENDING">Pending</option>
                        <option value="IN_PROGRESS">In Progress</option>
                        <option value="RESOLVED">Resolved</option>
                      </select>
                    </td>
                    <td>{fmt(c.createdAt)}</td>
                  </tr>
                ))}
              </tbody>
            </table>
          </div>
        )}
      </div>

      <div className="card">
        <div className="card-head">
          <h3>Maintenance staff ({staff.length})</h3>
          <button className="btn small" onClick={() => setShowStaff(!showStaff)}>{showStaff ? 'Hide' : 'Manage'}</button>
        </div>
        {showStaff && (
          <>
            <ul className="staff-list">
              {staff.map((s) => <li key={s.id}><b>{s.name}</b> — {s.specialization} · {s.phone}</li>)}
            </ul>
            <form className="inline" onSubmit={addStaff}>
              <input required placeholder="Name" value={newStaff.name} onChange={(e) => setNewStaff({ ...newStaff, name: e.target.value })} />
              <input placeholder="Phone (10 digits)" maxLength={10} value={newStaff.phone} onChange={(e) => setNewStaff({ ...newStaff, phone: e.target.value })} />
              <input placeholder="Specialization" value={newStaff.specialization} onChange={(e) => setNewStaff({ ...newStaff, specialization: e.target.value })} />
              <button className="btn primary">Add staff</button>
            </form>
          </>
        )}
      </div>

      {selected && <ComplaintDetails complaint={selected} onClose={() => setSelected(null)} />}
    </>
  );
}

function Bars({ data, total }) {
  const entries = Object.entries(data || {});
  if (!entries.length) return <p className="muted">No data yet.</p>;
  const max = Math.max(...entries.map(([, v]) => v), 1);
  return (
    <div className="bars">
      {entries.map(([k, v]) => (
        <div className="bar-row" key={k}>
          <span className="bar-label">{k}</span>
          <div className="bar-track"><div className="bar-fill" style={{ width: `${(v / max) * 100}%` }} /></div>
          <span className="bar-val">{v}</span>
        </div>
      ))}
    </div>
  );
}
