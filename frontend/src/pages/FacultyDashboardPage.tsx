import React, { useCallback, useEffect, useState } from 'react';
import { AlertCircle, BookOpen, Calendar, DoorOpen, Users } from 'lucide-react';
import { apiFetch, ApiRequestError } from '../api/client';
import { CourseRosterPanel } from '../components/CourseRosterPanel';
import { Navbar } from '../components/Navbar';
import { TimetableGrid } from '../components/TimetableGrid';
import { CourseStudentsResponse, FacultyTimetableResponse } from '../types/erp';

export const FacultyDashboardPage: React.FC = () => {
  const [timetable, setTimetable] = useState<FacultyTimetableResponse | null>(null);
  const [loading, setLoading] = useState<boolean>(true);
  const [error, setError] = useState<string | null>(null);

  const [selectedCourseId, setSelectedCourseId] = useState<number | null>(null);
  const [roster, setRoster] = useState<CourseStudentsResponse | null>(null);
  const [rosterLoading, setRosterLoading] = useState<boolean>(false);
  const [rosterError, setRosterError] = useState<string | null>(null);

  useEffect(() => {
    setLoading(true);
    apiFetch<FacultyTimetableResponse>('/api/faculty/timetable')
      .then((data) => {
        setTimetable(data);
        setError(null);
      })
      .catch((err) => {
        setError(err instanceof ApiRequestError ? err.message : 'Failed to load timetable.');
      })
      .finally(() => setLoading(false));
  }, []);

  const handleSelectCourse = useCallback(async (courseId: number) => {
    setSelectedCourseId(courseId);
    setRosterLoading(true);
    setRosterError(null);
    try {
      const data = await apiFetch<CourseStudentsResponse>(
        `/api/faculty/courses/${courseId}/students`
      );
      setRoster(data);
    } catch (err) {
      setRoster(null);
      setRosterError(
        err instanceof ApiRequestError
          ? `${err.code}: ${err.message}`
          : 'Failed to load enrolled students.'
      );
    } finally {
      setRosterLoading(false);
    }
  }, []);

  const distinctRooms = timetable
    ? new Set(timetable.timetableEntries.map((e) => `${e.room}-${e.building}`)).size
    : 0;

  return (
    <div className="page-shell">
      <Navbar />
      <main className="page-container">
        {loading && (
          <div className="card full-center-inline">
            <div className="spinner" />
            <p className="muted-text">Loading faculty timetable...</p>
          </div>
        )}

        {error && (
          <div className="alert alert-error">
            <AlertCircle size={18} />
            <div>{error}</div>
          </div>
        )}

        {timetable && (
          <>
            <section className="page-header-banner">
              <div>
                <div className="eyebrow-tag">Faculty Teaching Schedule</div>
                <h1>Welcome, {timetable.facultyName}</h1>
                <p className="muted-text">
                  {timetable.title}
                  {timetable.departmentName ? ` · ${timetable.departmentName}` : ''} ·{' '}
                  {timetable.email}
                </p>
              </div>

              <div className="kpi-grid">
                <div className="kpi-card">
                  <BookOpen size={18} />
                  <div>
                    <div className="kpi-value">{timetable.totalCourses}</div>
                    <div className="kpi-label">Courses Taught</div>
                  </div>
                </div>
                <div className="kpi-card">
                  <Calendar size={18} />
                  <div>
                    <div className="kpi-value">{timetable.totalWeeklySessions}</div>
                    <div className="kpi-label">Weekly Sessions</div>
                  </div>
                </div>
                <div className="kpi-card">
                  <Users size={18} />
                  <div>
                    <div className="kpi-value">{timetable.totalEnrollments}</div>
                    <div className="kpi-label">Enrolled Students</div>
                  </div>
                </div>
                <div className="kpi-card">
                  <DoorOpen size={18} />
                  <div>
                    <div className="kpi-value">{distinctRooms}</div>
                    <div className="kpi-label">Rooms Assigned</div>
                  </div>
                </div>
              </div>
            </section>

            <TimetableGrid
              timetable={timetable}
              selectedCourseId={selectedCourseId}
              onSelectCourse={handleSelectCourse}
            />

            <CourseRosterPanel
              roster={roster}
              loading={rosterLoading}
              error={rosterError}
              onClose={() => {
                setSelectedCourseId(null);
                setRoster(null);
                setRosterError(null);
              }}
            />
          </>
        )}
      </main>
    </div>
  );
};
