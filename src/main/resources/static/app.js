// Global State
let currentUser = null;
let userType = null; // 'user' or 'admin'
let selectedShow = null;

// Initialize
document.addEventListener('DOMContentLoaded', () => {
    checkSession();
    loadShows();
});

// Show Toast Notification
function showToast(message, type = 'success') {
    const toast = document.getElementById('toast');
    toast.textContent = message;
    toast.className = `toast ${type} show`;
    setTimeout(() => {
        toast.classList.remove('show');
    }, 3000);
}

// Show Section
function showSection(sectionId) {
    document.querySelectorAll('.section').forEach(section => {
        section.classList.remove('active');
    });
    document.getElementById(sectionId).classList.add('active');
    
    if (sectionId === 'shows') {
        loadShows();
    }
    if (sectionId === 'admin-dashboard') {
        loadAdminShows();
    }
}

// Switch Tabs
function switchTab(tabId) {
    document.querySelectorAll('.tab').forEach(tab => {
        tab.classList.remove('active');
    });
    document.querySelectorAll('.tab-content').forEach(content => {
        content.classList.remove('active');
    });
    event.target.classList.add('active');
    document.getElementById(tabId).classList.add('active');
}

// Switch Dashboard
function switchDashboard(dashId) {
    document.querySelectorAll('.dashboard-tabs .tab').forEach(tab => {
        tab.classList.remove('active');
    });
    document.querySelectorAll('.dashboard-content').forEach(content => {
        content.classList.remove('active');
    });
    event.target.classList.add('active');
    document.getElementById(dashId).classList.add('active');
    
    if (dashId === 'manage-shows') {
        loadAdminShows();
    }
}

// Check Session
function checkSession() {
    currentUser = localStorage.getItem('currentUser');
    userType = localStorage.getItem('userType');
    
    if (currentUser) {
        updateAuthButton(true);
    }
}

// Update Auth Button
function updateAuthButton(loggedIn) {
    const authBtn = document.getElementById('authBtn');
    if (loggedIn) {
        authBtn.textContent = 'Logout';
        authBtn.onclick = () => logout();
    } else {
        authBtn.textContent = 'Login';
        authBtn.onclick = () => showSection('login');
    }
}

// User Registration
async function userRegister(event) {
    event.preventDefault();
    
    const userData = {
        userName: document.getElementById('regName').value,
        userEmail: document.getElementById('regEmail').value,
        userMobileNo: document.getElementById('regMobile').value,
        userDob: document.getElementById('regDob').value,
        userPassword: document.getElementById('regPassword').value,
        status: 'Logged Out'
    };
    
    try {
        const response = await fetch('/user/register', {
            method: 'POST',
            headers: { 'Content-Type': 'application/json' },
            body: JSON.stringify(userData)
        });
        
        const message = await response.text();
        showToast(message, response.ok ? 'success' : 'error');
        
        if (response.ok) {
            event.target.reset();
            switchTab('user-login');
        }
    } catch (error) {
        showToast('Registration failed. Please try again.', 'error');
    }
}

// User Login
async function userLogin(event) {
    event.preventDefault();
    
    const email = document.getElementById('userEmail').value;
    const password = document.getElementById('userPassword').value;
    
    try {
        const response = await fetch(`/user/login?userEmail=${encodeURIComponent(email)}&userPassword=${encodeURIComponent(password)}`, {
            method: 'POST'
        });
        
        const message = await response.text();
        
        if (response.ok && message.includes('Success')) {
            currentUser = email;
            userType = 'user';
            localStorage.setItem('currentUser', email);
            localStorage.setItem('userType', 'user');
            updateAuthButton(true);
            showToast('Login successful!', 'success');
            showSection('shows');
        } else {
            showToast(message, 'error');
        }
    } catch (error) {
        showToast('Login failed. Please try again.', 'error');
    }
}

// Admin Login
async function adminLogin(event) {
    event.preventDefault();
    
    const name = document.getElementById('adminName').value;
    const password = document.getElementById('adminPassword').value;
    
    try {
        const response = await fetch(`/admin/login?adminName=${encodeURIComponent(name)}&adminPassword=${encodeURIComponent(password)}`, {
            method: 'POST'
        });
        
        const message = await response.text();
        
        if (response.ok && message.includes('Success')) {
            currentUser = name;
            userType = 'admin';
            localStorage.setItem('currentUser', name);
            localStorage.setItem('userType', 'admin');
            updateAuthButton(true);
            showToast('Admin login successful!', 'success');
            showSection('admin-dashboard');
        } else {
            showToast(message, 'error');
        }
    } catch (error) {
        showToast('Admin login failed. Please try again.', 'error');
    }
}

// Logout
async function logout() {
    try {
        if (userType === 'admin') {
            await fetch(`/admin/logout?adminName=${encodeURIComponent(currentUser)}`, {
                method: 'POST'
            });
        } else {
            await fetch(`/user/signout?userEmail=${encodeURIComponent(currentUser)}`, {
                method: 'GET'
            });
        }
        
        currentUser = null;
        userType = null;
        localStorage.removeItem('currentUser');
        localStorage.removeItem('userType');
        updateAuthButton(false);
        showToast('Logged out successfully', 'success');
        showSection('home');
    } catch (error) {
        showToast('Logout failed', 'error');
    }
}

// Request OTP
async function requestOTP(event) {
    event.preventDefault();
    
    const email = document.getElementById('resetEmail').value;
    
    try {
        const response = await fetch(`/user/resetPassword?userEmail=${encodeURIComponent(email)}`, {
            method: 'POST'
        });
        
        const message = await response.text();
        showToast(message, response.ok ? 'success' : 'error');
        
        if (response.ok) {
            document.getElementById('otp-request').style.display = 'none';
            document.getElementById('otp-verify').style.display = 'block';
            showToast('OTP sent! Check Eclipse console for OTP.', 'success');
        }
    } catch (error) {
        showToast('Failed to send OTP', 'error');
    }
}

// Verify OTP and Reset Password
async function verifyOTPAndReset(event) {
    event.preventDefault();
    
    const resetData = {
        email: document.getElementById('resetEmail').value,
        otp: document.getElementById('otpCode').value,
        newPass: document.getElementById('newPassword').value
    };
    
    try {
        const response = await fetch('/user/verifyOTP', {
            method: 'POST',
            headers: { 'Content-Type': 'application/json' },
            body: JSON.stringify(resetData)
        });
        
        const message = await response.text();
        showToast(message, response.ok ? 'success' : 'error');
        
        if (response.ok) {
            document.getElementById('otp-request').style.display = 'block';
            document.getElementById('otp-verify').style.display = 'none';
            document.getElementById('resetEmail').value = '';
            document.getElementById('otpCode').value = '';
            document.getElementById('newPassword').value = '';
            showSection('login');
        }
    } catch (error) {
        showToast('Password reset failed', 'error');
    }
}

// Load All Shows
async function loadShows() {
    try {
        const response = await fetch('/shows/allShows');
        const shows = await response.json();
        
        const container = document.getElementById('showsContainer');
        container.innerHTML = '';
        
        if (shows.length === 0) {
            container.innerHTML = '<p style="text-align:center; font-size:1.2rem; color:#666;">No shows available at the moment.</p>';
            return;
        }
        
        shows.forEach(show => {
            const card = document.createElement('div');
            card.className = 'show-card';
            card.innerHTML = `
                <h3>${show.showName}</h3>
                <p><strong>📍 Venue:</strong> ${show.venue}</p>
                <p><strong>📅 Date:</strong> ${show.date}</p>
                <p><strong>🕐 Time:</strong> ${show.time}</p>
                <p>${show.showDesc}</p>
                <div class="ticket-info">
                    <div class="ticket-class">
                        <strong>₹${show.platinumPrice}</strong>
                        <small>Platinum (${show.platinumSeats})</small>
                    </div>
                    <div class="ticket-class">
                        <strong>₹${show.goldPrice}</strong>
                        <small>Gold (${show.goldSeats})</small>
                    </div>
                    <div class="ticket-class">
                        <strong>₹${show.silverPrice}</strong>
                        <small>Silver (${show.silverSeats})</small>
                    </div>
                </div>
                ${userType === 'user' ? `<button class="btn" onclick='openBooking(${JSON.stringify(show).replace(/'/g, "&apos;")})'>Book Now</button>` : ''}
            `;
            container.appendChild(card);
        });
    } catch (error) {
        showToast('Failed to load shows', 'error');
    }
}

// Open Booking Modal
function openBooking(show) {
    if (!currentUser || userType !== 'user') {
        showToast('Please login as user to book tickets', 'error');
        showSection('login');
        return;
    }
    
    selectedShow = show;
    document.getElementById('bookingInfo').innerHTML = `
        <h4>${show.showName}</h4>
        <p><strong>Venue:</strong> ${show.venue}</p>
        <p><strong>Date & Time:</strong> ${show.date} at ${show.time}</p>
    `;
    document.getElementById('bookingModal').classList.add('active');
}

// Close Modal
function closeModal() {
    document.getElementById('bookingModal').classList.remove('active');
    document.getElementById('ticketClass').value = '';
    document.getElementById('ticketQuantity').value = '';
}

// Confirm Booking
async function confirmBooking(event) {
    event.preventDefault();
    
    const bookingData = {
        userEmail: currentUser,
        showName: selectedShow.showName,
        classType: document.getElementById('ticketClass').value,
        tickets: parseInt(document.getElementById('ticketQuantity').value)
    };
    
    try {
        const response = await fetch('/shows/book', {
            method: 'POST',
            headers: { 'Content-Type': 'application/json' },
            body: JSON.stringify(bookingData)
        });
        
        const message = await response.text();
        showToast(message, response.ok ? 'success' : 'error');
        
        if (response.ok) {
            closeModal();
            loadShows();
        }
    } catch (error) {
        showToast('Booking failed. Please try again.', 'error');
    }
}

// Add Show (Admin)
async function addShow(event) {
    event.preventDefault();
    
    const showData = {
        showName: document.getElementById('showName').value,
        showDesc: document.getElementById('showDesc').value,
        venue: document.getElementById('venue').value,
        date: document.getElementById('showDate').value,
        time: document.getElementById('showTime').value,
        platinumPrice: parseInt(document.getElementById('platinumPrice').value),
        platinumSeats: parseInt(document.getElementById('platinumSeats').value),
        goldPrice: parseInt(document.getElementById('goldPrice').value),
        goldSeats: parseInt(document.getElementById('goldSeats').value),
        silverPrice: parseInt(document.getElementById('silverPrice').value),
        silverSeats: parseInt(document.getElementById('silverSeats').value)
    };
    
    try {
        const response = await fetch('/shows/addShow', {
            method: 'POST',
            headers: { 'Content-Type': 'application/json' },
            body: JSON.stringify(showData)
        });
        
        const message = await response.text();
        showToast(message, response.ok ? 'success' : 'error');
        
        if (response.ok) {
            event.target.reset();
        }
    } catch (error) {
        showToast('Failed to add show', 'error');
    }
}

// Load Admin Shows
async function loadAdminShows() {
    try {
        const response = await fetch('/shows/allShows');
        const shows = await response.json();
        
        const container = document.getElementById('adminShowsList');
        container.innerHTML = '';
        
        if (shows.length === 0) {
            container.innerHTML = '<p>No shows available.</p>';
            return;
        }
        
        shows.forEach(show => {
            const card = document.createElement('div');
            card.className = 'show-card';
            card.innerHTML = `
                <h3>${show.showName}</h3>
                <p><strong>Venue:</strong> ${show.venue}</p>
                <p><strong>Date:</strong> ${show.date} at ${show.time}</p>
                <p>${show.showDesc}</p>
                <button class="btn btn-danger" onclick="removeShow('${show.showName}')">Remove Show</button>
            `;
            container.appendChild(card);
        });
    } catch (error) {
        showToast('Failed to load shows', 'error');
    }
}

// Remove Show (Admin)
async function removeShow(showName) {
    if (!confirm(`Are you sure you want to remove "${showName}"?`)) {
        return;
    }
    
    try {
        const response = await fetch(`/shows/removeShow?showName=${encodeURIComponent(showName)}`, {
            method: 'POST'
        });
        
        const message = await response.text();
        showToast(message, response.ok ? 'success' : 'error');
        
        if (response.ok) {
            loadAdminShows();
        }
    } catch (error) {
        showToast('Failed to remove show', 'error');
    }
}
