// Doctor Dashboard JavaScript

let currentAppointment = null;

// Initialize dashboard
document.addEventListener('DOMContentLoaded', function() {
    loadProfile();
    loadAppointments();
});

// Tab Switching
function switchTab(tabName) {
    // Hide all tabs
    document.querySelectorAll('.tab-content').forEach(tab => {
        tab.classList.remove('active');
    });
    document.querySelectorAll('.tab-btn').forEach(btn => {
        btn.classList.remove('active');
    });
    
    // Show selected tab
    document.getElementById(tabName + '-tab').classList.add('active');
    event.target.classList.add('active');
    
    // Reload data based on tab
    if (tabName === 'appointments') {
        loadAppointments();
    } else if (tabName === 'profile') {
        loadProfile();
    }
}

// Load Doctor Profile
async function loadProfile() {
    const profileInfo = document.getElementById('profile-info');
    
    try {
        const response = await fetch('api/doctor/profile');
        const doctor = await response.json();
        
        profileInfo.innerHTML = `
            <div class="profile-info">
                <div class="profile-item">
                    <strong>Name:</strong>
                    <span>${doctor.fullName}</span>
                </div>
                <div class="profile-item">
                    <strong>Email:</strong>
                    <span>${doctor.email}</span>
                </div>
                <div class="profile-item">
                    <strong>Specialization:</strong>
                    <span>${doctor.specialization}</span>
                </div>
                <div class="profile-item">
                    <strong>Qualification:</strong>
                    <span>${doctor.qualification || 'N/A'}</span>
                </div>
                <div class="profile-item">
                    <strong>Phone:</strong>
                    <span>${doctor.phone || 'N/A'}</span>
                </div>
                <div class="profile-item">
                    <strong>Status:</strong>
                    <span>${doctor.status}</span>
                </div>
            </div>
        `;
        
        // Set availability times
        if (doctor.availabilityStart) {
            document.getElementById('startTime').value = doctor.availabilityStart.substring(0, 5);
        }
        if (doctor.availabilityEnd) {
            document.getElementById('endTime').value = doctor.availabilityEnd.substring(0, 5);
        }
    } catch (error) {
        console.error('Error loading profile:', error);
        profileInfo.innerHTML = '<div class="error-message">Failed to load profile</div>';
    }
}

// Update Availability
async function updateAvailability(event) {
    event.preventDefault();
    
    const formData = new FormData(event.target);
    
    try {
        const response = await fetch('api/doctor/update-availability', {
            method: 'POST',
            body: new URLSearchParams(formData)
        });
        
        const result = await response.json();
        
        if (result.success) {
            alert(result.message);
            loadProfile();
        } else {
            alert('Error: ' + result.message);
        }
    } catch (error) {
        console.error('Error updating availability:', error);
        alert('Failed to update availability');
    }
}

// Load Doctor Appointments
async function loadAppointments() {
    const appointmentsList = document.getElementById('appointments-list');
    appointmentsList.innerHTML = '<div class="loading"><div class="spinner"></div><p>Loading appointments...</p></div>';
    
    try {
        const response = await fetch('api/doctor/appointments');
        const appointments = await response.json();
        
        if (appointments.length === 0) {
            appointmentsList.innerHTML = '<div class="empty-state"><p>No appointments found</p></div>';
            return;
        }
        
        appointmentsList.innerHTML = '';
        appointments.forEach(appointment => {
            const card = createAppointmentCard(appointment);
            appointmentsList.appendChild(card);
        });
    } catch (error) {
        console.error('Error loading appointments:', error);
        appointmentsList.innerHTML = '<div class="error-message">Failed to load appointments</div>';
    }
}

// Create Appointment Card
function createAppointmentCard(appointment) {
    const card = document.createElement('div');
    card.className = 'appointment-card';
    
    const statusClass = `badge-${appointment.status.toLowerCase()}`;
    
    const actionsHtml = appointment.status === 'PENDING' 
        ? `<div class="appointment-actions">
               <button class="btn btn-success btn-sm" onclick="openDetailsModal(${appointment.appointmentId}, '${appointment.patientName}', '${appointment.appointmentDate}', '${appointment.appointmentTime}', '${appointment.reason}')">
                   Review & Update
               </button>
           </div>`
        : appointment.status === 'APPROVED'
        ? `<div class="appointment-actions">
               <button class="btn btn-warning btn-sm" onclick="openDetailsModal(${appointment.appointmentId}, '${appointment.patientName}', '${appointment.appointmentDate}', '${appointment.appointmentTime}', '${appointment.reason}')">
                   Mark as Completed
               </button>
           </div>`
        : '';
    
    card.innerHTML = `
        <h4>${appointment.patientName}</h4>
        <p><strong>Date:</strong> ${appointment.appointmentDate}</p>
        <p><strong>Time:</strong> ${appointment.appointmentTime}</p>
        <p><strong>Reason:</strong> ${appointment.reason}</p>
        <p><strong>Status:</strong> <span class="badge ${statusClass}">${appointment.status}</span></p>
        ${appointment.notes ? `<p><strong>Notes:</strong> ${appointment.notes}</p>` : ''}
        ${actionsHtml}
    `;
    
    return card;
}

// Open Details Modal
function openDetailsModal(appointmentId, patientName, date, time, reason) {
    currentAppointment = appointmentId;
    
    document.getElementById('appointmentId').value = appointmentId;
    document.getElementById('appointmentDetails').innerHTML = `
        <div class="profile-info">
            <div class="profile-item">
                <strong>Patient:</strong>
                <span>${patientName}</span>
            </div>
            <div class="profile-item">
                <strong>Date:</strong>
                <span>${date}</span>
            </div>
            <div class="profile-item">
                <strong>Time:</strong>
                <span>${time}</span>
            </div>
            <div class="profile-item">
                <strong>Reason:</strong>
                <span>${reason}</span>
            </div>
        </div>
    `;
    
    document.getElementById('detailsModal').style.display = 'block';
}

// Close Details Modal
function closeDetailsModal() {
    document.getElementById('detailsModal').style.display = 'none';
    document.getElementById('statusForm').reset();
}

// Update Appointment Status
async function updateAppointmentStatus(event) {
    event.preventDefault();
    
    const formData = new FormData(event.target);
    
    try {
        const response = await fetch('api/appointments/update-status', {
            method: 'POST',
            body: new URLSearchParams(formData)
        });
        
        const result = await response.json();
        
        if (result.success) {
            alert(result.message);
            closeDetailsModal();
            loadAppointments();
        } else {
            alert('Error: ' + result.message);
        }
    } catch (error) {
        console.error('Error updating appointment:', error);
        alert('Failed to update appointment status');
    }
}

// Close modal when clicking outside
window.onclick = function(event) {
    const detailsModal = document.getElementById('detailsModal');
    if (event.target == detailsModal) {
        closeDetailsModal();
    }
}
