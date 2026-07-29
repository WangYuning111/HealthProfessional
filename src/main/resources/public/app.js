/**
 * Health Professional Web UI Controller
 * Pure JavaScript, no external dependencies.
 */
(function () {
    const state = {
        doctors: [],
        appointments: []
    };

    const pageTitles = {
        dashboard: '概览面板',
        doctors: '医生管理',
        appointments: '预约管理',
        reports: '数据报表',
        system: '系统工具'
    };

    const api = {
        get: async (path) => fetch(path).then(handle),
        post: async (path, body) => fetch(path, {
            method: 'POST',
            headers: { 'Content-Type': 'application/json' },
            body: JSON.stringify(body)
        }).then(handle),
        put: async (path, body) => fetch(path, {
            method: 'PUT',
            headers: { 'Content-Type': 'application/json' },
            body: JSON.stringify(body || {})
        }).then(handle),
        delete: async (path) => fetch(path, { method: 'DELETE' }).then(handle)
    };

    async function handle(response) {
        const data = await response.json().catch(() => ({}));
        if (!response.ok || !data.success) {
            throw new Error(data.message || `HTTP ${response.status}`);
        }
        return data.data;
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
        return d.toLocaleString('zh-CN', { year: 'numeric', month: '2-digit', day: '2-digit', hour: '2-digit', minute: '2-digit' });
    }

    function formatDate(iso) {
        if (!iso) return '-';
        const d = new Date(iso);
        if (isNaN(d)) return iso;
        return d.toLocaleDateString('zh-CN');
    }

    function statusBadge(status) {
        const s = (status || '').toLowerCase();
        const map = { scheduled: '已预约', completed: '已完成', cancelled: '已取消', no_show: '爽约' };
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
                : '<tr class="empty"><td colspan="4">暂无预约数据</td></tr>';

            const specialtyMap = {};
            doctors.forEach(d => { specialtyMap[d.specialty] = (specialtyMap[d.specialty] || 0) + 1; });
            const specTbody = document.querySelector('#dashboard-specialty-table tbody');
            specTbody.innerHTML = Object.keys(specialtyMap).length
                ? Object.entries(specialtyMap).map(([k, v]) => `<tr><td>${k}</td><td>${v}</td></tr>`).join('')
                : '<tr class="empty"><td colspan="2">暂无医生数据</td></tr>';
        } catch (e) {
            console.error(e);
            toast('加载概览数据失败', 'error');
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
                                <button class="btn btn-danger btn-sm" data-delete-doctor="${d.id}">删除</button>
                            </div>
                        </td>
                    </tr>
                `).join('')
                : '<tr class="empty"><td colspan="7">暂无医生数据</td></tr>';

            tbody.querySelectorAll('[data-delete-doctor]').forEach(btn => {
                btn.addEventListener('click', () => deleteDoctor(btn.dataset.deleteDoctor));
            });
        } catch (e) {
            console.error(e);
            toast('加载医生数据失败', 'error');
        }
    }

    async function deleteDoctor(id) {
        if (!confirm('确定要删除该医生吗？')) return;
        try {
            await api.delete(`/api/doctors/${id}`);
            toast('医生已删除');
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
                                ${a.status === 'SCHEDULED' ? `<button class="btn btn-primary btn-sm" data-complete="${a.id}">完成</button>` : ''}
                                ${a.status === 'SCHEDULED' ? `<button class="btn btn-danger btn-sm" data-cancel="${a.id}">取消</button>` : ''}
                                <button class="btn btn-danger btn-sm" data-delete-appointment="${a.id}">删除</button>
                            </div>
                        </td>
                    </tr>
                `; }).join('')
                : '<tr class="empty"><td colspan="8">暂无预约数据</td></tr>';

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
            toast('加载预约数据失败', 'error');
        }
    }

    function updateAppointmentSelect() {
        const select = document.getElementById('appointment-doctor-select');
        select.innerHTML = '<option value="">请选择医生</option>' + state.doctors
            .map(d => `<option value="${d.id}">${d.name} - ${d.specialty}</option>`)
            .join('');
    }

    async function cancelAppointment(id) {
        if (!confirm('确定要取消该预约吗？')) return;
        try {
            await api.put(`/api/appointments/${id}/cancel`);
            toast('预约已取消');
            loadAppointments();
        } catch (e) {
            toast(e.message, 'error');
        }
    }

    async function completeAppointment(id) {
        try {
            await api.put(`/api/appointments/${id}/complete`);
            toast('预约已标记完成');
            loadAppointments();
        } catch (e) {
            toast(e.message, 'error');
        }
    }

    async function deleteAppointment(id) {
        if (!confirm('确定要删除该预约吗？')) return;
        try {
            await api.delete(`/api/appointments/${id}`);
            toast('预约已删除');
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
                : '<tr class="empty"><td colspan="3">无数据</td></tr>';

            const aTbody = document.querySelector('#report-appointments-table tbody');
            const statusMap = { SCHEDULED: '已预约', COMPLETED: '已完成', CANCELLED: '已取消', NO_SHOW: '爽约' };
            aTbody.innerHTML = appointments.length
                ? appointments.map(r => `<tr><td>${statusMap[r.status] || r.status}</td><td>${r.count}</td></tr>`).join('')
                : '<tr class="empty"><td colspan="2">无数据</td></tr>';

            const wTbody = document.querySelector('#report-workload-table tbody');
            wTbody.innerHTML = workload.length
                ? workload.map(r => `<tr><td>${r.name}</td><td>${r.workload}</td></tr>`).join('')
                : '<tr class="empty"><td colspan="2">无数据</td></tr>';
        } catch (e) {
            console.error(e);
            toast('加载报表失败', 'error');
        }
    }

    async function loadSystem() {
        try {
            const health = await api.get('/api/health');
            document.getElementById('health-status').textContent = health.status === 'UP' ? '运行中' : '异常';
            document.getElementById('health-doctors').textContent = health.doctors;
            document.getElementById('health-appointments').textContent = health.appointments;

            const backups = await api.get('/api/backups');
            const list = document.getElementById('backup-list');
            list.innerHTML = backups.length
                ? backups.map(b => `
                    <li>
                        <span>${b}</span>
                        <button class="btn btn-sm" data-restore="${b}">恢复</button>
                    </li>
                `).join('')
                : '<li><span class="text-muted">暂无备份</span></li>';

            list.querySelectorAll('[data-restore]').forEach(btn => {
                btn.addEventListener('click', () => restoreBackup(btn.dataset.restore));
            });
        } catch (e) {
            console.error(e);
            toast('加载系统状态失败', 'error');
        }
    }

    async function restoreBackup(name) {
        if (!confirm(`确定要恢复到备份 ${name} 吗？当前数据将被覆盖。`)) return;
        try {
            await api.post('/api/restore', { name });
            toast('备份已恢复');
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
                toast('医生已添加');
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
                toast('预约已创建');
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
                    <label>家庭医生</label>
                    <select name="familyDoctor">
                        <option value="true">是</option>
                        <option value="false">否</option>
                    </select>
                `;
            } else {
                group.innerHTML = `
                    <label>执业证书编号</label>
                    <input type="text" name="boardCertificationNumber" placeholder="请输入编号">
                `;
            }
        });
    }

    function setupSystemActions() {
        document.getElementById('btn-backup').addEventListener('click', async () => {
            try {
                await api.post('/api/backup');
                toast('备份已创建');
                loadSystem();
            } catch (e) {
                toast(e.message, 'error');
            }
        });

        document.getElementById('btn-export-doctors').addEventListener('click', async () => {
            try {
                await api.post('/api/export/doctors');
                toast('医生数据已导出');
            } catch (e) {
                toast(e.message, 'error');
            }
        });

        document.getElementById('btn-export-appointments').addEventListener('click', async () => {
            try {
                await api.post('/api/export/appointments');
                toast('预约数据已导出');
            } catch (e) {
                toast(e.message, 'error');
            }
        });
    }

    function updateTime() {
        const now = new Date();
        document.getElementById('current-time').textContent = now.toLocaleString('zh-CN', {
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

        setupModals();
        setupSystemActions();
        showPage('dashboard');
        updateTime();
        setInterval(updateTime, 1000);
    });
})();
