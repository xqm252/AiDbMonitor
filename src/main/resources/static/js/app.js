const { createApp } = Vue;

createApp({
    data() {
        return {
            /* 页面导航 */
            current: 'dashboard',
            pages: [
                { id: 'dashboard', label: '📊 总览' },
                { id: 'database',   label: '🗄️ 数据库' },
                { id: 'ai',         label: '🤖 AI工作台' },
                { id: 'tasks',      label: '⏰ 定时任务' },
                { id: 'docs',       label: '📚 文档' },
            ],

            /* 登录 */
            showLogin: false,
            user: null,
            loginForm: { username: '', password: '' },
            loginErr: '',

            /* ------ 看板数据 ------ */
            dash: { recordCount: 0, alertCount: 0, taskCount: 0, autoTaskCount: 0, recentRecords: [], recentTasks: [] },

            /* ------ 数据库监控 ------ */
            records: [],
            alertFilter: '',
            recordDetail: null,
            relatedAiTask: null,

            /* ------ AI工作台 ------ */
            aiForm: { taskType: 'SQL_OPTIMIZE', modelName: 'claude-fable-5', promptContent: '' },
            aiLoading: false,
            aiResult: null,
            aiHistory: [],

            /* ------ 定时任务 ------ */
            autoTasks: [],
            showTaskForm: false,
            editingTask: null,
            taskForm: { taskName: '', taskGroup: 'DEFAULT', taskType: 'DB_INSPECT', cronExpr: '', jobClass: 'com.itxqm.aidbmonitor.job.DbInspectJob', paramsJson: '', description: '' },

            /* ------ 文档 ------ */
            docTasks: [],
        }
    },

    methods: {
        /* ---- 页面切换 ---- */
        switchPage(id) {
            this.current = id;
            if (id === 'dashboard') this.loadDashboard();
            else if (id === 'database') this.loadRecords();
            else if (id === 'ai') this.loadAiHistory();
            else if (id === 'tasks') this.loadAutoTasks();
            else if (id === 'docs') this.loadDocs();
        },

        /* ---- 工具 ---- */
        fmt(s) { if (!s) return '-'; return new Date(s).toLocaleString('zh-CN', { hour12: false }); },
        alertClass(l) { return l === 'CRITICAL' ? 'text-red' : l === 'WARN' ? 'text-orange' : 'text-green'; },
        statusClass(s) { return s === 'SUCCESS' ? 'text-green' : s === 'FAIL' ? 'text-red' : 'text-orange'; },

        /* ---- API 请求封装 ---- */
        api(path, opts) {
            opts = opts || {};
            return fetch(path, {
                method: opts.method || 'GET',
                headers: { 'Content-Type': 'application/json', ...(opts.headers || {}) },
                body: opts.body ? JSON.stringify(opts.body) : undefined
            }).then(r => r.json());
        },

        /* ==================== 登录 ==================== */
        doLogin() {
            this.loginErr = '';
            const form = new FormData();
            form.append('username', this.loginForm.username);
            form.append('password', this.loginForm.password);
            fetch('/api/auth/login', { method: 'POST', body: form })
                .then(r => r.json())
                .then(res => {
                    if (res.code === 200) { this.user = res.data; this.showLogin = false; }
                    else this.loginErr = res.message;
                });
        },

        /* ==================== 看板 ==================== */
        loadDashboard() {
            Promise.all([
                this.api('/api/monitor/recent?limit=5'),
                this.api('/api/monitor/alerts?level=CRITICAL'),
                this.api('/api/ai-task/recent?limit=5'),
                this.api('/api/auto-task'),
            ]).then(([records, alerts, tasks, autoTasks]) => {
                this.dash.recentRecords = records.data || [];
                this.dash.recordCount = (records.data || []).length;
                this.dash.alertCount = (alerts.data || []).length;
                this.dash.recentTasks = tasks.data || [];
                this.dash.taskCount = (tasks.data || []).length;
                this.dash.autoTaskCount = (autoTasks.data || []).length;
            });
        },

        /* ==================== 数据库监控 ==================== */
        loadRecords() {
            let url = '/api/monitor/recent?limit=50';
            if (this.alertFilter) url = '/api/monitor/alerts?level=' + this.alertFilter;
            this.api(url).then(res => { this.records = res.data || []; });
        },
        showRecordDetail(r) {
            this.recordDetail = r;
            this.relatedAiTask = null;
            // 查询关联的 AI 分析任务
            if (r.alertLevel === 'WARN' || r.alertLevel === 'CRITICAL') {
                this.api('/api/ai-task/recent?limit=50').then(res => {
                    const tasks = res.data || [];
                    this.relatedAiTask = tasks.find(t => t.sourceRefId === r.id) || null;
                });
            }
        },

        /* ==================== AI 工作台 ==================== */
        submitAiTask() {
            if (!this.aiForm.promptContent.trim()) return alert('请输入分析内容');
            this.aiLoading = true;
            this.api('/api/ai-task', { method: 'POST', body: {
                taskType: this.aiForm.taskType,
                promptContent: this.aiForm.promptContent,
                modelName: this.aiForm.modelName,
            }}).then(res => {
                this.aiLoading = false;
                if (res.code === 200) {
                    this.aiResult = res.data;
                    this.loadAiHistory();
                } else {
                    this.aiResult = { status: 'FAIL', responseContent: res.message, executionMs: 0 };
                }
            }).catch(e => {
                this.aiLoading = false;
                this.aiResult = { status: 'FAIL', responseContent: '请求失败: ' + e.message, executionMs: 0 };
            });
        },
        loadAiHistory() {
            this.api('/api/ai-task/recent?limit=30').then(res => { this.aiHistory = res.data || []; });
        },
        viewAiResult(t) {
            this.api('/api/ai-task/' + t.id).then(res => {
                this.aiResult = res.data || res;
            });
        },

        /* ==================== 定时任务 ==================== */
        loadAutoTasks() {
            this.api('/api/auto-task').then(res => { this.autoTasks = res.data || []; });
        },
        editTask(t) {
            this.editingTask = t;
            this.taskForm = { ...t };
            this.showTaskForm = true;
        },
        saveTask() {
            const url = this.editingTask ? '/api/auto-task/' + this.editingTask.id : '/api/auto-task';
            const method = this.editingTask ? 'PUT' : 'POST';
            this.api(url, { method, body: this.taskForm }).then(res => {
                if (res.code === 200) { this.showTaskForm = false; this.loadAutoTasks(); }
                else alert(res.message);
            });
        },
        triggerTask(t) {
            if (!confirm('确认立即执行「' + t.taskName + '」？')) return;
            this.api('/api/auto-task/' + t.id + '/trigger', { method: 'POST' }).then(() => {
                alert('已触发，稍后查看监控记录');
                this.loadAutoTasks();
            });
        },
        toggleTask(t) {
            const action = t.status === 'ENABLED' ? 'disable' : 'enable';
            this.api('/api/auto-task/' + t.id + '/' + action, { method: 'PUT' }).then(() => this.loadAutoTasks());
        },
        deleteTask(t) {
            if (!confirm('确认删除「' + t.taskName + '」？')) return;
            this.api('/api/auto-task/' + t.id, { method: 'DELETE' }).then(res => {
                if (res.code === 200) this.loadAutoTasks();
                else alert(res.message);
            });
        },

        /* ==================== 文档 ==================== */
        loadDocs() {
            this.api('/api/ai-task/type/DOC_GENERATE').then(res => {
                this.docTasks = (res.data || []).filter(t => t.status === 'SUCCESS');
            });
        },
    },

    mounted() {
        this.loadDashboard();
    }
}).mount('#app');
