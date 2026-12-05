export type Role = 'ADMIN' | 'FACULTY';

export interface ApiErrorPayload {
  timestamp: string;
  status: number;
  error: string;
  code: string;
  message: string;
  path: string;
  fieldErrors?: Record<string, string>;
}

export interface AuthStatusResponse {
  oauthConfigured: boolean;
  googleLoginUrl: string;
}

export interface UserProfile {
  userId: number;
  email: string;
  fullName: string;
  role: Role;
  employeeId: number | null;
  employeeTitle: string | null;
  departmentName: string | null;
}

export interface SpecialisationSummary {
  specialisationId: number;
  code: string;
  name: string;
}

export interface ScheduleSlot {
  scheduleId: number;
  day: string;
  time: string;
  room: string;
  building: string;
}

export interface TimetableEntry {
  scheduleId: number;
  courseId: number;
  courseCode: string;
  courseName: string;
  credits: number;
  year: number;
  term: string;
  day: string;
  time: string;
  room: string;
  building: string;
  specialisations: SpecialisationSummary[];
  enrolledCount: number;
  capacity: number;
}

export interface FacultyCourseSummary {
  courseId: number;
  courseCode: string;
  name: string;
  description: string | null;
  year: number;
  term: string;
  credits: number;
  capacity: number;
  enrolledCount: number;
  specialisations: SpecialisationSummary[];
  schedules: ScheduleSlot[];
}

export interface FacultyTimetableResponse {
  employeeId: number;
  facultyName: string;
  email: string;
  title: string;
  departmentName: string | null;
  totalCourses: number;
  totalWeeklySessions: number;
  totalEnrollments: number;
  courses: FacultyCourseSummary[];
  timetableEntries: TimetableEntry[];
}

export interface EnrolledStudent {
  studentId: number;
  rollNumber: string;
  fullName: string;
  email: string;
  cgpa: number;
  totalCredits: number;
  graduationYear: number;
  domainProgram: string | null;
  domainBatch: string | null;
  specialisationCode: string | null;
  specialisationName: string | null;
  comments: string | null;
}

export interface CourseStudentsResponse {
  courseId: number;
  courseCode: string;
  courseName: string;
  credits: number;
  year: number;
  term: string;
  capacity: number;
  enrolledCount: number;
  specialisations: SpecialisationSummary[];
  schedules: ScheduleSlot[];
  students: EnrolledStudent[];
}

export interface AdminFaculty {
  employeeId: number;
  fullName: string;
  email: string;
  title: string;
  departmentName: string | null;
  assignedCourseCount: number;
}

export interface AdminCourse {
  courseId: number;
  courseCode: string;
  name: string;
  year: number;
  term: string;
  credits: number;
  capacity: number;
  enrolledCount: number;
  facultyNames: string[];
  facultyIds: number[];
  specialisations: SpecialisationSummary[];
  schedules: ScheduleSlot[];
}

export interface AdminStudent {
  studentId: number;
  rollNumber: string;
  fullName: string;
  email: string;
  domainProgram: string | null;
  domainBatch: string | null;
  specialisationCode: string | null;
}

export interface AdminUser {
  userId: number;
  email: string;
  fullName: string;
  role: Role;
  active: boolean;
  employeeId: number | null;
  employeeName: string | null;
  lastLoginAt: string | null;
}

export interface AdminOverview {
  totalFaculty: number;
  totalCourses: number;
  totalStudents: number;
  totalSchedules: number;
  totalUsers: number;
  facultyList: AdminFaculty[];
  courses: AdminCourse[];
  students: AdminStudent[];
  users: AdminUser[];
}
