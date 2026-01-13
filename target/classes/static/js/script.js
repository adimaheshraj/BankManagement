// Global variables
let token = localStorage.getItem('token');
let role = localStorage.getItem('role');

// DOM Content Loaded
document.addEventListener('DOMContentLoaded', function() {
    // Check if user is logged in
    if (token && role) {
        // Redirect based on role
        if (role === 'CUSTOMER') {
            if (window.location.pathname === '/' || window.location.pathname === '/login/user') {
                window.location.href = '/dashboard';
            }
        } else if (role === 'ADMIN') {
            if (window.location.pathname === '/' || window.location.pathname === '/login/admin') {
                window.location.href = '/admin/dashboard';
            }
        }
    }

    // Login forms
    const loginForm = document.getElementById('loginForm');
    if (loginForm) {
        loginForm.addEventListener('submit', handleLogin);
    }

    // Register form
    const registerForm = document.getElementById('registerForm');
    if (registerForm) {
        registerForm.addEventListener('submit', handleRegister);
    }

    // Transfer form
    const transferForm = document.getElementById('transferForm');
    if (transferForm) {
        transferForm.addEventListener('submit', handleTransfer);
    }

    // Deposit form
    const depositForm = document.getElementById('depositForm');
    if (depositForm) {
        depositForm.addEventListener('submit', handleDeposit);
    }

    // Add funds form
    const addFundsForm = document.getElementById('addFundsForm');
    if (addFundsForm) {
        addFundsForm.addEventListener('submit', handleAddFunds);
    }

    // Loan form
    const loanForm = document.getElementById('loanForm');
    if (loanForm) {
        loanForm.addEventListener('submit', handleLoan);
    }

    // Logout link handlers (intercept server-side /logout anchors)
    const logoutLinks = document.querySelectorAll('a[href="/logout"]');
    logoutLinks.forEach(link => {
        link.addEventListener('click', (ev) => {
            ev.preventDefault();
            logout();
        });
    });

    // Load data for dashboards
    if (window.location.pathname === '/dashboard') {
        loadDashboard();
    } else if (window.location.pathname === '/admin/dashboard') {
        loadAdminDashboard();
    } else if (window.location.pathname === '/admin/users') {
        loadUsers();
    } else if (window.location.pathname === '/admin/transactions') {
        loadTransactions();
    } else if (window.location.pathname === '/admin/deposits') {
        loadDeposits();
    } else if (window.location.pathname === '/admin/loans') {
        loadLoans();
    } else if (window.location.pathname === '/deposits') {
        loadUserDeposits();
        loadBalance();
    } else if (window.location.pathname === '/loans') {
        loadUserLoans();
    }
});

// UI helpers: toast, spinner, message
function showToast(message, type = 'info') {
    let container = document.getElementById('toastContainer');
    if (!container) {
        container = document.createElement('div');
        container.id = 'toastContainer';
        document.body.appendChild(container);
    }
    const toast = document.createElement('div');
    toast.className = 'toast ' + type;
    toast.textContent = message;
    container.appendChild(toast);
    setTimeout(() => { toast.classList.add('visible'); }, 10);
    setTimeout(() => { toast.classList.remove('visible'); setTimeout(() => toast.remove(), 300); }, 4000);
}

function setMessage(msg, type = 'info') {
    const el = document.getElementById('message');
    if (el) el.textContent = msg;
    showToast(msg, type);
    if (el) {
        setTimeout(() => {
            if (el.textContent === msg) el.textContent = '';
        }, 4000);
    }
}

function showSpinner() {
    if (document.getElementById('globalSpinner')) return;
    const s = document.createElement('div');
    s.id = 'globalSpinner';
    s.innerHTML = '<div class="spinner"></div>';
    document.body.appendChild(s);
}

function hideSpinner() {
    const s = document.getElementById('globalSpinner');
    if (s) s.remove();
}



// Handle login
async function handleLogin(e) {
    e.preventDefault();
    const email = document.getElementById('email').value;
    const password = document.getElementById('password').value;

    try {
        const response = await fetch('/api/auth/login', {
            method: 'POST',
            headers: {
                'Content-Type': 'application/json'
            },
            body: JSON.stringify({ email, password })
        });

        const data = await response.json();
        if (response.ok) {
            token = data.token;
            role = data.role;
            localStorage.setItem('token', token);
            localStorage.setItem('role', role);
            if (role === 'CUSTOMER') {
                window.location.href = '/dashboard';
            } else {
                window.location.href = '/admin/dashboard';
            }
        } else {
            setMessage(data.error || 'Login failed', 'error');
        }
    } catch (error) {
        setMessage('An error occurred', 'error');
    }
}

// Handle register
async function handleRegister(e) {
    e.preventDefault();
    const name = document.getElementById('name').value;
    const email = document.getElementById('email').value;
    const password = document.getElementById('password').value;

    try {
        const response = await fetch('/api/auth/register', {
            method: 'POST',
            headers: {
                'Content-Type': 'application/json'
            },
            body: JSON.stringify({ name, email, password })
        });

        const data = await response.json();
        if (response.ok) {
            setMessage('Registration successful. Please login.', 'success');
        } else {
            setMessage(data.error || 'Registration failed', 'error');
        }
    } catch (error) {
        setMessage('An error occurred', 'error');
    }
}

// Handle transfer
async function handleTransfer(e) {
    e.preventDefault();
    const receiverAccountId = document.getElementById('receiverAccountId').value;
    const amount = parseFloat(document.getElementById('amount').value);

    try {
        const response = await fetch('/api/user/transfer', {
            method: 'POST',
            headers: {
                'Content-Type': 'application/json',
                'Authorization': `Bearer ${token}`
            },
            body: JSON.stringify({ receiverAccountId, amount })
        });

        const data = await response.json();
        if (response.ok) {
            setMessage('Transfer successful', 'success');
            loadDashboard();
        } else {
            setMessage(data.error || 'Transfer failed', 'error');
        }
    } catch (error) {
        setMessage('An error occurred', 'error');
    }
}

// Handle deposit
async function handleDeposit(e) {
    e.preventDefault();
    const amount = parseFloat(document.getElementById('amount').value);
    const duration = parseInt(document.getElementById('duration').value);
    const nominee = document.getElementById('nominee').value;
    // First, query server for current balance to avoid race conditions
    try {
        if (token) {
            const dashResp = await fetch('/api/user/dashboard', {
                headers: { 'Authorization': `Bearer ${token}` }
            });
            if (dashResp.ok) {
                const dashData = await dashResp.json();
                const serverBalance = Number(dashData.user?.balance ?? 0);
                if (amount > serverBalance) {
                    setMessage(`Insufficient balance. Your current balance is ${serverBalance}`, 'error');
                    return;
                }
            }
        }
    } catch (e) {
        console.warn('Could not fetch server balance before deposit:', e);
    }

    // Client-side balance guard: if the page shows a balance, prevent creating a deposit larger than it
    try {
        const balanceEl = document.getElementById('balance');
        if (balanceEl) {
            // remove non-numeric characters (currency symbols) then parse
            const raw = balanceEl.textContent || balanceEl.innerText;
            const currentBalance = parseFloat((raw || '').replace(/[^0-9.-]+/g, '')) || 0;
            if (amount > currentBalance) {
                setMessage(`Insufficient balance. Your current balance is ${currentBalance}`, 'error');
                return;
            }
        }
    } catch (e) {
        console.warn('Could not determine balance on page before deposit:', e);
    }

    try {
        if (!token) {
            setMessage('You must be logged in to create a deposit', 'error');
            return;
        }

        const response = await fetch('/api/user/deposit', {
            method: 'POST',
            headers: {
                'Content-Type': 'application/json',
                'Authorization': `Bearer ${token}`
            },
            body: JSON.stringify({ amount, duration, nominee })
        });
        let data;
        try {
            data = await response.json();
        } catch (parseErr) {
            const text = await response.text();
            console.error('Non-JSON response from deposit:', text);
            setMessage('Deposit failed: ' + (text || response.statusText), 'error');
            return;
        }

        if (response.ok) {
            setMessage('Deposit created successfully', 'success');
            loadUserDeposits();
        } else {
            console.error('Deposit error response:', data);
            setMessage(data.error || 'Deposit failed', 'error');
        }
    } catch (error) {
        setMessage('An error occurred', 'error');
    }
}

// Handle add funds (top-up)
async function handleAddFunds(e) {
    e.preventDefault();
    const amount = parseFloat(document.getElementById('addAmount').value);
    if (!token) { setMessage('You must be logged in to add funds', 'error'); return; }
    try {
        const response = await fetch('/api/user/add-funds', {
            method: 'POST',
            headers: {
                'Content-Type': 'application/json',
                'Authorization': `Bearer ${token}`
            },
            body: JSON.stringify({ amount })
        });
        const data = await response.json();
        if (response.ok) {
            setMessage('Funds added successfully', 'success');
            loadBalance();
            loadUserDeposits();
        } else {
            console.error('Add funds error response:', data);
            setMessage(data.error || 'Add funds failed', 'error');
        }
    } catch (err) {
        console.error('Error adding funds:', err);
        setMessage('An error occurred', 'error');
    }
}

// Handle loan
async function handleLoan(e) {
    e.preventDefault();
    const loanType = document.getElementById('loanType').value;
    const amount = parseFloat(document.getElementById('amount').value);
    const duration = parseInt(document.getElementById('duration').value);
    const nominee = document.getElementById('nominee').value;

    try {
        const response = await fetch('/api/user/loan', {
            method: 'POST',
            headers: {
                'Content-Type': 'application/json',
                'Authorization': `Bearer ${token}`
            },
            body: JSON.stringify({ loanType, amount, duration, nominee })
        });

        const data = await response.json();
        if (response.ok) {
            setMessage('Loan application submitted', 'success');
            loadUserLoans();
        } else {
            setMessage(data.error || 'Loan application failed', 'error');
        }
    } catch (error) {
        setMessage('An error occurred', 'error');
    }
}

// Load dashboard
async function loadDashboard() {
    try {
        const response = await fetch('/api/user/dashboard', {
            headers: {
                'Authorization': `Bearer ${token}`
            }
        });

        const data = await response.json();
        if (response.ok) {
            document.getElementById('balance').textContent = data.user.balance;
            document.getElementById('accountId').textContent = data.user.accountId;
            // Load transactions
            const transactionsDiv = document.getElementById('transactions');
            transactionsDiv.innerHTML = '';
            data.transactions.forEach(transaction => {
                const div = document.createElement('div');
                div.textContent = `${transaction.type}: ${transaction.amount} at ${transaction.timestamp}`;
                transactionsDiv.appendChild(div);
            });
        }
    } catch (error) {
        console.error('Error loading dashboard:', error);
    }
}

// Load admin dashboard
async function loadAdminDashboard() {
    try {
        const usersResponse = await fetch('/api/admin/users', {
            headers: {
                'Authorization': `Bearer ${token}`
            }
        });
        const users = await usersResponse.json();
        document.getElementById('totalUsers').textContent = users.length;

        const transactionsResponse = await fetch('/api/admin/transactions', {
            headers: {
                'Authorization': `Bearer ${token}`
            }
        });
        const transactions = await transactionsResponse.json();
        document.getElementById('totalTransactions').textContent = transactions.length;

        const depositsResponse = await fetch('/api/admin/deposits', {
            headers: {
                'Authorization': `Bearer ${token}`
            }
        });
        const deposits = await depositsResponse.json();
        document.getElementById('totalDeposits').textContent = deposits.length;

        const loansResponse = await fetch('/api/admin/loans', {
            headers: {
                'Authorization': `Bearer ${token}`
            }
        });
        const loans = await loansResponse.json();
        document.getElementById('totalLoans').textContent = loans.length;
    } catch (error) {
        console.error('Error loading admin dashboard:', error);
    }
}

// Load users
async function loadUsers() {
    try {
        const response = await fetch('/api/admin/users', {
            headers: {
                'Authorization': `Bearer ${token}`
            }
        });
        const users = await response.json();
        const tbody = document.getElementById('usersBody');
        tbody.innerHTML = '';
        users.forEach(user => {
            const row = tbody.insertRow();
            row.insertCell().textContent = user.name;
            row.insertCell().textContent = user.email;
            row.insertCell().textContent = user.accountId;
            row.insertCell().textContent = user.balance;
        });
    } catch (error) {
        console.error('Error loading users:', error);
    }
}

// Load transactions
async function loadTransactions() {
    try {
        const response = await fetch('/api/admin/transactions', {
            headers: {
                'Authorization': `Bearer ${token}`
            }
        });
        const transactions = await response.json();
        const tbody = document.getElementById('transactionsBody');
        tbody.innerHTML = '';
        transactions.forEach(transaction => {
            const row = tbody.insertRow();
            row.insertCell().textContent = transaction.senderAccountId;
            row.insertCell().textContent = transaction.receiverAccountId;
            row.insertCell().textContent = transaction.amount;
            row.insertCell().textContent = transaction.type;
            row.insertCell().textContent = transaction.timestamp;
        });
    } catch (error) {
        console.error('Error loading transactions:', error);
    }
}

// Load deposits
async function loadDeposits() {
    try {
        const response = await fetch('/api/admin/deposits', {
            headers: {
                'Authorization': `Bearer ${token}`
            }
        });
        const deposits = await response.json();
        const tbody = document.getElementById('depositsBody');
        tbody.innerHTML = '';
        deposits.forEach(deposit => {
            const row = tbody.insertRow();
            row.insertCell().textContent = deposit.userId;
            row.insertCell().textContent = deposit.amount;
            row.insertCell().textContent = deposit.duration;
            row.insertCell().textContent = deposit.status;
        });
    } catch (error) {
        console.error('Error loading deposits:', error);
    }
}

// Load loans
async function loadLoans() {
    try {
        const response = await fetch('/api/admin/loans', {
            headers: {
                'Authorization': `Bearer ${token}`
            }
        });
        const loans = await response.json();
        const tbody = document.getElementById('loansBody');
        tbody.innerHTML = '';
        loans.forEach(loan => {
            const row = tbody.insertRow();
            row.insertCell().textContent = loan.userId;
            row.insertCell().textContent = loan.loanType;
            row.insertCell().textContent = loan.amount;
            row.insertCell().textContent = loan.duration;
            row.insertCell().textContent = loan.status;
            const actionCell = row.insertCell();
            if (loan.status === 'PENDING') {
                const approveBtn = document.createElement('button');
                approveBtn.textContent = 'Approve';
                approveBtn.className = 'btn btn-primary';
                approveBtn.onclick = () => approveLoan(loan.id);
                actionCell.appendChild(approveBtn);
                const rejectBtn = document.createElement('button');
                rejectBtn.textContent = 'Reject';
                rejectBtn.className = 'btn btn-danger';
                rejectBtn.onclick = () => rejectLoan(loan.id);
                actionCell.appendChild(rejectBtn);
            }
        });
    } catch (error) {
        console.error('Error loading loans:', error);
    }
}

// Approve loan
async function approveLoan(loanId) {
    try {
        const response = await fetch(`/api/admin/loan/${loanId}/approve`, {
            method: 'POST',
            headers: {
                'Authorization': `Bearer ${token}`
            }
        });
        if (response.ok) {
            loadLoans();
        }
    } catch (error) {
        console.error('Error approving loan:', error);
    }
}

// Reject loan
async function rejectLoan(loanId) {
    try {
        const response = await fetch(`/api/admin/loan/${loanId}/reject`, {
            method: 'POST',
            headers: {
                'Authorization': `Bearer ${token}`
            }
        });
        if (response.ok) {
            loadLoans();
        }
    } catch (error) {
        console.error('Error rejecting loan:', error);
    }
}

// Load user deposits
async function loadUserDeposits() {
    try {
        const response = await fetch('/api/user/deposits', {
            headers: {
                'Authorization': `Bearer ${token}`
            }
        });
        const deposits = await response.json();
        const depositsDiv = document.getElementById('deposits');
        depositsDiv.innerHTML = '';
        deposits.forEach(deposit => {
            const div = document.createElement('div');
            div.textContent = `Amount: ${deposit.amount}, Duration: ${deposit.duration}, Status: ${deposit.status}`;
            depositsDiv.appendChild(div);
        });
    } catch (error) {
        console.error('Error loading user deposits:', error);
    }
}

// Load and display current user balance on pages like deposits
async function loadBalance() {
    try {
        if (!token) return;
        const resp = await fetch('/api/user/dashboard', {
            headers: { 'Authorization': `Bearer ${token}` }
        });
        if (!resp.ok) return;
        const data = await resp.json();
        const bal = Number(data.user?.balance ?? 0).toFixed(2);
        const el = document.getElementById('balance');
        if (el) el.textContent = bal;
    } catch (err) {
        console.error('Error loading balance:', err);
    }
}

// Load user loans
async function loadUserLoans() {
    try {
        const response = await fetch('/api/user/loans', {
            headers: {
                'Authorization': `Bearer ${token}`
            }
        });
        const loans = await response.json();
        const loansDiv = document.getElementById('loans');
        loansDiv.innerHTML = '';
        loans.forEach(loan => {
            const div = document.createElement('div');
            div.textContent = `Type: ${loan.loanType}, Amount: ${loan.amount}, Status: ${loan.status}`;
            loansDiv.appendChild(div);
        });
    } catch (error) {
        console.error('Error loading user loans:', error);
    }
}

// Logout
function logout() {
    localStorage.removeItem('token');
    localStorage.removeItem('role');
    window.location.href = '/';
}
