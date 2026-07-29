/**
 * Health Professional Web UI Controller
 * Pure JavaScript, no external dependencies.
 */
(function () {
    const TOKEN_KEY = 'hp_token';
    const USER_KEY = 'hp_user';

    const state = {
        doctors: [],
        appointments: []
    };

    const pageTitles = {
        dashboard: 'Dashboard',
        doctors: 'Doctors',
        appointments: 'Appointments',
        reports: 'Reports',
        system: 'System'
    };

    function getToken() {
        return localStorage.getItem(TOKEN_KEY);
    }

    function authHeaders() {
        const token = getToken();
        return token ? { 'Authorization': `Bearer ${token}` } : {};
    }

    const api = {
        get: async (path) => fetch(path, { headers: authHeaders() }).then(handle),
        post: async (path, body) => fetch(path, {
            method: 'POST',
            headers: { 'Content-Type': 'application/json', ...authHeaders() },
            body: JSON.stringify(body)
        }).then(handle),
        put: async (path, body) => fetch(path, {
            method: 'PUT',
            headers: { 'Content-Type': 'application/json', ...authHeaders() },
            body: JSON.stringify(body || {})
        }).then(handle),
        delete: async (path) => fetch(path, { method: 'DELETE', headers: authHeaders() }).then(handle)
    };

    async function handle(response) {
        const data = await response.json().catch(() => ({}));
        if (response.status === 401) {
            logout();
            throw new Error('Session expired. Please login again.');
        }
        if (!response.ok || !data.success) {
            throw new Error(data.message || `HTTP ${response.status}`);
        }
        return data.data;
    }

    function loginView(show) {
        document.getElementById('login-view').style.display = show ? 'flex' : 'none';
        document.getElementById('app-shell').style.display = show ? 'none' : 'flex';
    }

    async function tryAutoLogin() {
        const token = getToken();
        if (!token) {
            loginView(true);
            return;
        }
        try {
            const me = await api.get('/api/auth/me');
            document.getElementById('user-info').textContent = me.username;
            loginView(false);
            initApp();
        } catch (e) {
            loginView(true);
        }
    }

    function setupLogin() {
        document.getElementById('form-login').addEventListener('submit', async (e) => {
            e.preventDefault();
            const fd = new FormData(e.target);
            try {
                const data = await api.post('/api/auth/login', {
                    username: fd.get('username'),
                    password: fd.get('password')
                });
                localStorage.setItem(TOKEN_KEY, data.token);
                localStorage.setItem(USER_KEY, data.username);
                document.getElementById('user-info').textContent = data.username;
                loginView(false);
                e.target.reset();
                initApp();
            } catch (err) {
                toast(err.message || 'Login failed', 'error');
            }
        });

        document.getElementById('btn-logout').addEventListener('click', logout);
    }

    function logout() {
        localStorage.removeItem(TOKEN_KEY);
        localStorage.removeItem(USER_KEY);
        document.getElementById('user-info').textContent = '';
        loginView(true);
    }

    function initApp() {
        showPage('dashboard');
        updateTime();
        if (!window.__timeInterval) {
            window.__timeInterval = setInterval(updateTime, 1000);
        }
    }

    function toast(message, type = 'success') {
        const el = document.getElementById('toast');
        el.textContent = message;
        el.className = `toast ${type} show`;
        setTimeout(() => el.classList.remove('show'), 3000);
    }

    function showPage(name) {
        document.querySelectorAll('.page').forEach(p => p.classList.remove('active'));
        document.querySelectorAll('.nav-link').forEach(n => n.classList.remove('active'));
        document.getElementById(`page-${name}`).classList.add('active');
        document.querySelector(`.nav-link[data-page="${name}"]`).classList.add('active');
        document.getElementById('page-title').textContent = pageTitles[name];

        if (name === 'dashboard') loadDashboard();
        if (name === 'doctors') loadDoctors();
        if (name === 'appointments') loadAppointments();
        if (name === 'reports') loadReports();
        if (name === 'system') loadSystem();
    }

    function formatDateTime(iso) {
        if (!iso) return '-';
        const d = new Date(iso);
        if (isNaN(d)) return iso;
        return d.toLocaleString('en-US', { year: 'numeric', month: '2-digit', day: '2-digit', hour: '2-digit', minute: '2-digit' });
    }

    function formatDate(iso) {
        if (!iso) return '-';
        const d = new Date(iso);
        if (isNaN(d)) return iso;
        return d.toLocaleDateString('en-US');
    }

    function statusBadge(status) {
        const s = (status || '').toLowerCase();
        const map = { scheduled: 'Scheduled', booked: 'Scheduled', cancelled: 'Cancelled', completed: 'Completed', no_show: 'No Show' };
        return `<span class="status-badge ${s}">${map[s] || status}</span>`;
    }

    async function loadDashboard() {
        try {
            const [doctors, appointments] = await Promise.all([
                api.get('/api/doctors'),
                api.get('/api/appointments')
            ]);
            state.doctors = doctors;
            state.appointments = appointments;

            document.getElementById('stat-doctors').textContent = doctors.length;
            document.getElementById('stat-appointments').textContent = appointments.length;

            const today = new Date().toISOString().slice(0, 10);
            const todayCount = appointments.filter(a => a.appointmentTime && a.appointmentTime.startsWith(today)).length;
            const pendingCount = appointments.filter(a => a.status === 'SCHEDULED').length;
            document.getElementById('stat-today').textContent = todayCount;
            document.getElementById('stat-pending').textContent = pendingCount;

            const recent = [...appointments]
                .sort((a, b) => new Date(b.appointmentTime) - new Date(a.appointmentTime))
                .slice(0, 6);

            const aptTbody = document.querySelector('#dashboard-appointments-table tbody');
            aptTbody.innerHTML = recent.length
                ? recent.map(a => `<tr><td>${a.patientName}</td><td>${a.selectedDoctor ? a.selectedDoctor.name : '-'}</td><td>${formatDateTime(a.appointmentTime)}</td><td>${statusBadge(a.status)}</td></tr>`).join('')
                : '<tr class="empty"><td colspan="4">No appointments</td></tr>';

            const specialtyMap = {};
            doctors.forEach(d => { specialtyMap[d.specialty] = (specialtyMap[d.specialty] || 0) + 1; });
            const specTbody = document.querySelector('#dashboard-specialty-table tbody');
            specTbody.innerHTML = Object.keys(specialtyMap).length
                ? Object.entries(specialtyMap).map(([k, v]) => `<tr><td>${k}</td><td>${v}</td></tr>`).join('')
                : '<tr class="empty"><td colspan="2">No doctors</td></tr>';
        } catch (e) {
            console.error(e);
            toast('Failed to load dashboard', 'error');
        }
    }

    async function loadDoctors() {
        try {
            state.doctors = await api.get('/api/doctors');
            const tbody = document.querySelector('#doctors-table tbody');
            tbody.innerHTML = state.doctors.length
                ? state.doctors.map(d => `
                    <tr>
                        <td>${d.id}</td>
                        <td>${d.name}</td>
                        <td>${d.department}</td>
                        <td>${d.specialty}</td>
                        <td>${d.type}</td>
                        <td>${d.extra}</td>
                        <td>
                            <div class="actions">
                                <button class="btn btn-danger btn-sm" data-delete-doctor="${d.id}">Delete</button>
                            </div>
                        </td>
                    </tr>
                `).join('')
                : '<tr class="empty"><td colspan="7">No doctors</td></tr>';

            tbody.querySelectorAll('[data-delete-doctor]').forEach(btn => {
                btn.addEventListener('click', () => deleteDoctor(btn.dataset.deleteDoctor));
            });
        } catch (e) {
            console.error(e);
            toast('Failed to load doctors', 'error');
        }
    }

    async function deleteDoctor(id) {
        if (!confirm('Are you sure you want to delete this doctor?')) return;
        try {
            await api.delete(`/api/doctors/${id}`);
            toast('Doctor deleted');
            loadDoctors();
        } catch (e) {
            toast(e.message, 'error');
        }
    }

    async function loadAppointments() {
        try {
            const [appointments, doctors] = await Promise.all([
                api.get('/api/appointments'),
                api.get('/api/doctors')
            ]);
            state.appointments = appointments;
            state.doctors = doctors;
            updateAppointmentSelect();

            const tbody = document.querySelector('#appointments-table tbody');
            tbody.innerHTML = appointments.length
                ? appointments.map(a => {
                    const doctorName = a.selectedDoctor ? a.selectedDoctor.name : '-';
                    return `
                    <tr>
                        <td>${a.id}</td>
                        <td>${a.patientName}</td>
                        <td>${a.patientPhone}</td>
                        <td>${doctorName}</td>
                        <td>${formatDateTime(a.appointmentTime)}</td>
                        <td>${statusBadge(a.status)}</td>
                        <td>${a.notes || '-'}</td>
                        <td>
                            <div class="actions">
                                ${a.status === 'SCHEDULED' ? `<button class="btn btn-primary btn-sm" data-complete="${a.id}">Complete</button>` : ''}
                                ${a.status === 'SCHEDULED' ? `<button class="btn btn-danger btn-sm" data-cancel="${a.id}">Cancel</button>` : ''}
                                <button class="btn btn-danger btn-sm" data-delete-appointment="${a.id}">Delete</button>
                            </div>
                        </td>
                    </tr>
                `; }).join('')
                : '<tr class="empty"><td colspan="8">No appointments</td></tr>';

            tbody.querySelectorAll('[data-complete]').forEach(btn => {
                btn.addEventListener('click', () => completeAppointment(btn.dataset.complete));
            });
            tbody.querySelectorAll('[data-cancel]').forEach(btn => {
                btn.addEventListener('click', () => cancelAppointment(btn.dataset.cancel));
            });
            tbody.querySelectorAll('[data-delete-appointment]').forEach(btn => {
                btn.addEventListener('click', () => deleteAppointment(btn.dataset.deleteAppointment));
            });
        } catch (e) {
            console.error(e);
            toast('Failed to load appointments', 'error');
        }
    }

    function updateAppointmentSelect() {
        const select = document.getElementById('appointment-doctor-select');
        select.innerHTML = '<option value="">Select a doctor</option>' + state.doctors
            .map(d => `<option value="${d.id}">${d.name} - ${d.specialty}</option>`)
            .join('');
    }

    async function cancelAppointment(id) {
        if (!confirm('Are you sure you want to cancel this appointment?')) return;
        try {
            await api.put(`/api/appointments/${id}/cancel`);
            toast('Appointment cancelled');
            loadAppointments();
        } catch (e) {
            toast(e.message, 'error');
        }
    }

    async function completeAppointment(id) {
        try {
            await api.put(`/api/appointments/${id}/complete`);
            toast('Appointment completed');
            loadAppointments();
        } catch (e) {
            toast(e.message, 'error');
        }
    }

    async function deleteAppointment(id) {
        if (!confirm('Are you sure you want to delete this appointment?')) return;
        try {
            await api.delete(`/api/appointments/${id}`);
            toast('Appointment deleted');
            loadAppointments();
        } catch (e) {
            toast(e.message, 'error');
        }
    }

    async function loadReports() {
        try {
            const [doctors, appointments, workload] = await Promise.all([
                api.get('/api/reports/doctors'),
                api.get('/api/reports/appointments'),
                api.get('/api/reports/workload')
            ]);

            const dTbody = document.querySelector('#report-doctors-table tbody');
            dTbody.innerHTML = doctors.length
                ? doctors.map(r => `<tr><td>${r.name}</td><td>${r.department}</td><td>${r.appointmentCount}</td></tr>`).join('')
                : '<tr class="empty"><td colspan="3">No data</td></tr>';

            const aTbody = document.querySelector('#report-appointments-table tbody');
            const statusMap = { SCHEDULED: 'Scheduled', COMPLETED: 'Completed', CANCELLED: 'Cancelled', NO_SHOW: 'No Show' };
            aTbody.innerHTML = appointments.length
                ? appointments.map(r => `<tr><td>${statusMap[r.status] || r.status}</td><td>${r.count}</td></tr>`).join('')
                : '<tr class="empty"><td colspan="2">No data</td></tr>';

            const wTbody = document.querySelector('#report-workload-table tbody');
            wTbody.innerHTML = workload.length
                ? workload.map(r => `<tr><td>${r.name}</td><td>${r.workload}</td></tr>`).join('')
                : '<tr class="empty"><td colspan="2">No data</td></tr>';
        } catch (e) {
            console.error(e);
            toast('Failed to load reports', 'error');
        }
    }

    async function loadSystem() {
        try {
            const health = await api.get('/api/health');
            document.getElementById('health-status').textContent = health.status === 'UP' ? 'Running' : 'Error';
            document.getElementById('health-doctors').textContent = health.doctors;
            document.getElementById('health-appointments').textContent = health.appointments;

            const backups = await api.get('/api/backups');
            const list = document.getElementById('backup-list');
            list.innerHTML = backups.length
                ? backups.map(b => `
                    <li>
                        <span>${b}</span>
                        <button class="btn btn-sm" data-restore="${b}">Restore</button>
                    </li>
                `).join('')
                : '<li><span class="text-muted">No backups</span></li>';

            list.querySelectorAll('[data-restore]').forEach(btn => {
                btn.addEventListener('click', () => restoreBackup(btn.dataset.restore));
            });
        } catch (e) {
            console.error(e);
            toast('Failed to load system status', 'error');
        }
    }

    async function restoreBackup(name) {
        if (!confirm(`Restore backup ${name}? Current data will be overwritten.`)) return;
        try {
            await api.post('/api/restore', { name });
            toast('Backup restored');
            loadSystem();
            loadDashboard();
        } catch (e) {
            toast(e.message, 'error');
        }
    }

    function setupModals() {
        document.querySelectorAll('[data-close]').forEach(el => {
            el.addEventListener('click', () => el.closest('.modal').classList.remove('active'));
        });

        document.getElementById('btn-add-doctor').addEventListener('click', () => {
            document.getElementById('modal-doctor').classList.add('active');
        });

        document.getElementById('btn-add-appointment').addEventListener('click', () => {
            updateAppointmentSelect();
            document.getElementById('modal-appointment').classList.add('active');
        });

        document.getElementById('form-doctor').addEventListener('submit', async (e) => {
            e.preventDefault();
            const fd = new FormData(e.target);
            const body = {
                name: fd.get('name').trim(),
                department: fd.get('department').trim(),
                specialty: fd.get('specialty').trim(),
                type: fd.get('type')
            };
            if (body.type === 'GP') {
                body.familyDoctor = fd.get('familyDoctor') === 'true';
            } else {
                body.boardCertificationNumber = fd.get('boardCertificationNumber') || 'N/A';
            }
            try {
                await api.post('/api/doctors', body);
                e.target.reset();
                document.getElementById('modal-doctor').classList.remove('active');
                toast('Doctor added');
                if (document.getElementById('page-doctors').classList.contains('active')) loadDoctors();
                else loadDashboard();
            } catch (err) {
                toast(err.message, 'error');
            }
        });

        document.getElementById('form-appointment').addEventListener('submit', async (e) => {
            e.preventDefault();
            const fd = new FormData(e.target);
            const body = {
                patientName: fd.get('patientName').trim(),
                patientPhone: fd.get('patientPhone').trim(),
                appointmentTime: fd.get('appointmentTime'),
                doctorId: parseInt(fd.get('doctorId'), 10),
                notes: fd.get('notes') || ''
            };
            try {
                await api.post('/api/appointments', body);
                e.target.reset();
                document.getElementById('modal-appointment').classList.remove('active');
                toast('Appointment created');
                if (document.getElementById('page-appointments').classList.contains('active')) loadAppointments();
                else loadDashboard();
            } catch (err) {
                toast(err.message, 'error');
            }
        });

        document.querySelector('select[name="type"]').addEventListener('change', (e) => {
            const group = document.getElementById('doctor-extra-group');
            if (e.target.value === 'GP') {
                group.innerHTML = `
                    <label>Family Doctor</label>
                    <select name="familyDoctor">
                        <option value="true">Yes</option>
                        <option value="false">No</option>
                    </select>
                `;
            } else {
                group.innerHTML = `
                    <label>Board Certification No.</label>
                    <input type="text" name="boardCertificationNumber" placeholder="Enter certification number">
                `;
            }
        });
    }

    function setupSystemActions() {
        document.getElementById('btn-backup').addEventListener('click', async () => {
            try {
                await api.post('/api/backup');
                toast('Backup created');
                loadSystem();
            } catch (e) {
                toast(e.message, 'error');
            }
        });

        document.getElementById('btn-export-doctors').addEventListener('click', async () => {
            try {
                await api.post('/api/export/doctors');
                toast('Doctors exported');
            } catch (e) {
                toast(e.message, 'error');
            }
        });

        document.getElementById('btn-export-appointments').addEventListener('click', async () => {
            try {
                await api.post('/api/export/appointments');
                toast('Appointments exported');
            } catch (e) {
                toast(e.message, 'error');
            }
        });
    }

    function updateTime() {
        const now = new Date();
        document.getElementById('current-time').textContent = now.toLocaleString('en-US', {
            year: 'numeric', month: '2-digit', day: '2-digit',
            hour: '2-digit', minute: '2-digit', second: '2-digit'
        });
    }

    document.addEventListener('DOMContentLoaded', () => {
        document.querySelectorAll('.nav-link').forEach(link => {
            link.addEventListener('click', (e) => {
                e.preventDefault();
                showPage(link.dataset.page);
            });
        });

        setupLogin();
        setupModals();
        setupSystemActions();
        tryAutoLogin();
    });
})();