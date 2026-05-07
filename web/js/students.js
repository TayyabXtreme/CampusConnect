let editMode = false;
let selectedFile = null;

document.addEventListener('DOMContentLoaded', () => {
    checkAuth();
    loadStudents();

    document.getElementById('addStudentBtn').addEventListener('click', () => {
        editMode = false;
        document.getElementById('modalTitle').textContent = 'Add New Student';
        document.getElementById('submitBtn').textContent = 'Add Student';
        document.getElementById('studentForm').reset();
        document.getElementById('studentId').disabled = false;
        openModal('studentModal');
    });

    document.getElementById('studentForm').addEventListener('submit', async (e) => {
        e.preventDefault();
        const student = {
            studentId: document.getElementById('studentId').value,
            firstName: document.getElementById('firstName').value,
            lastName: document.getElementById('lastName').value,
            email: document.getElementById('email').value,
            department: document.getElementById('department').value,
            semester: document.getElementById('semester').value,
            phone: document.getElementById('phone').value
        };

        let result;
        if (editMode) {
            result = await API.updateStudent(student);
        } else {
            result = await API.addStudent(student);
        }

        if (result && result.success) {
            showToast(result.message);
            closeModal('studentModal');
            loadStudents();
        } else {
            showToast(result ? result.message : 'Operation failed', 'error');
        }
    });

    // Search
    let searchTimeout;
    document.getElementById('searchInput').addEventListener('input', (e) => {
        clearTimeout(searchTimeout);
        searchTimeout = setTimeout(() => {
            const query = e.target.value.trim();
            if (query.length > 0) {
                searchStudents(query);
            } else {
                loadStudents();
            }
        }, 300);
    });

    // CSV Upload
    setupUpload();
});

function setupUpload() {
    const uploadBtn = document.getElementById('uploadStudentBtn');
    const dropZone = document.getElementById('dropZone');
    const fileInput = document.getElementById('studentFileInput');
    const confirmBtn = document.getElementById('uploadConfirmBtn');
    const downloadTemplate = document.getElementById('downloadTemplate');

    uploadBtn.addEventListener('click', () => {
        selectedFile = null;
        resetUploadZone();
        openModal('uploadModal');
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
        if (files.length > 0) handleFileSelect(files[0]);
    });

    fileInput.addEventListener('change', (e) => {
        if (e.target.files.length > 0) handleFileSelect(e.target.files[0]);
    });

    confirmBtn.addEventListener('click', uploadStudentFile);

    downloadTemplate.addEventListener('click', (e) => {
        e.preventDefault();
        downloadStudentTemplate();
    });
}

function handleFileSelect(file) {
    const validTypes = ['text/csv', 'application/vnd.ms-excel', 'application/vnd.openxmlformats-officedocument.spreadsheetml.sheet'];
    const validExtensions = ['.csv', '.xlsx', '.xls'];
    const ext = '.' + file.name.split('.').pop().toLowerCase();

    if (!validExtensions.includes(ext)) {
        showToast('Please upload a CSV file (.csv)', 'error');
        return;
    }

    selectedFile = file;
    const dropZone = document.getElementById('dropZone');
    dropZone.classList.add('file-selected');
    dropZone.innerHTML = `
        <svg xmlns="http://www.w3.org/2000/svg" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" width="48" height="48">
            <path d="M22 11.08V12a10 10 0 1 1-5.93-9.14"/>
            <polyline points="22 4 12 14.01 9 11.01"/>
        </svg>
        <p><strong>${file.name}</strong></p>
        <p class="upload-hint">${(file.size / 1024).toFixed(1)} KB - Click to change file</p>
    `;
    document.getElementById('uploadConfirmBtn').disabled = false;
}

function resetUploadZone() {
    const dropZone = document.getElementById('dropZone');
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
    document.getElementById('uploadConfirmBtn').disabled = true;
    document.getElementById('uploadProgress').style.display = 'none';
    document.getElementById('studentFileInput').value = '';
}

async function uploadStudentFile() {
    if (!selectedFile) return;

    const progressDiv = document.getElementById('uploadProgress');
    const progressFill = document.getElementById('progressFill');
    const statusText = document.getElementById('uploadStatus');

    progressDiv.style.display = 'block';
    progressFill.style.width = '30%';
    statusText.textContent = 'Reading file...';

    try {
        const formData = new FormData();
        formData.append('file', selectedFile);

        progressFill.style.width = '60%';
        statusText.textContent = 'Uploading to server...';

        const response = await fetch(`${API_BASE}/students/upload`, {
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
                closeModal('uploadModal');
                loadStudents();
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

function downloadStudentTemplate() {
    const csvContent = `student_id,first_name,last_name,email,department,semester,phone
STU001,John,Doe,john.doe@email.com,Computer Science,6,9876543210
STU002,Jane,Smith,jane.smith@email.com,Information Technology,4,9876543211
STU003,Mike,Johnson,mike.j@email.com,Electronics,3,9876543212`;

    const blob = new Blob([csvContent], { type: 'text/csv' });
    const url = URL.createObjectURL(blob);
    const a = document.createElement('a');
    a.href = url;
    a.download = 'students_template.csv';
    a.click();
    URL.revokeObjectURL(url);
    showToast('Template downloaded!');
}

async function loadStudents() {
    try {
        const students = await API.getStudents();
        renderStudents(students);
    } catch (err) {
        showToast('Failed to load students', 'error');
    }
}

async function searchStudents(query) {
    try {
        const students = await API.searchStudents(query);
        renderStudents(students);
    } catch (err) {
        showToast('Search failed', 'error');
    }
}

function renderStudents(students) {
    const tbody = document.getElementById('studentsTableBody');
    if (!students || students.length === 0) {
        tbody.innerHTML = '<tr><td colspan="7" class="empty-state">No students found</td></tr>';
        return;
    }

    tbody.innerHTML = students.map(s => `
        <tr>
            <td><span class="badge">${s.studentId}</span></td>
            <td>${s.firstName} ${s.lastName}</td>
            <td>${s.email}</td>
            <td>${s.department}</td>
            <td>${s.semester}</td>
            <td>${s.phone || '-'}</td>
            <td>
                <div class="actions-cell">
                    <button class="btn-icon btn-edit" onclick="editStudent('${s.studentId}')" title="Edit">
                        <svg xmlns="http://www.w3.org/2000/svg" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
                            <path d="M11 4H4a2 2 0 0 0-2 2v14a2 2 0 0 0 2 2h14a2 2 0 0 0 2-2v-7"/>
                            <path d="M18.5 2.5a2.121 2.121 0 0 1 3 3L12 15l-4 1 1-4 9.5-9.5z"/>
                        </svg>
                    </button>
                    <button class="btn-icon btn-delete" onclick="deleteStudent('${s.studentId}')" title="Delete">
                        <svg xmlns="http://www.w3.org/2000/svg" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
                            <polyline points="3 6 5 6 21 6"/>
                            <path d="M19 6v14a2 2 0 0 1-2 2H7a2 2 0 0 1-2-2V6m3 0V4a2 2 0 0 1 2-2h4a2 2 0 0 1 2 2v2"/>
                        </svg>
                    </button>
                </div>
            </td>
        </tr>
    `).join('');
}

async function editStudent(studentId) {
    const student = await API.getStudent(studentId);
    if (!student) return;

    editMode = true;
    document.getElementById('modalTitle').textContent = 'Edit Student';
    document.getElementById('submitBtn').textContent = 'Update Student';
    document.getElementById('studentId').value = student.studentId;
    document.getElementById('studentId').disabled = true;
    document.getElementById('firstName').value = student.firstName;
    document.getElementById('lastName').value = student.lastName;
    document.getElementById('email').value = student.email;
    document.getElementById('department').value = student.department;
    document.getElementById('semester').value = student.semester;
    document.getElementById('phone').value = student.phone || '';
    openModal('studentModal');
}

async function deleteStudent(studentId) {
    if (!confirm(`Are you sure you want to delete student ${studentId}?`)) return;

    const result = await API.deleteStudent(studentId);
    if (result && result.success) {
        showToast(result.message);
        loadStudents();
    } else {
        showToast(result ? result.message : 'Delete failed', 'error');
    }
}
