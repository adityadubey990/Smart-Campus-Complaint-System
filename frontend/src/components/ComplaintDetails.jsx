import StatusBadge, { fmt } from './StatusBadge.jsx';

const STEPS = ['PENDING', 'IN_PROGRESS', 'RESOLVED'];

export default function ComplaintDetails({ complaint, onClose }) {
  const idx = STEPS.indexOf(complaint.status);
  return (
    <div className="modal-backdrop" onClick={onClose}>
      <div className="modal" onClick={(e) => e.stopPropagation()}>
        <div className="modal-head">
          <h3>{complaint.complaintId}</h3>
          <button className="btn ghost" onClick={onClose}>✕</button>
        </div>

        <div className="tracker">
          {STEPS.map((s, i) => (
            <div key={s} className={`step ${i <= idx ? 'done' : ''}`}>
              <div className="dot">{i <= idx ? '✓' : i + 1}</div>
              <span>{s === 'IN_PROGRESS' ? 'In Progress' : s[0] + s.slice(1).toLowerCase()}</span>
            </div>
          ))}
        </div>

        <h4>{complaint.title} <StatusBadge status={complaint.status} /></h4>
        <p className="muted">{complaint.description}</p>
        <dl className="details">
          <dt>Category</dt><dd>{complaint.category}</dd>
          <dt>Location</dt><dd>{complaint.location}</dd>
          <dt>Submitted by</dt><dd>{complaint.studentName} ({complaint.studentRollNumber})</dd>
          <dt>Submitted on</dt><dd>{fmt(complaint.createdAt)}</dd>
          <dt>Assigned to</dt>
          <dd>{complaint.staffName ? `${complaint.staffName} (${complaint.staffPhone || 'no phone'})` : 'Not assigned yet'}</dd>
          <dt>Last updated</dt><dd>{fmt(complaint.updatedAt)}</dd>
          {complaint.resolvedAt && (<><dt>Resolved on</dt><dd>{fmt(complaint.resolvedAt)}</dd></>)}
          {complaint.remarks && (<><dt>Remarks</dt><dd>{complaint.remarks}</dd></>)}
        </dl>
      </div>
    </div>
  );
}
