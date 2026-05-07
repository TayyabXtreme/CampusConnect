let selectedAttFile = null;

document.addEventListener('DOMContentLoaded', () => {
    checkAuth();
    loadAttendance();
    loadStudentOptions();

    document.getElementById('markAttendanceBtn').addEventListener('click', () => {
        document.getElementById('attendanceForm').reset();
        document.getElementById('attDate').value = new Date().toISOString().split('T')[0];
        openModal('attendanceModal');
    });

    document.getElementById('attendanceForm').addEventListener('submit', async (e) => {
        e.preventDefault();
        const data = {
            studentId: document.getElementById('attStudentId').value,
            courseName: document.getElementById('attCourse').value,
            date: document.getElementById('attDate').value,
            status: document.getElementById('attStatus').value
        };

        const result = await API.markAttendance(data);
        if (result && result.success) {
            showToast(result.message);
            closeModal('attendanceModal');
            loadAttendance();
        } else {
            showToast(result ? result.message : 'Failed to mark attendance', 'error');
        }
    });

    // Filters
    document.getElementById('filterStudent').addEventListener('change', (e) => {
        const val = e.target.value;
        if (val) {
            loadAttendanceByStudent(val);
        } else {
            loadAttendance();
        }
    });

    document.getElementById('filterCourse').addEventListener('change', (e) => {
        const val = e.target.value;
        if (val) {
            loadAttendanceByCourse(val);
        } else {
            loadAttendance();
        }
    });

    // CSV Upload
    setupAttendanceUpload();
});

function setupAttendanceUpload() {
    const uploadBtn = document.getElementById('uploadAttendanceBtn');
    const dropZone = document.getElementById('dropZoneAtt');
    const fileInput = document.getElementById('attendanceFileInput');
    const confirmBtn = document.getElementById('uploadAttConfirmBtn');
    const downloadTemplate = document.getElementById('downloadAttTemplate');

    uploadBtn.addEventListener('click', () => {
        selectedAttFile = null;
        resetAttUploadZone();
        openModal('uploadAttModal');
    });

    dropZone.addEventListener('click', (e) => {
        e.preventDefault();
        e.stopPropagation();
        fileInput.value = '';
        fileInput.click();
    });

    dropZone.addEventListener('dragover', (e) => {
        e.preventDefault();
        e.stopPropagation();
        dropZone.classList.add('drag-over');
    });

    dropZone.addEventListener('dragleave', (e) => {
        e.preventDefault();
        dropZone.classList.remove('drag-over');
    });

    dropZone.addEventListener('drop', (e) => {
        e.preventDefault();
        e.stopPropagation();
        dropZone.classList.remove('drag-over');
        const files = e.dataTransfer.files;
        if (files.length > 0) handleAttFileSelect(files[0]);
    });

    fileInput.addEventListener('change', (e) => {
        if (e.target.files.length > 0) handleAttFileSelect(e.target.files[0]);
    });

    confirmBtn.addEventListener('click', uploadAttendanceFile);

    downloadTemplate.addEventListener('click', (e) => {
        e.preventDefault();
        downloadAttendanceTemplate();
    });
}

function handleAttFileSelect(file) {
    const validExtensions = ['.csv', '.xlsx', '.xls'];
    const ext = '.' + file.name.split('.').pop().toLowerCase();

    if (!validExtensions.includes(ext)) {
        showToast('Please upload a CSV file (.csv)', 'error');
        return;
    }

    selectedAttFile = file;
    const dropZone = document.getElementById('dropZoneAtt');
    dropZone.classList.add('file-selected');
    dropZone.innerHTML = `
        <svg xmlns="http://www.w3.org/2000/svg" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" width="48" height="48">
            <path d="M22 11.08V12a10 10 0 1 1-5.93-9.14"/>
            <polyline points="22 4 12 14.01 9 11.01"/>
        </svg>
        <p><strong>${file.name}</strong></p>
        <p class="upload-hint">${(file.size / 1024).toFixed(1)} KB - Click to change file</p>
    `;
    document.getElementById('uploadAttConfirmBtn').disabled = false;
}

function resetAttUploadZone() {
    const dropZone = document.getElementById('dropZoneAtt');
    dropZone.classList.remove('file-selected');
    dropZone.innerHTML = `
        <svg xmlns="http://www.w3.org/2000/svg" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" width="48" height="48">
            <path d="M21 15v4a2 2 0 0 1-2 2H5a2 2 0 0 1-2-2v-4"/>
            <polyline points="17 8 12 3 7 8"/>
            <line x1="12" y1="3" x2="12" y2="15"/>
        </svg>
        <p>Drag & drop your CSV file here</p>
        <p class="upload-hint">or click to browse</p>
    `;
    document.getElementById('uploadAttConfirmBtn').disabled = true;
    document.getElementById('uploadAttProgress').style.display = 'none';
    document.getElementById('attendanceFileInput').value = '';
}

async function uploadAttendanceFile() {
    if (!selectedAttFile) return;

    const progressDiv = document.getElementById('uploadAttProgress');
    const progressFill = document.getElementById('progressAttFill');
    const statusText = document.getElementById('uploadAttStatus');

    progressDiv.style.display = 'block';
    progressFill.style.width = '30%';
    statusText.textContent = 'Reading file...';

    try {
        const formData = new FormData();
        formData.append('file', selectedAttFile);

        progressFill.style.width = '60%';
        statusText.textContent = 'Uploading to server...';

        const response = await fetch(`${API_BASE}/attendance/upload`, {
            method: 'POST',
            headers: { 'Authorization': localStorage.getItem('token') || '' },
            body: formData
        });

        progressFill.style.width = '90%';
        statusText.textContent = 'Processing...';

        const result = await response.json();

        progressFill.style.width = '100%';

        if (result.success) {
            statusText.textContent = result.message;
            showToast(result.message);
            setTimeout(() => {
                closeModal('uploadAttModal');
                loadAttendance();
            }, 1500);
        } else {
            statusText.textContent = 'Error: ' + result.message;
            showToast(result.message, 'error');
        }
    } catch (err) {
        statusText.textContent = 'Upload failed!';
        showToast('Upload failed: ' + err.message, 'error');
    }
}

function downloadAttendanceTemplate() {
    const today = new Date().toISOString().split('T')[0];
    const csvContent = `student_id,course_name,date,status
STU001,Data Structures,${today},PRESENT
STU002,Data Structures,${today},ABSENT
STU003,Data Structures,${today},PRESENT
STU001,Operating Systems,${today},LATE`;

    const blob = new Blob([csvContent], { type: 'text/csv' });
    const url = URL.createObjectURL(blob);
    const a = document.createElement('a');
    a.href = url;
    a.download = 'attendance_template.csv';
    a.click();
    URL.revokeObjectURL(url);
    showToast('Template downloaded!');
}

async function loadStudentOptions() {
    try {
        const students = await API.getStudents();
        const select = document.getElementById('attStudentId');
        const filterSelect = document.getElementById('filterStudent');

        students.forEach(s => {
            const opt = document.createElement('option');
            opt.value = s.studentId;
            opt.textContent = `${s.studentId} - ${s.firstName} ${s.lastName}`;
            select.appendChild(opt);

            const filterOpt = opt.cloneNode(true);
            filterSelect.appendChild(filterOpt);
        });
    } catch (err) {
        console.error('Failed to load students:', err);
    }
}

async function loadAttendance() {
    try {
        const records = await API.getAttendance();
        renderAttendance(records);
        updateCourseFilter(records);
    } catch (err) {
        showToast('Failed to load attendance', 'error');
    }
}

async function loadAttendanceByStudent(studentId) {
    try {
        const records = await API.getAttendanceByStudent(studentId);
        renderAttendance(records);
    } catch (err) {
        showToast('Failed to load attendance', 'error');
    }
}

async function loadAttendanceByCourse(course) {
    try {
        const response = await fetch(`${API_BASE}/attendance?course=${encodeURIComponent(course)}`, {
            headers: API.getHeaders()
        });
        const records = await response.json();
        renderAttendance(records);
    } catch (err) {
        showToast('Failed to load attendance', 'error');
    }
}

function updateCourseFilter(records) {
    const courses = [...new Set(records.map(r => r.courseName))];
    const filterCourse = document.getElementById('filterCourse');
    filterCourse.innerHTML = '<option value="">All Courses</option>';
    courses.forEach(course => {
        const opt = document.createElement('option');
        opt.value = course;
        opt.textContent = course;
        filterCourse.appendChild(opt);
    });
}

function renderAttendance(records) {
    const tbody = document.getElementById('attendanceTableBody');
    if (!records || records.length === 0) {
        tbody.innerHTML = '<tr><td colspan="5" class="empty-state">No attendance records found</td></tr>';
        return;
    }

    tbody.innerHTML = records.map(r => `
        <tr>
            <td><span class="badge">${r.studentId}</span></td>
            <td>${r.courseName}</td>
            <td>${r.date}</td>
            <td><span class="status-badge status-${r.status.toLowerCase()}">${r.status}</span></td>
            <td>
                <button class="btn-icon btn-delete" onclick="deleteAttendance(${r.id})" title="Delete">
                    <svg xmlns="http://www.w3.org/2000/svg" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
                        <polyline points="3 6 5 6 21 6"/>
                        <path d="M19 6v14a2 2 0 0 1-2 2H7a2 2 0 0 1-2-2V6m3 0V4a2 2 0 0 1 2-2h4a2 2 0 0 1 2 2v2"/>
                    </svg>
                </button>
            </td>
        </tr>
    `).join('');
}

async function deleteAttendance(id) {
    if (!confirm('Delete this attendance record?')) return;

    const result = await API.deleteAttendance(id);
    if (result && result.success) {
        showToast(result.message);
        loadAttendance();
    } else {
        showToast(result ? result.message : 'Delete failed', 'error');
    }
}
