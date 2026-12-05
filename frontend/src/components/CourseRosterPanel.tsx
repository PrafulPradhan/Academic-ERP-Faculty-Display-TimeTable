import React, { useMemo, useState } from 'react';
import {
  AlertCircle,
  BookOpen,
  Download,
  MapPin,
  Search,
  Users,
  X,
} from 'lucide-react';
import { CourseStudentsResponse } from '../types/erp';

interface CourseRosterPanelProps {
  roster: CourseStudentsResponse | null;
  loading: boolean;
  error: string | null;
  onClose?: () => void;
}

export const CourseRosterPanel: React.FC<CourseRosterPanelProps> = ({
  roster,
  loading,
  error,
  onClose,
}) => {
  const [search, setSearch] = useState('');

  const filteredStudents = useMemo(() => {
    if (!roster) return [];
    const q = search.trim().toLowerCase();
    if (!q) return roster.students;
    return roster.students.filter(
      (s) =>
        s.rollNumber.toLowerCase().includes(q) ||
        s.fullName.toLowerCase().includes(q) ||
        s.email.toLowerCase().includes(q) ||
        (s.specialisationCode || '').toLowerCase().includes(q) ||
        (s.domainProgram || '').toLowerCase().includes(q)
    );
  }, [roster, search]);

  const exportCsv = () => {
    if (!roster) return;
    const headers = [
      'Roll Number',
      'Name',
      'Email',
      'Program',
      'Batch',
      'Specialisation',
      'CGPA',
      'Total Credits',
      'Comments',
    ];
    const escape = (val: unknown) => {
      const str = val == null ? '' : String(val);
      return `"${str.replace(/"/g, '""')}"`;
    };
    const rows = roster.students.map((s) =>
      [
        s.rollNumber,
        s.fullName,
        s.email,
        s.domainProgram ?? '',
        s.domainBatch ?? '',
        s.specialisationCode ?? '',
        s.cgpa,
        s.totalCredits,
        s.comments ?? '',
      ]
        .map(escape)
        .join(',')
    );
    const csv = [headers.join(','), ...rows].join('\n');
    const blob = new Blob([csv], { type: 'text/csv;charset=utf-8;' });
    const url = URL.createObjectURL(blob);
    const link = document.createElement('a');
    link.href = url;
    link.download = `${roster.courseCode}_enrolled_students.csv`;
    link.click();
    URL.revokeObjectURL(url);
  };

  if (loading) {
    return (
      <section className="card roster-card">
        <div className="roster-loading">
          <div className="spinner" />
          <p className="muted-text">Loading enrolled students...</p>
        </div>
      </section>
    );
  }

  if (error) {
    return (
      <section className="card roster-card">
        <div className="alert alert-error">
          <AlertCircle size={18} />
          <div>
            <strong>Unable to load enrolled students</strong>
            <div>{error}</div>
          </div>
        </div>
      </section>
    );
  }

  if (!roster) {
    return (
      <section className="card roster-card roster-placeholder">
        <Users size={36} className="muted-icon" />
        <h3>Select a Course to View Enrolled Students</h3>
        <p className="muted-text">
          Click any course block in the timetable grid or course list above to inspect its full
          student roster, specialization breakdown, and CGPA details.
        </p>
      </section>
    );
  }

  const occupancyPct =
    roster.capacity > 0 ? Math.min(100, Math.round((roster.enrolledCount / roster.capacity) * 100)) : 0;

  return (
    <section className="card roster-card">
      <div className="roster-header">
        <div>
          <div className="roster-eyebrow">
            <BookOpen size={15} />
            <span>
              {roster.courseCode} · {roster.term} {roster.year} · {roster.credits} Credits
            </span>
          </div>
          <h2>{roster.courseName}</h2>
          <div className="chip-row">
            {roster.specialisations.length > 0 ? (
              roster.specialisations.map((sp) => (
                <span key={sp.specialisationId} className="spec-badge" title={sp.name}>
                  {sp.code} — {sp.name}
                </span>
              ))
            ) : (
              <span className="muted-text">General / No Specialisation Assigned</span>
            )}
          </div>
          {roster.schedules.length > 0 && (
            <div className="schedule-inline-list">
              {roster.schedules.map((slot) => (
                <span key={slot.scheduleId} className="room-chip">
                  <MapPin size={13} />
                  {slot.day} {slot.time} · Room {slot.room} ({slot.building})
                </span>
              ))}
            </div>
          )}
        </div>

        <div className="roster-actions">
          <div className="capacity-box">
            <div className="capacity-label">
              <span>Enrolled</span>
              <strong>
                {roster.enrolledCount} / {roster.capacity}
              </strong>
            </div>
            <div className="progress-track">
              <div className="progress-fill" style={{ width: `${occupancyPct}%` }} />
            </div>
          </div>
          {roster.students.length > 0 && (
            <button type="button" className="btn btn-outline btn-sm" onClick={exportCsv}>
              <Download size={15} />
              Export CSV
            </button>
          )}
          {onClose && (
            <button type="button" className="btn btn-ghost btn-sm" onClick={onClose} aria-label="Close">
              <X size={16} />
            </button>
          )}
        </div>
      </div>

      {roster.students.length === 0 ? (
        <div className="empty-state">
          <Users size={30} className="muted-icon" />
          <p>
            No students are currently enrolled in <strong>{roster.courseCode}</strong>.
          </p>
        </div>
      ) : (
        <>
          <div className="table-toolbar">
            <div className="search-box">
              <Search size={15} />
              <input
                type="text"
                placeholder="Filter by roll number, name, email, or specialisation..."
                value={search}
                onChange={(e) => setSearch(e.target.value)}
              />
            </div>
            <span className="muted-text">
              Showing {filteredStudents.length} of {roster.students.length} students
            </span>
          </div>

          <div className="table-wrap">
            <table className="erp-table">
              <thead>
                <tr>
                  <th>Roll Number</th>
                  <th>Student Name</th>
                  <th>Email</th>
                  <th>Program / Batch</th>
                  <th>Specialisation</th>
                  <th>CGPA</th>
                  <th>Credits</th>
                  <th>Notes</th>
                </tr>
              </thead>
              <tbody>
                {filteredStudents.map((s) => (
                  <tr key={s.studentId}>
                    <td>
                      <code className="roll-code">{s.rollNumber}</code>
                    </td>
                    <td className="font-medium">{s.fullName}</td>
                    <td className="muted-text">{s.email}</td>
                    <td>
                      {s.domainProgram} {s.domainBatch ? `(${s.domainBatch})` : ''}
                    </td>
                    <td>
                      {s.specialisationCode ? (
                        <span className="spec-badge" title={s.specialisationName || ''}>
                          {s.specialisationCode}
                        </span>
                      ) : (
                        <span className="muted-text">—</span>
                      )}
                    </td>
                    <td>
                      <span className="cgpa-pill">{Number(s.cgpa).toFixed(2)}</span>
                    </td>
                    <td>{s.totalCredits}</td>
                    <td className="muted-text">{s.comments || '—'}</td>
                  </tr>
                ))}
              </tbody>
            </table>
          </div>
        </>
      )}
    </section>
  );
};
