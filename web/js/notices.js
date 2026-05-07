document.addEventListener('DOMContentLoaded', () => {
    checkAuth();
    loadNotices();

    document.getElementById('addNoticeBtn').addEventListener('click', () => {
        document.getElementById('noticeModalTitle').textContent = 'Post New Notice';
        document.getElementById('noticeSubmitBtn').textContent = 'Post Notice';
        document.getElementById('noticeForm').reset();
        document.getElementById('noticeId').value = '';
        openModal('noticeModal');
    });

    document.getElementById('noticeForm').addEventListener('submit', async (e) => {
        e.preventDefault();
        const id = document.getElementById('noticeId').value;
        const notice = {
            title: document.getElementById('noticeTitle').value,
            content: document.getElementById('noticeContent').value,
            category: document.getElementById('noticeCategory').value,
            postedBy: localStorage.getItem('adminName') || 'Admin'
        };

        let result;
        if (id) {
            notice.id = id;
            result = await API.updateNotice(notice);
        } else {
            result = await API.addNotice(notice);
        }

        if (result && result.success) {
            showToast(result.message);
            closeModal('noticeModal');
            loadNotices();
        } else {
            showToast(result ? result.message : 'Operation failed', 'error');
        }
    });
});

async function loadNotices() {
    try {
        const notices = await API.getNotices();
        renderNotices(notices);
    } catch (err) {
        showToast('Failed to load notices', 'error');
    }
}

function renderNotices(notices) {
    const grid = document.getElementById('noticesGrid');
    if (!notices || notices.length === 0) {
        grid.innerHTML = '<p class="empty-state">No notices posted yet. Click "Post Notice" to create one.</p>';
        return;
    }

    grid.innerHTML = notices.map(n => `
        <div class="notice-card">
            <div class="notice-card-header">
                <h4>${escapeHtml(n.title)}</h4>
                <span class="notice-category category-${n.category.toLowerCase()}">${n.category}</span>
            </div>
            <div class="notice-card-body">
                ${escapeHtml(n.content)}
            </div>
            <div class="notice-card-footer">
                <span class="notice-meta">Posted by ${escapeHtml(n.postedBy)} on ${formatDate(n.postedAt)}</span>
                <div class="notice-actions">
                    <button class="btn-icon btn-edit" onclick="editNotice(${n.id}, '${escapeAttr(n.title)}', '${escapeAttr(n.content)}', '${n.category}')" title="Edit">
                        <svg xmlns="http://www.w3.org/2000/svg" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
                            <path d="M11 4H4a2 2 0 0 0-2 2v14a2 2 0 0 0 2 2h14a2 2 0 0 0 2-2v-7"/>
                            <path d="M18.5 2.5a2.121 2.121 0 0 1 3 3L12 15l-4 1 1-4 9.5-9.5z"/>
                        </svg>
                    </button>
                    <button class="btn-icon btn-delete" onclick="deleteNotice(${n.id})" title="Delete">
                        <svg xmlns="http://www.w3.org/2000/svg" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
                            <polyline points="3 6 5 6 21 6"/>
                            <path d="M19 6v14a2 2 0 0 1-2 2H7a2 2 0 0 1-2-2V6m3 0V4a2 2 0 0 1 2-2h4a2 2 0 0 1 2 2v2"/>
                        </svg>
                    </button>
                </div>
            </div>
        </div>
    `).join('');
}

function editNotice(id, title, content, category) {
    document.getElementById('noticeModalTitle').textContent = 'Edit Notice';
    document.getElementById('noticeSubmitBtn').textContent = 'Update Notice';
    document.getElementById('noticeId').value = id;
    document.getElementById('noticeTitle').value = title;
    document.getElementById('noticeContent').value = content;
    document.getElementById('noticeCategory').value = category;
    openModal('noticeModal');
}

async function deleteNotice(id) {
    if (!confirm('Delete this notice?')) return;

    const result = await API.deleteNotice(id);
    if (result && result.success) {
        showToast(result.message);
        loadNotices();
    } else {
        showToast(result ? result.message : 'Delete failed', 'error');
    }
}

function formatDate(dateStr) {
    if (!dateStr) return '';
    const d = new Date(dateStr);
    return d.toLocaleDateString('en-US', { year: 'numeric', month: 'short', day: 'numeric' });
}

function escapeHtml(text) {
    if (!text) return '';
    const div = document.createElement('div');
    div.textContent = text;
    return div.innerHTML;
}

function escapeAttr(text) {
    if (!text) return '';
    return text.replace(/'/g, "\\'").replace(/"/g, '\\"').replace(/\n/g, '\\n');
}
