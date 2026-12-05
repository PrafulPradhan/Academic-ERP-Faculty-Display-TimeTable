import React, { useCallback, useEffect, useState } from 'react';
import {
  AlertCircle,
  BookOpen,
  Calendar,
  CheckCircle2,
  Plus,
  Shield,
  Trash2,
  UserPlus,
  Users,
} from 'lucide-react';
import { apiFetch, ApiRequestError } from '../api/client';
import { CourseRosterPanel } from '../components/CourseRosterPanel';
import { Navbar } from '../components/Navbar';
import { TimetableGrid } from '../components/TimetableGrid';
import {
  AdminOverview,
  CourseStudentsResponse,
  FacultyTimetableResponse,
  Role,
} from '../types/erp';

type AdminTab = 'timetables' | 'schedules' | 'assignments' | 'users';

export const AdminDashboardPage: React.FC = () => {
  const [tab, setTab] = useState<AdminTab>('timetables');
  const [overview, setOverview] = useState<AdminOverview | null>(null);
  const [loading, setLoading] = useState<boolean>(true);
  const [banner, setBanner] = useState<{ type: 'success' | 'error'; text: string } | null>(null);

  // Inspector state
  const [selectedFacultyId, setSelectedFacultyId] = useState<number | null>(null);
  const [facultyTimetable, setFacultyTimetable] = useState<FacultyTimetableResponse | null>(null);
  const [inspectorLoading, setInspectorLoading] = useState<boolean>(false);
  const [selectedCourseId, setSelectedCourseId] = useState<number | null>(null);
  const [roster, setRoster] = useState<CourseStudentsResponse | null>(null);
  const [rosterLoading, setRosterLoading] = useState<boolean>(false);
  const [rosterError, setRosterError] = useState<string | null>(null);

  // Schedule creation form
  const [schedCourseId, setSchedCourseId] = useState<number>(0);
  const [schedDay, setSchedDay] = useState<string>('FRIDAY');
  const [schedTime, setSchedTime] = useState<string>('15:45 - 17:15');
  const [schedRoom, setSchedRoom] = useState<string>('C-101');
  const [schedBuilding, setSchedBuilding] = useState<string>('Ramanujan Block');

  // Assignment & enrollment forms
  const [assignEmpId, setAssignEmpId] = useState<number>(0);
  const [assignCourseId, setAssignCourseId] = useState<number>(0);
  const [enrollStudentId, setEnrollStudentId] = useState<number>(0);
  const [enrollCourseId, setEnrollCourseId] = useState<number>(0);
  const [enrollComments, setEnrollComments] = useState<string>('');

  // Create OAuth user form
  const [newUserEmail, setNewUserEmail] = useState<string>('');
  const [newUserName, setNewUserName] = useState<string>('');
  const [newUserRole, setNewUserRole] = useState<Role>('FACULTY');
  const [newUserEmpId, setNewUserEmpId] = useState<string>('');

  const loadOverview = useCallback(async () => {
    setLoading(true);
    try {
      const data = await apiFetch<AdminOverview>('/api/admin/overview');
      setOverview(data);
      if (data.courses.length > 0) {
        setSchedCourseId((prev) => prev || data.courses[0].courseId);
        setAssignCourseId((prev) => prev || data.courses[0].courseId);
        setEnrollCourseId((prev) => prev || data.courses[0].courseId);
      }
      if (data.facultyList.length > 0) {
        setAssignEmpId((prev) => prev || data.facultyList[0].employeeId);
      }
      if (data.students.length > 0) {
        setEnrollStudentId((prev) => prev || data.students[0].studentId);
      }
    } catch (err) {
      setBanner({
        type: 'error',
        text: err instanceof ApiRequestError ? `${err.code}: ${err.message}` : 'Failed to load admin overview.',
      });
    } finally {
      setLoading(false);
    }
  }, []);

  useEffect(() => {
    loadOverview();
  }, [loadOverview]);

  const inspectFaculty = async (employeeId: number) => {
    setSelectedFacultyId(employeeId);
    setSelectedCourseId(null);
    setRoster(null);
    setRosterError(null);
    setInspectorLoading(true);
    try {
      const data = await apiFetch<FacultyTimetableResponse>(
        `/api/admin/faculty/${employeeId}/timetable`
      );
      setFacultyTimetable(data);
    } catch (err) {
      setBanner({
        type: 'error',
        text: err instanceof ApiRequestError ? `${err.code}: ${err.message}` : 'Failed to load timetable.',
      });
    } finally {
      setInspectorLoading(false);
    }
  };

  useEffect(() => {
    if (overview && overview.facultyList.length > 0 && selectedFacultyId === null) {
      inspectFaculty(overview.facultyList[0].employeeId);
    }
  }, [overview, selectedFacultyId]);

  const handleSelectCourse = async (courseId: number) => {
    setSelectedCourseId(courseId);
    setRosterLoading(true);
    setRosterError(null);
    try {
      const data = await apiFetch<CourseStudentsResponse>(`/api/admin/courses/${courseId}/students`);
      setRoster(data);
    } catch (err) {
      setRoster(null);
      setRosterError(err instanceof ApiRequestError ? `${err.code}: ${err.message}` : 'Failed to load roster.');
    } finally {
      setRosterLoading(false);
    }
  };

  const formatApiError = (err: unknown) => {
    if (err instanceof ApiRequestError) {
      if (err.fieldErrors) {
        const fields = Object.entries(err.fieldErrors)
          .map(([k, v]) => `${k}: ${v}`)
          .join('; ');
        return `${err.code} (${err.status}): ${err.message} [${fields}]`;
      }
      return `${err.code} (${err.status}): ${err.message}`;
    }
    return 'Operation failed.';
  };

  const handleAddSchedule = async (e: React.FormEvent) => {
    e.preventDefault();
    setBanner(null);
    try {
      await apiFetch('/api/admin/schedules', {
        method: 'POST',
        body: JSON.stringify({
          courseId: schedCourseId,
          day: schedDay,
          time: schedTime,
          room: schedRoom,
          building: schedBuilding,
        }),
      });
      setBanner({ type: 'success', text: 'Schedule slot added successfully.' });
      await loadOverview();
      if (selectedFacultyId) await inspectFaculty(selectedFacultyId);
    } catch (err) {
      setBanner({ type: 'error', text: formatApiError(err) });
    }
  };

  const handleDeleteSchedule = async (scheduleId: number) => {
    setBanner(null);
    try {
      await apiFetch(`/api/admin/schedules/${scheduleId}`, { method: 'DELETE' });
      setBanner({ type: 'success', text: `Schedule slot #${scheduleId} removed.` });
      await loadOverview();
      if (selectedFacultyId) await inspectFaculty(selectedFacultyId);
    } catch (err) {
      setBanner({ type: 'error', text: formatApiError(err) });
    }
  };

  const handleAssignFaculty = async (e: React.FormEvent) => {
    e.preventDefault();
    setBanner(null);
    try {
      await apiFetch('/api/admin/faculty-courses', {
        method: 'POST',
        body: JSON.stringify({ employeeId: assignEmpId, courseId: assignCourseId }),
      });
      setBanner({ type: 'success', text: 'Faculty assigned to course successfully.' });
      await loadOverview();
      if (selectedFacultyId) await inspectFaculty(selectedFacultyId);
    } catch (err) {
      setBanner({ type: 'error', text: formatApiError(err) });
    }
  };

  const handleEnrollStudent = async (e: React.FormEvent) => {
    e.preventDefault();
    setBanner(null);
    try {
      await apiFetch('/api/admin/enrollments', {
        method: 'POST',
        body: JSON.stringify({
          studentId: enrollStudentId,
          courseId: enrollCourseId,
          comments: enrollComments,
        }),
      });
      setBanner({ type: 'success', text: 'Student enrolled in course successfully.' });
      setEnrollComments('');
      await loadOverview();
      if (selectedCourseId === enrollCourseId) {
        await handleSelectCourse(enrollCourseId);
      }
    } catch (err) {
      setBanner({ type: 'error', text: formatApiError(err) });
    }
  };

  const handleCreateUser = async (e: React.FormEvent) => {
    e.preventDefault();
    setBanner(null);
    try {
      await apiFetch('/api/admin/users', {
        method: 'POST',
        body: JSON.stringify({
          email: newUserEmail,
          fullName: newUserName,
          role: newUserRole,
          employeeId: newUserEmpId ? Number(newUserEmpId) : null,
        }),
      });
      setBanner({ type: 'success', text: `OAuth user ${newUserEmail} created with role ${newUserRole}.` });
      setNewUserEmail('');
      setNewUserName('');
      setNewUserEmpId('');
      await loadOverview();
    } catch (err) {
      setBanner({ type: 'error', text: formatApiError(err) });
    }
  };

  const handleToggleUserActive = async (userId: number, role: Role, currentActive: boolean) => {
    setBanner(null);
    try {
      await apiFetch(`/api/admin/users/${userId}`, {
        method: 'PATCH',
        body: JSON.stringify({ role, active: !currentActive }),
      });
      setBanner({ type: 'success', text: 'User account status updated.' });
      await loadOverview();
    } catch (err) {
      setBanner({ type: 'error', text: formatApiError(err) });
    }
  };

  return (
    <div className="page-shell">
      <Navbar />
      <main className="page-container">
        <section className="page-header-banner">
          <div>
            <div className="eyebrow-tag">Admin RBAC Governance Console</div>
            <h1>Academic ERP Administration</h1>
            <p className="muted-text">
              Inspect faculty timetables, manage conflict-free room slots, enroll students within
              capacity, and govern Google OAuth RBAC roles.
            </p>
          </div>
          {overview && (
            <div className="kpi-grid">
              <div className="kpi-card">
                <Users size={18} />
                <div>
                  <div className="kpi-value">{overview.totalFaculty}</div>
                  <div className="kpi-label">Employees</div>
                </div>
              </div>
              <div className="kpi-card">
                <BookOpen size={18} />
                <div>
                  <div className="kpi-value">{overview.totalCourses}</div>
                  <div className="kpi-label">Courses</div>
                </div>
              </div>
              <div className="kpi-card">
                <Calendar size={18} />
                <div>
                  <div className="kpi-value">{overview.totalSchedules}</div>
                  <div className="kpi-label">Schedule Slots</div>
                </div>
              </div>
              <div className="kpi-card">
                <Shield size={18} />
                <div>
                  <div className="kpi-value">{overview.totalUsers}</div>
                  <div className="kpi-label">OAuth Users</div>
                </div>
              </div>
            </div>
          )}
        </section>

        {banner && (
          <div className={`alert ${banner.type === 'success' ? 'alert-success' : 'alert-error'}`}>
            {banner.type === 'success' ? <CheckCircle2 size={18} /> : <AlertCircle size={18} />}
            <div>{banner.text}</div>
          </div>
        )}

        <div className="admin-tabs">
          <button
            type="button"
            className={`tab-btn ${tab === 'timetables' ? 'active' : ''}`}
            onClick={() => setTab('timetables')}
          >
            <Calendar size={15} />
            Faculty Timetables
          </button>
          <button
            type="button"
            className={`tab-btn ${tab === 'schedules' ? 'active' : ''}`}
            onClick={() => setTab('schedules')}
          >
            <Plus size={15} />
            Schedule Manager
          </button>
          <button
            type="button"
            className={`tab-btn ${tab === 'assignments' ? 'active' : ''}`}
            onClick={() => setTab('assignments')}
          >
            <UserPlus size={15} />
            Assignments & Enrollments
          </button>
          <button
            type="button"
            className={`tab-btn ${tab === 'users' ? 'active' : ''}`}
            onClick={() => setTab('users')}
          >
            <Shield size={15} />
            OAuth RBAC Users
          </button>
        </div>

        {loading && !overview ? (
          <div className="card full-center-inline">
            <div className="spinner" />
            <p className="muted-text">Loading administration console...</p>
          </div>
        ) : null}

        {overview && tab === 'timetables' && (
          <div className="admin-stack">
            <div className="card selector-card">
              <label htmlFor="faculty-selector" className="filter-label">
                Inspect Faculty Timetable:
              </label>
              <select
                id="faculty-selector"
                className="select-input"
                value={selectedFacultyId ?? ''}
                onChange={(e) => inspectFaculty(Number(e.target.value))}
              >
                {overview.facultyList.map((f) => (
                  <option key={f.employeeId} value={f.employeeId}>
                    {f.fullName} ({f.title}) — {f.assignedCourseCount} courses · {f.email}
                  </option>
                ))}
              </select>
            </div>

            {inspectorLoading ? (
              <div className="card full-center-inline">
                <div className="spinner" />
                <p className="muted-text">Loading timetable...</p>
              </div>
            ) : (
              facultyTimetable && (
                <>
                  <TimetableGrid
                    timetable={facultyTimetable}
                    selectedCourseId={selectedCourseId}
                    onSelectCourse={handleSelectCourse}
                  />
                  <CourseRosterPanel
                    roster={roster}
                    loading={rosterLoading}
                    error={rosterError}
                  />
                </>
              )
            )}
          </div>
        )}

        {overview && tab === 'schedules' && (
          <div className="admin-two-col">
            <form className="card form-card" onSubmit={handleAddSchedule}>
              <h3>Add Timetable Slot</h3>
              <p className="muted-text">
                Validates room/building clashes and faculty overlapping schedules (returns HTTP 409
                on conflict).
              </p>

              <label className="field-label">
                Course
                <select
                  className="select-input"
                  value={schedCourseId}
                  onChange={(e) => setSchedCourseId(Number(e.target.value))}
                >
                  {overview.courses.map((c) => (
                    <option key={c.courseId} value={c.courseId}>
                      {c.courseCode} — {c.name}
                    </option>
                  ))}
                </select>
              </label>

              <label className="field-label">
                Day of Week
                <select
                  className="select-input"
                  value={schedDay}
                  onChange={(e) => setSchedDay(e.target.value)}
                >
                  {['MONDAY', 'TUESDAY', 'WEDNESDAY', 'THURSDAY', 'FRIDAY', 'SATURDAY'].map((d) => (
                    <option key={d} value={d}>
                      {d}
                    </option>
                  ))}
                </select>
              </label>

              <label className="field-label">
                Time Slot (24h HH:mm - HH:mm)
                <input
                  className="text-input"
                  value={schedTime}
                  onChange={(e) => setSchedTime(e.target.value)}
                  placeholder="09:30 - 11:00"
                  required
                />
              </label>

              <div className="field-row">
                <label className="field-label">
                  Room
                  <input
                    className="text-input"
                    value={schedRoom}
                    onChange={(e) => setSchedRoom(e.target.value)}
                    required
                  />
                </label>
                <label className="field-label">
                  Building
                  <input
                    className="text-input"
                    value={schedBuilding}
                    onChange={(e) => setSchedBuilding(e.target.value)}
                    required
                  />
                </label>
              </div>

              <button type="submit" className="btn btn-primary">
                <Plus size={15} />
                Create Schedule Slot
              </button>
            </form>

            <div className="card">
              <h3>All Course Schedules</h3>
              <div className="table-wrap">
                <table className="erp-table">
                  <thead>
                    <tr>
                      <th>Course</th>
                      <th>Faculty</th>
                      <th>Day & Time</th>
                      <th>Room</th>
                      <th>Action</th>
                    </tr>
                  </thead>
                  <tbody>
                    {overview.courses.flatMap((c) =>
                      c.schedules.map((slot) => (
                        <tr key={slot.scheduleId}>
                          <td>
                            <strong>{c.courseCode}</strong>
                            <div className="muted-text">{c.name}</div>
                          </td>
                          <td>{c.facultyNames.join(', ') || 'Unassigned'}</td>
                          <td>
                            <strong>{slot.day}</strong> {slot.time}
                          </td>
                          <td>
                            {slot.room} ({slot.building})
                          </td>
                          <td>
                            <button
                              type="button"
                              className="btn btn-ghost btn-sm text-danger"
                              onClick={() => handleDeleteSchedule(slot.scheduleId)}
                              title="Delete slot"
                            >
                              <Trash2 size={14} />
                            </button>
                          </td>
                        </tr>
                      ))
                    )}
                  </tbody>
                </table>
              </div>
            </div>
          </div>
        )}

        {overview && tab === 'assignments' && (
          <div className="admin-two-col">
            <form className="card form-card" onSubmit={handleAssignFaculty}>
              <h3>Assign Faculty to Course</h3>
              <p className="muted-text">
                Prevents duplicate assignment and detects time-slot overlaps across courses.
              </p>

              <label className="field-label">
                Faculty Member
                <select
                  className="select-input"
                  value={assignEmpId}
                  onChange={(e) => setAssignEmpId(Number(e.target.value))}
                >
                  {overview.facultyList.map((f) => (
                    <option key={f.employeeId} value={f.employeeId}>
                      {f.fullName} ({f.departmentName})
                    </option>
                  ))}
                </select>
              </label>

              <label className="field-label">
                Course
                <select
                  className="select-input"
                  value={assignCourseId}
                  onChange={(e) => setAssignCourseId(Number(e.target.value))}
                >
                  {overview.courses.map((c) => (
                    <option key={c.courseId} value={c.courseId}>
                      {c.courseCode} — {c.name}
                    </option>
                  ))}
                </select>
              </label>

              <button type="submit" className="btn btn-primary">
                Assign Faculty
              </button>
            </form>

            <form className="card form-card" onSubmit={handleEnrollStudent}>
              <h3>Enroll Student in Course</h3>
              <p className="muted-text">
                Enforces course capacity limits and rejects duplicate enrollments (HTTP 409).
              </p>

              <label className="field-label">
                Student
                <select
                  className="select-input"
                  value={enrollStudentId}
                  onChange={(e) => setEnrollStudentId(Number(e.target.value))}
                >
                  {overview.students.map((s) => (
                    <option key={s.studentId} value={s.studentId}>
                      {s.rollNumber} — {s.fullName} ({s.domainProgram})
                    </option>
                  ))}
                </select>
              </label>

              <label className="field-label">
                Course
                <select
                  className="select-input"
                  value={enrollCourseId}
                  onChange={(e) => setEnrollCourseId(Number(e.target.value))}
                >
                  {overview.courses.map((c) => (
                    <option key={c.courseId} value={c.courseId}>
                      {c.courseCode} — {c.name} ({c.enrolledCount}/{c.capacity})
                    </option>
                  ))}
                </select>
              </label>

              <label className="field-label">
                Enrollment Notes
                <input
                  className="text-input"
                  value={enrollComments}
                  onChange={(e) => setEnrollComments(e.target.value)}
                  placeholder="Optional enrollment remark"
                />
              </label>

              <button type="submit" className="btn btn-primary">
                Enroll Student
              </button>
            </form>
          </div>
        )}

        {overview && tab === 'users' && (
          <div className="admin-two-col">
            <form className="card form-card" onSubmit={handleCreateUser}>
              <h3>Provision Google OAuth User</h3>
              <p className="muted-text">
                Authorize a Google email with <code>ADMIN</code> or <code>FACULTY</code> RBAC role.
              </p>

              <label className="field-label">
                Google Email
                <input
                  type="email"
                  className="text-input"
                  value={newUserEmail}
                  onChange={(e) => setNewUserEmail(e.target.value)}
                  placeholder="faculty.name@gmail.com"
                  required
                />
              </label>

              <label className="field-label">
                Display Name
                <input
                  className="text-input"
                  value={newUserName}
                  onChange={(e) => setNewUserName(e.target.value)}
                  placeholder="Prof. New Faculty"
                  required
                />
              </label>

              <label className="field-label">
                RBAC Role
                <select
                  className="select-input"
                  value={newUserRole}
                  onChange={(e) => setNewUserRole(e.target.value as Role)}
                >
                  <option value="FACULTY">FACULTY (Normal User)</option>
                  <option value="ADMIN">ADMIN</option>
                </select>
              </label>

              <label className="field-label">
                Linked Employee Profile (Required for FACULTY)
                <select
                  className="select-input"
                  value={newUserEmpId}
                  onChange={(e) => setNewUserEmpId(e.target.value)}
                >
                  <option value="">None (Admin only)</option>
                  {overview.facultyList.map((f) => (
                    <option key={f.employeeId} value={f.employeeId}>
                      #{f.employeeId} {f.fullName} ({f.email})
                    </option>
                  ))}
                </select>
              </label>

              <button type="submit" className="btn btn-primary">
                Add Authorized User
              </button>
            </form>

            <div className="card">
              <h3>Authorized Google OAuth Accounts</h3>
              <div className="table-wrap">
                <table className="erp-table">
                  <thead>
                    <tr>
                      <th>Email</th>
                      <th>Role</th>
                      <th>Linked Employee</th>
                      <th>Status</th>
                      <th>Action</th>
                    </tr>
                  </thead>
                  <tbody>
                    {overview.users.map((u) => (
                      <tr key={u.userId}>
                        <td>
                          <strong>{u.fullName}</strong>
                          <div className="muted-text">{u.email}</div>
                        </td>
                        <td>
                          <span
                            className={`role-chip ${u.role === 'ADMIN' ? 'role-admin' : 'role-faculty'}`}
                          >
                            {u.role}
                          </span>
                        </td>
                        <td>{u.employeeName || '—'}</td>
                        <td>
                          <span className={`status-pill ${u.active ? 'status-on' : 'status-off'}`}>
                            {u.active ? 'Active' : 'Disabled'}
                          </span>
                        </td>
                        <td>
                          <button
                            type="button"
                            className="btn btn-outline btn-sm"
                            onClick={() => handleToggleUserActive(u.userId, u.role, u.active)}
                          >
                            {u.active ? 'Disable' : 'Enable'}
                          </button>
                        </td>
                      </tr>
                    ))}
                  </tbody>
                </table>
              </div>
            </div>
          </div>
        )}
      </main>
    </div>
  );
};
