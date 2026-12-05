import React, { useMemo, useState } from 'react';
import { Calendar, Clock, LayoutGrid, List, MapPin, Users } from 'lucide-react';
import { FacultyTimetableResponse, TimetableEntry } from '../types/erp';

const DAYS = ['MONDAY', 'TUESDAY', 'WEDNESDAY', 'THURSDAY', 'FRIDAY', 'SATURDAY'] as const;

interface TimetableGridProps {
  timetable: FacultyTimetableResponse;
  selectedCourseId: number | null;
  onSelectCourse: (courseId: number) => void;
}

export const TimetableGrid: React.FC<TimetableGridProps> = ({
  timetable,
  selectedCourseId,
  onSelectCourse,
}) => {
  const [viewMode, setViewMode] = useState<'grid' | 'list'>('grid');
  const [specFilter, setSpecFilter] = useState<string>('ALL');

  const allSpecialisations = useMemo(() => {
    const map = new Map<string, string>();
    timetable.courses.forEach((c) =>
      c.specialisations.forEach((sp) => map.set(sp.code, sp.name))
    );
    return Array.from(map.entries());
  }, [timetable.courses]);

  const filteredEntries = useMemo(() => {
    if (specFilter === 'ALL') return timetable.timetableEntries;
    return timetable.timetableEntries.filter((e) =>
      e.specialisations.some((sp) => sp.code === specFilter)
    );
  }, [timetable.timetableEntries, specFilter]);

  const filteredCourses = useMemo(() => {
    if (specFilter === 'ALL') return timetable.courses;
    return timetable.courses.filter((c) =>
      c.specialisations.some((sp) => sp.code === specFilter)
    );
  }, [timetable.courses, specFilter]);

  const entriesByDay = useMemo(() => {
    const grouped: Record<string, TimetableEntry[]> = {};
    DAYS.forEach((d) => {
      grouped[d] = [];
    });
    filteredEntries.forEach((entry) => {
      const key = entry.day.toUpperCase();
      if (!grouped[key]) grouped[key] = [];
      grouped[key].push(entry);
    });
    return grouped;
  }, [filteredEntries]);

  if (timetable.courses.length === 0) {
    return (
      <div className="card empty-state">
        <Calendar size={36} className="muted-icon" />
        <h3>No Courses Assigned</h3>
        <p className="muted-text">
          {timetable.facultyName} currently has no assigned courses or timetable slots for this term.
        </p>
      </div>
    );
  }

  return (
    <div className="timetable-wrapper">
      <div className="toolbar-row">
        <div className="filter-group">
          <label htmlFor="spec-filter" className="filter-label">
            Specialisation:
          </label>
          <select
            id="spec-filter"
            className="select-input"
            value={specFilter}
            onChange={(e) => setSpecFilter(e.target.value)}
          >
            <option value="ALL">All Specialisations ({timetable.courses.length} courses)</option>
            {allSpecialisations.map(([code, name]) => (
              <option key={code} value={code}>
                {code} — {name}
              </option>
            ))}
          </select>
        </div>

        <div className="segmented-control">
          <button
            type="button"
            className={`seg-btn ${viewMode === 'grid' ? 'active' : ''}`}
            onClick={() => setViewMode('grid')}
          >
            <LayoutGrid size={15} />
            Weekly Grid
          </button>
          <button
            type="button"
            className={`seg-btn ${viewMode === 'list' ? 'active' : ''}`}
            onClick={() => setViewMode('list')}
          >
            <List size={15} />
            Courses & Rooms
          </button>
        </div>
      </div>

      {viewMode === 'grid' ? (
        <div className="week-grid">
          {DAYS.map((day) => {
            const slots = entriesByDay[day] || [];
            return (
              <div key={day} className="day-column">
                <div className="day-header">
                  <span>{day.slice(0, 3)}</span>
                  <span className="day-count">{slots.length}</span>
                </div>
                <div className="day-body">
                  {slots.length === 0 ? (
                    <div className="day-empty">No classes</div>
                  ) : (
                    slots.map((slot) => {
                      const active = selectedCourseId === slot.courseId;
                      return (
                        <button
                          key={slot.scheduleId}
                          type="button"
                          onClick={() => onSelectCourse(slot.courseId)}
                          className={`slot-card ${active ? 'slot-card-active' : ''}`}
                        >
                          <div className="slot-time">
                            <Clock size={12} />
                            <span>{slot.time}</span>
                          </div>
                          <div className="slot-code">{slot.courseCode}</div>
                          <div className="slot-name">{slot.courseName}</div>
                          <div className="slot-room">
                            <MapPin size={12} />
                            <span>
                              {slot.room} · {slot.building}
                            </span>
                          </div>
                          <div className="slot-specs">
                            {slot.specialisations.map((sp) => (
                              <span key={sp.specialisationId} className="spec-badge-sm">
                                {sp.code}
                              </span>
                            ))}
                          </div>
                          <div className="slot-footer">
                            <Users size={12} />
                            <span>
                              {slot.enrolledCount}/{slot.capacity} enrolled
                            </span>
                          </div>
                        </button>
                      );
                    })
                  )}
                </div>
              </div>
            );
          })}
        </div>
      ) : (
        <div className="course-cards-grid">
          {filteredCourses.map((course) => {
            const active = selectedCourseId === course.courseId;
            return (
              <div
                key={course.courseId}
                className={`card course-summary-card ${active ? 'course-card-active' : ''}`}
              >
                <div className="course-card-top">
                  <div>
                    <span className="course-code-pill">{course.courseCode}</span>
                    <h3>{course.name}</h3>
                    <p className="muted-text small-desc">
                      {course.term} {course.year} · {course.credits} Credits
                    </p>
                  </div>
                  <span className="enrolled-pill">
                    <Users size={13} />
                    {course.enrolledCount}/{course.capacity}
                  </span>
                </div>

                <div className="chip-row">
                  {course.specialisations.map((sp) => (
                    <span key={sp.specialisationId} className="spec-badge" title={sp.name}>
                      {sp.code} — {sp.name}
                    </span>
                  ))}
                </div>

                <div className="schedule-rows">
                  {course.schedules.length === 0 ? (
                    <span className="muted-text">No timetable slot assigned yet.</span>
                  ) : (
                    course.schedules.map((slot) => (
                      <div key={slot.scheduleId} className="schedule-line">
                        <span>
                          <strong>{slot.day}</strong> {slot.time}
                        </span>
                        <span className="room-chip">
                          <MapPin size={12} />
                          Room {slot.room} ({slot.building})
                        </span>
                      </div>
                    ))
                  )}
                </div>

                <button
                  type="button"
                  className={`btn ${active ? 'btn-primary' : 'btn-outline'} btn-sm full-width`}
                  onClick={() => onSelectCourse(course.courseId)}
                >
                  <Users size={14} />
                  {active ? 'Viewing Enrolled Students' : 'View Enrolled Students'}
                </button>
              </div>
            );
          })}
        </div>
      )}
    </div>
  );
};
