const API_BASE = 'http://localhost:8080/api';

const API = {
    getHeaders() {
        const headers = { 'Content-Type': 'application/json' };
        const token = localStorage.getItem('token');
        if (token) headers['Authorization'] = token;
        return headers;
    },

    async request(endpoint, method = 'GET', body = null) {
        const options = {
            method,
            headers: this.getHeaders()
        };
        if (body) options.body = JSON.stringify(body);

        const response = await fetch(`${API_BASE}${endpoint}`, options);
        const data = await response.json();

        if (response.status === 401) {
            localStorage.removeItem('token');
            localStorage.removeItem('adminName');
            window.location.href = 'index.html';
            return null;
        }

        return data;
    },

    // Auth
    async login(username, password) {
        return this.request('/auth/login', 'POST', { username, password });
    },

    async logout() {
        await this.request('/auth/logout', 'POST');
        localStorage.removeItem('token');
        localStorage.removeItem('adminName');
        window.location.href = 'index.html';
    },

    async validateSession() {
        try {
            const result = await this.request('/auth/validate');
            return result && result.success;
        } catch {
            return false;
        }
    },

    // Students
    async getStudents() {
        return this.request('/students');
    },

    async getStudent(studentId) {
        return this.request(`/students/${studentId}`);
    },

    async addStudent(student) {
        return this.request('/students', 'POST', student);
    },

    async updateStudent(student) {
        return this.request('/students', 'PUT', student);
    },

    async deleteStudent(studentId) {
        return this.request(`/students/${studentId}`, 'DELETE');
    },

    async searchStudents(query) {
        return this.request(`/students?search=${encodeURIComponent(query)}`);
    },

    // Attendance
    async getAttendance() {
        return this.request('/attendance');
    },

    async getAttendanceByStudent(studentId) {
        return this.request(`/attendance?student=${encodeURIComponent(studentId)}`);
    },

    async markAttendance(data) {
        return this.request('/attendance', 'POST', data);
    },

    async deleteAttendance(id) {
        return this.request(`/attendance/${id}`, 'DELETE');
    },

    // Notices
    async getNotices() {
        return this.request('/notices');
    },

    async addNotice(notice) {
        return this.request('/notices', 'POST', notice);
    },

    async updateNotice(notice) {
        return this.request('/notices', 'PUT', notice);
    },

    async deleteNotice(id) {
        return this.request(`/notices/${id}`, 'DELETE');
    },

    // Stats
    async getStats() {
        return this.request('/stats');
    }
};
