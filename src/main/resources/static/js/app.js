/**
 * To-Do List Application - Frontend JavaScript
 * Sử dụng Fetch API để gọi RESTful Backend
 */

// ==========================================
// Configuration
// ==========================================
const API_BASE_URL = '/api';
let currentFilter = 'all';
let currentCategoryFilter = null;
let categories = [];
let searchTimeout = null;
let isDashboardVisible = false;

// ==========================================
// Token Management
// ==========================================

/**
 * Lưu token và username vào localStorage
 */
function saveAuth(token, username) {
    localStorage.setItem('token', token);
    localStorage.setItem('username', username);
}

/**
 * Lấy token từ localStorage
 */
function getToken() {
    return localStorage.getItem('token');
}

/**
 * Lấy username từ localStorage
 */
function getUsername() {
    return localStorage.getItem('username');
}

/**
 * Xóa thông tin xác thực
 */
function clearAuth() {
    localStorage.removeItem('token');
    localStorage.removeItem('username');
}

/**
 * Kiểm tra đã đăng nhập chưa
 */
function isAuthenticated() {
    return getToken() !== null;
}

// ==========================================
// API Helpers
// ==========================================

/**
 * Gửi request với Authorization header
 */
async function apiRequest(endpoint, options = {}) {
    const token = getToken();

    const defaultHeaders = {
        'Content-Type': 'application/json',
    };

    if (token) {
        defaultHeaders['Authorization'] = `Bearer ${token}`;
    }

    const config = {
        ...options,
        headers: {
            ...defaultHeaders,
            ...options.headers,
        },
    };

    try {
        const response = await fetch(`${API_BASE_URL}${endpoint}`, config);

        // Nếu token hết hạn hoặc không hợp lệ
        if (response.status === 401 || response.status === 403) {
            clearAuth();
            showAuthContainer();
            showToast('Phiên đăng nhập hết hạn. Vui lòng đăng nhập lại.', 'error');
            return null;
        }

        return response;
    } catch (error) {
        console.error('API Error:', error);
        showToast('Lỗi kết nối server!', 'error');
        return null;
    }
}

// ==========================================
// UI Navigation
// ==========================================

/**
 * Hiển thị form đăng nhập
 */
function showLogin() {
    document.getElementById('login-form').classList.add('active');
    document.getElementById('register-form').classList.remove('active');
    clearAuthForms();
}

/**
 * Hiển thị form đăng ký
 */
function showRegister() {
    document.getElementById('login-form').classList.remove('active');
    document.getElementById('register-form').classList.add('active');
    clearAuthForms();
}

/**
 * Xóa nội dung các form auth
 */
function clearAuthForms() {
    document.getElementById('login-username').value = '';
    document.getElementById('login-password').value = '';
    document.getElementById('register-username').value = '';
    document.getElementById('register-password').value = '';
    document.getElementById('register-confirm').value = '';
}

/**
 * Hiển thị Auth Container
 */
function showAuthContainer() {
    document.getElementById('auth-container').classList.remove('hidden');
    document.getElementById('todo-container').classList.add('hidden');
    showLogin();
}

/**
 * Hiển thị Todo Container
 */
function showTodoContainer() {
    document.getElementById('auth-container').classList.add('hidden');
    document.getElementById('todo-container').classList.remove('hidden');
    document.getElementById('welcome-text').textContent = `Xin chào, ${getUsername()}!`;
    loadCategories();
    loadTodos();
}

// ==========================================
// Authentication Handlers
// ==========================================

/**
 * Xử lý đăng ký
 */
async function handleRegister(event) {
    event.preventDefault();

    const username = document.getElementById('register-username').value.trim();
    const password = document.getElementById('register-password').value;
    const confirm = document.getElementById('register-confirm').value;

    // Validate
    if (password !== confirm) {
        showToast('Mật khẩu xác nhận không khớp!', 'error');
        return;
    }

    if (password.length < 6) {
        showToast('Mật khẩu phải có ít nhất 6 ký tự!', 'error');
        return;
    }

    try {
        const response = await fetch(`${API_BASE_URL}/auth/register`, {
            method: 'POST',
            headers: {
                'Content-Type': 'application/json',
            },
            body: JSON.stringify({ username, password }),
        });

        const data = await response.json();

        if (response.ok) {
            saveAuth(data.token, data.username);
            showToast('Đăng ký thành công!', 'success');
            showTodoContainer();
        } else {
            const errorMsg = data.message || data.username || 'Đăng ký thất bại!';
            showToast(errorMsg, 'error');
        }
    } catch (error) {
        console.error('Register error:', error);
        showToast('Lỗi kết nối server!', 'error');
    }
}

/**
 * Xử lý đăng nhập
 */
async function handleLogin(event) {
    event.preventDefault();

    const username = document.getElementById('login-username').value.trim();
    const password = document.getElementById('login-password').value;

    try {
        const response = await fetch(`${API_BASE_URL}/auth/login`, {
            method: 'POST',
            headers: {
                'Content-Type': 'application/json',
            },
            body: JSON.stringify({ username, password }),
        });

        const data = await response.json();

        if (response.ok) {
            saveAuth(data.token, data.username);
            showToast('Đăng nhập thành công!', 'success');
            showTodoContainer();
        } else {
            showToast(data.message || 'Đăng nhập thất bại!', 'error');
        }
    } catch (error) {
        console.error('Login error:', error);
        showToast('Lỗi kết nối server!', 'error');
    }
}

/**
 * Xử lý đăng xuất
 */
function handleLogout() {
    clearAuth();
    showToast('Đăng xuất thành công!', 'info');
    showAuthContainer();
}

// ==========================================
// Todo CRUD Operations
// ==========================================

/**
 * Tải danh sách todos
 */
async function loadTodos() {
    showLoading(true);

    let url = `/todos?filter=${currentFilter}`;
    if (currentCategoryFilter) {
        url = `/todos?categoryId=${currentCategoryFilter}`;
    }

    const response = await apiRequest(url);

    if (response && response.ok) {
        const todos = await response.json();
        renderTodos(todos);
    }

    showLoading(false);
}

/**
 * Thêm todo mới
 */
async function handleAddTodo(event) {
    event.preventDefault();

    const input = document.getElementById('todo-input');
    const title = input.value.trim();
    const priority = document.getElementById('todo-priority').value;
    const dueDate = document.getElementById('todo-due-date').value;
    const categoryId = document.getElementById('todo-category').value;

    if (!title) {
        showToast('Vui lòng nhập tiêu đề công việc!', 'error');
        return;
    }

    const todoData = {
        title,
        priority,
        dueDate: dueDate || null,
        categoryId: categoryId ? parseInt(categoryId) : null
    };

    const response = await apiRequest('/todos', {
        method: 'POST',
        body: JSON.stringify(todoData),
    });

    if (response && response.ok) {
        input.value = '';
        document.getElementById('todo-due-date').value = '';
        showToast('Thêm công việc thành công!', 'success');
        loadTodos();
    } else if (response) {
        const data = await response.json();
        showToast(data.message || 'Không thể thêm công việc!', 'error');
    }
}

/**
 * Đánh dấu hoàn thành/chưa hoàn thành
 */
async function toggleComplete(id) {
    const response = await apiRequest(`/todos/${id}/complete`, {
        method: 'PATCH',
    });

    if (response && response.ok) {
        loadTodos();
    } else {
        showToast('Không thể cập nhật trạng thái!', 'error');
    }
}

/**
 * Mở modal chỉnh sửa
 */
function openEditModal(id, title, description, priority, dueDate, categoryId) {
    document.getElementById('edit-todo-id').value = id;
    document.getElementById('edit-todo-title').value = title;
    document.getElementById('edit-todo-description').value = description || '';
    document.getElementById('edit-todo-priority').value = priority || 'MEDIUM';
    document.getElementById('edit-todo-due-date').value = dueDate || '';
    document.getElementById('edit-todo-category').value = categoryId || '';
    document.getElementById('edit-modal').classList.remove('hidden');
    document.getElementById('edit-todo-title').focus();

    // Update category select in edit modal
    updateCategorySelect('edit-todo-category');
}

/**
 * Đóng modal chỉnh sửa
 */
function closeEditModal() {
    document.getElementById('edit-modal').classList.add('hidden');
    document.getElementById('edit-todo-id').value = '';
    document.getElementById('edit-todo-title').value = '';
    document.getElementById('edit-todo-description').value = '';
}

/**
 * Cập nhật todo
 */
async function handleUpdateTodo(event) {
    event.preventDefault();

    const id = document.getElementById('edit-todo-id').value;
    const title = document.getElementById('edit-todo-title').value.trim();
    const description = document.getElementById('edit-todo-description').value.trim();
    const priority = document.getElementById('edit-todo-priority').value;
    const dueDate = document.getElementById('edit-todo-due-date').value;
    const categoryId = document.getElementById('edit-todo-category').value;

    if (!title) {
        showToast('Tiêu đề không được để trống!', 'error');
        return;
    }

    const todoData = {
        title,
        description: description || null,
        priority,
        dueDate: dueDate || null,
        categoryId: categoryId ? parseInt(categoryId) : null
    };

    const response = await apiRequest(`/todos/${id}`, {
        method: 'PUT',
        body: JSON.stringify(todoData),
    });

    if (response && response.ok) {
        closeEditModal();
        showToast('Cập nhật thành công!', 'success');
        loadTodos();
    } else {
        showToast('Không thể cập nhật!', 'error');
    }
}

/**
 * Xóa todo
 */
async function deleteTodo(id) {
    if (!confirm('Bạn có chắc muốn xóa công việc này?')) {
        return;
    }

    const response = await apiRequest(`/todos/${id}`, {
        method: 'DELETE',
    });

    if (response && response.ok) {
        showToast('Xóa thành công!', 'success');
        loadTodos();
    } else {
        showToast('Không thể xóa!', 'error');
    }
}

// ==========================================
// Filter
// ==========================================

/**
 * Đặt filter hiện tại
 */
function setFilter(filter) {
    currentFilter = filter;
    currentCategoryFilter = null;

    // Update active button
    document.querySelectorAll('.filter-btn').forEach(btn => {
        btn.classList.remove('active');
        if (btn.dataset.filter === filter) {
            btn.classList.add('active');
        }
    });

    // Remove active from category filters
    document.querySelectorAll('.category-tag').forEach(tag => {
        tag.classList.remove('active');
    });

    loadTodos();
}

// ==========================================
// Rendering
// ==========================================

/**
 * Render danh sách todos
 */
function renderTodos(todos) {
    const todoList = document.getElementById('todo-list');
    const emptyState = document.getElementById('empty-state');
    const todoCount = document.getElementById('todo-count');

    // Update count
    const activeCount = todos.filter(t => !t.completed).length;
    const overdueCount = todos.filter(t => t.overdue).length;
    let countText = `${todos.length} công việc (${activeCount} chưa hoàn thành)`;
    if (overdueCount > 0) {
        countText += ` - ⚠️ ${overdueCount} quá hạn`;
    }
    todoCount.textContent = countText;

    // Show/hide empty state
    if (todos.length === 0) {
        todoList.innerHTML = '';
        emptyState.classList.remove('hidden');
        return;
    }

    emptyState.classList.add('hidden');

    // Render todos
    todoList.innerHTML = todos.map(todo => {
        const priorityClass = `priority-${todo.priority?.toLowerCase() || 'medium'}`;
        const priorityIcon = getPriorityIcon(todo.priority);
        const dueDateHtml = todo.dueDate ? `<span class="todo-due-date ${todo.overdue ? 'overdue' : ''}">${formatDate(todo.dueDate)}</span>` : '';
        const categoryHtml = todo.category ? `<span class="todo-category-tag" style="background-color: ${todo.category.color}20; color: ${todo.category.color}">${todo.category.icon} ${todo.category.name}</span>` : '';
        const descriptionHtml = todo.description ? `<p class="todo-description">${escapeHtml(todo.description)}</p>` : '';

        return `
        <li class="todo-item ${todo.completed ? 'completed' : ''} ${todo.overdue ? 'overdue-item' : ''} ${priorityClass}" data-id="${todo.id}">
            <div class="todo-checkbox" onclick="toggleComplete(${todo.id})"></div>
            <div class="todo-content">
                <div class="todo-header-row">
                    <span class="todo-title">${escapeHtml(todo.title)}</span>
                    <span class="todo-priority-badge ${priorityClass}">${priorityIcon}</span>
                </div>
                ${descriptionHtml}
                <div class="todo-meta">
                    ${dueDateHtml}
                    ${categoryHtml}
                </div>
            </div>
            <div class="todo-actions">
                <button class="todo-action-btn edit" onclick="openEditModal(${todo.id}, '${escapeHtml(todo.title).replace(/'/g, "\\'")}', '${escapeHtml(todo.description || '').replace(/'/g, "\\'")}', '${todo.priority}', '${todo.dueDate || ''}', '${todo.category?.id || ''}')">
                    ✏️
                </button>
                <button class="todo-action-btn delete" onclick="deleteTodo(${todo.id})">
                    🗑️
                </button>
            </div>
        </li>
    `}).join('');
}

/**
 * Lấy icon theo priority
 */
function getPriorityIcon(priority) {
    switch (priority) {
        case 'HIGH': return '🔴';
        case 'LOW': return '🟢';
        default: return '🟡';
    }
}

/**
 * Format ngày
 */
function formatDate(dateStr) {
    if (!dateStr) return '';
    const date = new Date(dateStr);
    const today = new Date();
    const tomorrow = new Date(today);
    tomorrow.setDate(tomorrow.getDate() + 1);

    if (date.toDateString() === today.toDateString()) {
        return '📅 Hôm nay';
    } else if (date.toDateString() === tomorrow.toDateString()) {
        return '📅 Ngày mai';
    }

    return `📅 ${date.toLocaleDateString('vi-VN')}`;
}

/**
 * Escape HTML để tránh XSS
 */
function escapeHtml(text) {
    const div = document.createElement('div');
    div.textContent = text;
    return div.innerHTML;
}

/**
 * Hiển thị/ẩn loading
 */
function showLoading(show) {
    const loading = document.getElementById('loading');
    const todoList = document.getElementById('todo-list');
    const emptyState = document.getElementById('empty-state');

    if (show) {
        loading.classList.remove('hidden');
        todoList.classList.add('hidden');
        emptyState.classList.add('hidden');
    } else {
        loading.classList.add('hidden');
        todoList.classList.remove('hidden');
    }
}

// ==========================================
// Toast Notification
// ==========================================

/**
 * Hiển thị toast notification
 */
function showToast(message, type = 'info') {
    const toast = document.getElementById('toast');
    toast.textContent = message;
    toast.className = `toast ${type} show`;

    setTimeout(() => {
        toast.classList.remove('show');
    }, 3000);
}

// ==========================================
// Category Management
// ==========================================

/**
 * Tải danh sách categories
 */
async function loadCategories() {
    const response = await apiRequest('/categories');

    if (response && response.ok) {
        categories = await response.json();
        renderCategoryFilter();
        updateCategorySelect('todo-category');
        updateCategorySelect('edit-todo-category');
    }
}

/**
 * Render category filter tags
 */
function renderCategoryFilter() {
    const container = document.getElementById('category-filter');
    if (categories.length === 0) {
        container.innerHTML = '';
        return;
    }

    container.innerHTML = categories.map(cat => `
        <span class="category-tag ${currentCategoryFilter === cat.id ? 'active' : ''}" 
              style="--cat-color: ${cat.color}" 
              onclick="filterByCategory(${cat.id})">
            ${cat.icon} ${cat.name}
        </span>
    `).join('');
}

/**
 * Cập nhật dropdown chọn category
 */
function updateCategorySelect(selectId) {
    const select = document.getElementById(selectId);
    if (!select) return;

    const currentValue = select.value;
    select.innerHTML = '<option value="">📁 Không có danh mục</option>' +
        categories.map(cat => `<option value="${cat.id}">${cat.icon} ${cat.name}</option>`).join('');
    select.value = currentValue;
}

/**
 * Lọc todo theo category
 */
function filterByCategory(categoryId) {
    if (currentCategoryFilter === categoryId) {
        currentCategoryFilter = null;
    } else {
        currentCategoryFilter = categoryId;
    }

    // Update active states
    document.querySelectorAll('.filter-btn').forEach(btn => btn.classList.remove('active'));
    document.querySelectorAll('.category-tag').forEach(tag => {
        tag.classList.toggle('active', parseInt(tag.onclick.toString().match(/\d+/)?.[0]) === currentCategoryFilter);
    });

    loadTodos();
}

/**
 * Mở modal quản lý category
 */
function openCategoryModal() {
    document.getElementById('category-modal').classList.remove('hidden');
    renderCategoryList();
}

/**
 * Đóng modal quản lý category
 */
function closeCategoryModal() {
    document.getElementById('category-modal').classList.add('hidden');
}

/**
 * Render danh sách categories trong modal
 */
function renderCategoryList() {
    const list = document.getElementById('category-list');
    if (categories.length === 0) {
        list.innerHTML = '<li class="empty-category">Chưa có danh mục nào</li>';
        return;
    }

    list.innerHTML = categories.map(cat => `
        <li class="category-item">
            <span class="category-icon" style="background-color: ${cat.color}">${cat.icon}</span>
            <span class="category-name">${escapeHtml(cat.name)}</span>
            <span class="category-count">${cat.todoCount} công việc</span>
            <button class="btn-icon delete" onclick="deleteCategory(${cat.id})">🗑️</button>
        </li>
    `).join('');
}

/**
 * Thêm category mới
 */
async function handleAddCategory(event) {
    event.preventDefault();

    const name = document.getElementById('category-name').value.trim();
    const color = document.getElementById('category-color').value;
    const icon = document.getElementById('category-icon').value;

    if (!name) {
        showToast('Vui lòng nhập tên danh mục!', 'error');
        return;
    }

    const response = await apiRequest('/categories', {
        method: 'POST',
        body: JSON.stringify({ name, color, icon })
    });

    if (response && response.ok) {
        document.getElementById('category-name').value = '';
        showToast('Thêm danh mục thành công!', 'success');
        await loadCategories();
        renderCategoryList();
    } else if (response) {
        const data = await response.json();
        showToast(data.message || 'Không thể thêm danh mục!', 'error');
    }
}

/**
 * Xóa category
 */
async function deleteCategory(id) {
    if (!confirm('Bạn có chắc muốn xóa danh mục này?')) {
        return;
    }

    const response = await apiRequest(`/categories/${id}`, {
        method: 'DELETE'
    });

    if (response && response.ok) {
        showToast('Xóa danh mục thành công!', 'success');
        if (currentCategoryFilter === id) {
            currentCategoryFilter = null;
        }
        await loadCategories();
        renderCategoryList();
        loadTodos();
    } else {
        showToast('Không thể xóa danh mục!', 'error');
    }
}

// ==========================================
// Search
// ==========================================

/**
 * Xử lý tìm kiếm
 */
function handleSearch(event) {
    clearTimeout(searchTimeout);

    const keyword = event.target.value.trim();

    if (keyword === '') {
        loadTodos();
        return;
    }

    // Debounce search
    searchTimeout = setTimeout(async () => {
        const response = await apiRequest(`/todos?search=${encodeURIComponent(keyword)}`);

        if (response && response.ok) {
            const todos = await response.json();
            renderTodos(todos);
        }
    }, 300);
}

// ==========================================
// Dashboard / Statistics
// ==========================================

/**
 * Toggle hiển thị Dashboard
 */
function toggleDashboard() {
    isDashboardVisible = !isDashboardVisible;
    const dashboardSection = document.getElementById('dashboard-section');
    const todoMainSection = document.getElementById('todo-main-section');

    if (isDashboardVisible) {
        dashboardSection.classList.remove('hidden');
        todoMainSection.classList.add('hidden');
        loadStatistics();
    } else {
        dashboardSection.classList.add('hidden');
        todoMainSection.classList.remove('hidden');
    }
}

/**
 * Tải thống kê từ API
 */
async function loadStatistics() {
    const response = await apiRequest('/statistics');

    if (response && response.ok) {
        const stats = await response.json();
        renderStatistics(stats);
    } else {
        showToast('Không thể tải thống kê!', 'error');
    }
}

/**
 * Render thống kê lên Dashboard
 */
function renderStatistics(stats) {
    // Overview stats
    document.getElementById('stat-total').textContent = stats.totalTodos || 0;
    document.getElementById('stat-completed').textContent = stats.completedTodos || 0;
    document.getElementById('stat-active').textContent = stats.activeTodos || 0;
    document.getElementById('stat-overdue').textContent = stats.overdueTodos || 0;

    // Completion rate
    const completionRate = stats.completionRate || 0;
    document.getElementById('stat-completion-rate').textContent = `${completionRate}%`;

    // Update circle progress
    const circle = document.getElementById('completion-circle');
    if (circle) {
        const circumference = 283; // 2 * PI * 45
        const offset = circumference - (completionRate / 100) * circumference;
        circle.style.strokeDashoffset = offset;
    }

    // Streak
    document.getElementById('stat-current-streak').textContent = stats.currentStreak || 0;
    document.getElementById('stat-longest-streak').textContent = stats.longestStreak || 0;

    // Today stats
    document.getElementById('stat-today-created').textContent = stats.todayCreated || 0;
    document.getElementById('stat-today-completed').textContent = stats.todayCompleted || 0;
    document.getElementById('stat-today-total').textContent = stats.todayTotal || 0;

    // Daily chart
    renderDailyChart(stats.dailyStats || []);

    // Priority stats
    renderPriorityStats(stats.todosByPriority || {}, stats.completedByPriority || {});

    // Category stats
    renderCategoryStats(stats.todosByCategory || []);

    // Weekly stats
    if (stats.weeklyStats) {
        document.getElementById('stat-week-range').textContent =
            `${stats.weeklyStats.weekStart} - ${stats.weeklyStats.weekEnd}`;
        document.getElementById('stat-week-created').textContent = stats.weeklyStats.totalCreated || 0;
        document.getElementById('stat-week-completed').textContent = stats.weeklyStats.totalCompleted || 0;
        document.getElementById('stat-week-avg').textContent = stats.weeklyStats.avgPerDay || 0;
    }

    // Monthly stats
    if (stats.monthlyStats) {
        document.getElementById('stat-month-name').textContent = stats.monthlyStats.monthName || '';
        document.getElementById('stat-month-created').textContent = stats.monthlyStats.totalCreated || 0;
        document.getElementById('stat-month-completed').textContent = stats.monthlyStats.totalCompleted || 0;
        document.getElementById('stat-month-rate').textContent = `${stats.monthlyStats.completionRate || 0}%`;
    }
}

/**
 * Render biểu đồ 7 ngày gần đây
 */
function renderDailyChart(dailyStats) {
    const container = document.getElementById('daily-chart');
    if (!container || dailyStats.length === 0) {
        if (container) {
            container.innerHTML = '<div class="empty-stats">Chưa có dữ liệu</div>';
        }
        return;
    }

    // Find max value for scaling
    const maxValue = Math.max(
        ...dailyStats.map(d => Math.max(d.created || 0, d.completed || 0)),
        1
    );

    const barsHtml = dailyStats.map(day => {
        const createdHeight = ((day.created || 0) / maxValue) * 130;
        const completedHeight = ((day.completed || 0) / maxValue) * 130;

        return `
            <div class="chart-bar-group">
                <div class="chart-bars">
                    <div class="chart-bar created" style="height: ${createdHeight}px" title="Tạo: ${day.created || 0}"></div>
                    <div class="chart-bar completed" style="height: ${completedHeight}px" title="Xong: ${day.completed || 0}"></div>
                </div>
                <span class="chart-day">${day.dayOfWeek}</span>
            </div>
        `;
    }).join('');

    container.innerHTML = barsHtml + `
        <div class="chart-legend">
            <div class="legend-item">
                <span class="legend-color created"></span>
                <span>Tạo mới</span>
            </div>
            <div class="legend-item">
                <span class="legend-color completed"></span>
                <span>Hoàn thành</span>
            </div>
        </div>
    `;
}

/**
 * Render thống kê theo Priority
 */
function renderPriorityStats(todosByPriority, completedByPriority) {
    const container = document.getElementById('priority-stats');
    if (!container) return;

    const priorities = [
        { key: 'HIGH', name: 'Cao', icon: '🔴', class: 'high' },
        { key: 'MEDIUM', name: 'Trung bình', icon: '🟡', class: 'medium' },
        { key: 'LOW', name: 'Thấp', icon: '🟢', class: 'low' }
    ];

    const total = Object.values(todosByPriority).reduce((a, b) => a + b, 0) || 1;

    container.innerHTML = priorities.map(p => {
        const count = todosByPriority[p.key] || 0;
        const completed = completedByPriority[p.key] || 0;
        const percentage = (count / total) * 100;

        return `
            <div class="priority-item">
                <span class="priority-icon">${p.icon}</span>
                <div class="priority-info">
                    <div class="priority-name">${p.name}</div>
                    <div class="priority-bar-container">
                        <div class="priority-bar ${p.class}" style="width: ${percentage}%"></div>
                    </div>
                </div>
                <span class="priority-count">${completed}/${count}</span>
            </div>
        `;
    }).join('');
}

/**
 * Render thống kê theo Category
 */
function renderCategoryStats(categoryStats) {
    const container = document.getElementById('category-stats');
    if (!container) return;

    if (categoryStats.length === 0) {
        container.innerHTML = '<div class="empty-stats">Chưa có danh mục nào</div>';
        return;
    }

    container.innerHTML = categoryStats.map(cat => `
        <div class="category-stat-item">
            <div class="category-stat-icon" style="background-color: ${cat.categoryColor}20">
                ${cat.categoryName?.charAt(0) || '📁'}
            </div>
            <div class="category-stat-info">
                <div class="category-stat-name">${escapeHtml(cat.categoryName || 'Không tên')}</div>
                <div class="category-stat-detail">${cat.completedCount}/${cat.totalCount} hoàn thành</div>
            </div>
            <span class="category-stat-rate">${cat.completionRate || 0}%</span>
        </div>
    `).join('');
}

// ==========================================
// Event Listeners
// ==========================================

// Đóng modal khi click bên ngoài
document.getElementById('edit-modal').addEventListener('click', function(e) {
    if (e.target === this) {
        closeEditModal();
    }
});

document.getElementById('category-modal').addEventListener('click', function(e) {
    if (e.target === this) {
        closeCategoryModal();
    }
});

// Đóng modal bằng phím Escape
document.addEventListener('keydown', function(e) {
    if (e.key === 'Escape') {
        closeEditModal();
        closeCategoryModal();
    }
});

// ==========================================
// Initialize App
// ==========================================

/**
 * Khởi tạo ứng dụng khi trang load
 */
function initApp() {
    if (isAuthenticated()) {
        showTodoContainer();
    } else {
        showAuthContainer();
    }
}

// Chạy khi DOM loaded
document.addEventListener('DOMContentLoaded', initApp);

