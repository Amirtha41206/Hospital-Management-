// Patient Dashboard JavaScript

let selectedDoctor = null;

// Initialize dashboard
document.addEventListener('DOMContentLoaded', function() {
    loadSpecializations();
    searchDoctors();
    loadAppointments();
    
    // Set minimum date to today
    const today = new Date().toISOString().split('T')[0];
    document.getElementById('appointmentDate').min = today;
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
    
    // Reload data if switching to appointments
    if (tabName === 'appointments') {
        loadAppointments();
    }
}

// Load Specializations
async function loadSpecializations() {
    try {
        const response = await fetch('api/specializations');
        const specializations = await response.json();
        
        const select = document.getElementById('specialization');
        specializations.forEach(spec => {
            const option = document.createElement('option');
            option.value = spec;
            option.textContent = spec;
            select.appendChild(option);
        });
    } catch (error) {
        console.error('Error loading specializations:', error);
    }
}

// Search Doctors
async function searchDoctors() {
    const specialization = document.getElementById('specialization').value;
    const doctorsList = document.getElementById('doctors-list');
    
    doctorsList.innerHTML = '<div class="loading"><div class="spinner"></div><p>Loading doctors...</p></div>';
    
    try {
        const url = specialization 
            ? `api/doctors/search?specialization=${encodeURIComponent(specialization)}`
            : 'api/doctors/search';
        
        const response = await fetch(url);
        const doctors = await response.json();
        
        if (doctors.length === 0) {
            doctorsList.innerHTML = '<div class="empty-state"><p>No doctors found</p></div>';
            return;
        }
        
        doctorsList.innerHTML = '';
        doctors.forEach(doctor => {
            const doctorCard = createDoctorCard(doctor);
            doctorsList.appendChild(doctorCard);
        });
    } catch (error) {
        console.error('Error loading doctors:', error);
        doctorsList.innerHTML = '<div class="error-message">Failed to load doctors</div>';
    }
}

// Create Doctor Card
function createDoctorCard(doctor) {
    const card = document.createElement('div');
    card.className = 'doctor-card';
    
    const availStart = doctor.availabilityStart ? doctor.availabilityStart.substring(0, 5) : 'N/A';
    const availEnd = doctor.availabilityEnd ? doctor.availabilityEnd.substring(0, 5) : 'N/A';
    
    card.innerHTML = `
        <h3>${doctor.fullName}</h3>
        <p><strong>Specialization:</strong> ${doctor.specialization}</p>
        <p><strong>Qualification:</strong> ${doctor.qualification || 'N/A'}</p>
        <p><strong>Phone:</strong> ${doctor.phone || 'N/A'}</p>
        <div class="availability">
            <strong>Available:</strong> ${availStart} - ${availEnd}
        </div>
        <button class="btn btn-primary btn-block" onclick="openBookModal(${doctor.doctorId}, '${doctor.fullName}', '${doctor.specialization}')" style="margin-top: 15px;">
            Book Appointment
        </button>
    `;
    
    return card;
}

// Open Book Appointment Modal
function openBookModal(doctorId, doctorName, specialization) {
    selectedDoctor = { doctorId, doctorName, specialization };
    
    document.getElementById('selectedDoctorId').value = doctorId;
    document.getElementById('doctorInfo').innerHTML = `
        <h3>${doctorName}</h3>
        <p><strong>Specialization:</strong> ${specialization}</p>
    `;
    
    document.getElementById('bookModal').style.display = 'block';
}

// Close Book Modal
function closeBookModal() {
    document.getElementById('bookModal').style.display = 'none';
    document.getElementById('bookForm').reset();
}

// Book Appointment
async function bookAppointment(event) {
    event.preventDefault();
    
    const formData = new FormData(event.target);
    
    try {
        const response = await fetch('api/appointments/book', {
            method: 'POST',
            body: new URLSearchParams(formData)
        });
        
        const result = await response.json();
        
        if (result.success) {
            alert(result.message);
            closeBookModal();
            switchTab('appointments');
        } else {
            alert('Error: ' + result.message);
        }
    } catch (error) {
        console.error('Error booking appointment:', error);
        alert('Failed to book appointment');
    }
}

// Load Patient Appointments
async function loadAppointments() {
    const appointmentsList = document.getElementById('appointments-list');
    appointmentsList.innerHTML = '<div class="loading"><div class="spinner"></div><p>Loading appointments...</p></div>';
    
    try {
        const response = await fetch('api/patient/appointments');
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
    
    card.innerHTML = `
        <h4>${appointment.doctorName} - ${appointment.doctorSpecialization}</h4>
        <p><strong>Date:</strong> ${appointment.appointmentDate}</p>
        <p><strong>Time:</strong> ${appointment.appointmentTime}</p>
        <p><strong>Reason:</strong> ${appointment.reason}</p>
        <p><strong>Status:</strong> <span class="badge ${statusClass}">${appointment.status}</span></p>
        ${appointment.notes ? `<p><strong>Notes:</strong> ${appointment.notes}</p>` : ''}
    `;
    
    return card;
}

// Close modal when clicking outside
window.onclick = function(event) {
    const bookModal = document.getElementById('bookModal');
    if (event.target == bookModal) {
        closeBookModal();
    }
}
