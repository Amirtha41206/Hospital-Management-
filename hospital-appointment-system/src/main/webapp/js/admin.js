// Admin Dashboard JavaScript

// Initialize dashboard
document.addEventListener('DOMContentLoaded', function() {
    loadReports();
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
    
    // Load data based on tab
    switch(tabName) {
        case 'reports':
            loadReports();
            break;
        case 'doctors':
            loadDoctors();
            break;
        case 'patients':
            loadPatients();
            break;
        case 'appointments':
            loadAllAppointments();
            break;
    }
}

// Load Reports
async function loadReports() {
    try {
        const response = await fetch('api/admin/reports');
        const reports = await response.json();
        
        document.getElementById('totalDoctors').textContent = reports.totalDoctors || 0;
        document.getElementById('totalPatients').textContent = reports.totalPatients || 0;
        document.getElementById('totalAppointments').textContent = reports.totalAppointments || 0;
        document.getElementById('pendingAppointments').textContent = reports.pendingAppointments || 0;
        document.getElementById('approvedAppointments').textContent = reports.approvedAppointments || 0;
        document.getElementById('declinedAppointments').textContent = reports.declinedAppointments || 0;
        document.getElementById('completedAppointments').textContent = reports.completedAppointments || 0;
    } catch (error) {
        console.error('Error loading reports:', error);
    }
}

// Load Doctors
async function loadDoctors() {
    const doctorsList = document.getElementById('doctors-list');
    doctorsList.innerHTML = '<div class="loading"><div class="spinner"></div><p>Loading doctors...</p></div>';
    
    try {
        const response = await fetch('api/admin/doctors');
        const doctors = await response.json();
        
        if (doctors.length === 0) {
            doctorsList.innerHTML = '<div class="empty-state"><p>No doctors found</p></div>';
            return;
        }
        
        let tableHtml = `
            <table class="table">
                <thead>
                    <tr>
                        <th>Name</th>
                        <th>Email</th>
                        <th>Specialization</th>
                        <th>Phone</th>
                        <th>Availability</th>
                        <th>Status</th>
                        <th>Actions</th>
                    </tr>
                </thead>
                <tbody>
        `;
        
        doctors.forEach(doctor => {
            const availStart = doctor.availabilityStart ? doctor.availabilityStart.substring(0, 5) : 'N/A';
            const availEnd = doctor.availabilityEnd ? doctor.availabilityEnd.substring(0, 5) : 'N/A';
            
            tableHtml += `
                <tr>
                    <td>${doctor.fullName}</td>
                    <td>${doctor.email}</td>
                    <td>${doctor.specialization}</td>
                    <td>${doctor.phone || 'N/A'}</td>
                    <td>${availStart} - ${availEnd}</td>
                    <td><span class="badge ${doctor.status === 'ACTIVE' ? 'badge-approved' : 'badge-declined'}">${doctor.status}</span></td>
                    <td>
                        <button class="btn btn-danger btn-sm" onclick="deleteDoctor(${doctor.doctorId})">Delete</button>
                    </td>
                </tr>
            `;
        });
        
        tableHtml += `
                </tbody>
            </table>
        `;
        
        doctorsList.innerHTML = tableHtml;
    } catch (error) {
        console.error('Error loading doctors:', error);
        doctorsList.innerHTML = '<div class="error-message">Failed to load doctors</div>';
    }
}

// Show Add Doctor Modal
function showAddDoctorModal() {
    document.getElementById('addDoctorModal').style.display = 'block';
}

// Close Add Doctor Modal
function closeAddDoctorModal() {
    document.getElementById('addDoctorModal').style.display = 'none';
    document.getElementById('addDoctorForm').reset();
}

// Add Doctor
async function addDoctor(event) {
    event.preventDefault();
    
    const formData = new FormData(event.target);
    
    try {
        const response = await fetch('api/admin/doctors', {
            method: 'POST',
            body: new URLSearchParams(formData)
        });
        
        const result = await response.json();
        
        if (result.success) {
            alert(result.message);
            closeAddDoctorModal();
            loadDoctors();
        } else {
            alert('Error: ' + result.message);
        }
    } catch (error) {
        console.error('Error adding doctor:', error);
        alert('Failed to add doctor');
    }
}

// Delete Doctor
async function deleteDoctor(doctorId) {
    if (!confirm('Are you sure you want to delete this doctor?')) {
        return;
    }
    
    try {
        const response = await fetch(`api/admin/doctors?doctorId=${doctorId}`, {
            method: 'DELETE'
        });
        
        const result = await response.json();
        
        if (result.success) {
            alert(result.message);
            loadDoctors();
        } else {
            alert('Error: ' + result.message);
        }
    } catch (error) {
        console.error('Error deleting doctor:', error);
        alert('Failed to delete doctor');
    }
}

// Load Patients
async function loadPatients() {
    const patientsList = document.getElementById('patients-list');
    patientsList.innerHTML = '<div class="loading"><div class="spinner"></div><p>Loading patients...</p></div>';
    
    try {
        const response = await fetch('api/admin/patients');
        const patients = await response.json();
        
        if (patients.length === 0) {
            patientsList.innerHTML = '<div class="empty-state"><p>No patients found</p></div>';
            return;
        }
        
        let tableHtml = `
            <table class="table">
                <thead>
                    <tr>
                        <th>Name</th>
                        <th>Email</th>
                        <th>Age</th>
                        <th>Gender</th>
                        <th>Phone</th>
                        <th>Address</th>
                        <th>Actions</th>
                    </tr>
                </thead>
                <tbody>
        `;
        
        patients.forEach(patient => {
            tableHtml += `
                <tr>
                    <td>${patient.fullName}</td>
                    <td>${patient.email}</td>
                    <td>${patient.age}</td>
                    <td>${patient.gender}</td>
                    <td>${patient.phone || 'N/A'}</td>
                    <td>${patient.address || 'N/A'}</td>
                    <td>
                        <button class="btn btn-danger btn-sm" onclick="deletePatient(${patient.patientId})">Delete</button>
                    </td>
                </tr>
            `;
        });
        
        tableHtml += `
                </tbody>
            </table>
        `;
        
        patientsList.innerHTML = tableHtml;
    } catch (error) {
        console.error('Error loading patients:', error);
        patientsList.innerHTML = '<div class="error-message">Failed to load patients</div>';
    }
}

// Delete Patient
async function deletePatient(patientId) {
    if (!confirm('Are you sure you want to delete this patient?')) {
        return;
    }
    
    try {
        const response = await fetch(`api/admin/patients?patientId=${patientId}`, {
            method: 'DELETE'
        });
        
        const result = await response.json();
        
        if (result.success) {
            alert(result.message);
            loadPatients();
        } else {
            alert('Error: ' + result.message);
        }
    } catch (error) {
        console.error('Error deleting patient:', error);
        alert('Failed to delete patient');
    }
}

// Load All Appointments
async function loadAllAppointments() {
    const appointmentsList = document.getElementById('appointments-list');
    appointmentsList.innerHTML = '<div class="loading"><div class="spinner"></div><p>Loading appointments...</p></div>';
    
    try {
        const response = await fetch('api/admin/appointments');
        const appointments = await response.json();
        
        if (appointments.length === 0) {
            appointmentsList.innerHTML = '<div class="empty-state"><p>No appointments found</p></div>';
            return;
        }
        
        let tableHtml = `
            <table class="table">
                <thead>
                    <tr>
                        <th>Patient</th>
                        <th>Doctor</th>
                        <th>Specialization</th>
                        <th>Date</th>
                        <th>Time</th>
                        <th>Status</th>
                        <th>Reason</th>
                    </tr>
                </thead>
                <tbody>
        `;
        
        appointments.forEach(appointment => {
            const statusClass = `badge-${appointment.status.toLowerCase()}`;
            
            tableHtml += `
                <tr>
                    <td>${appointment.patientName}</td>
                    <td>${appointment.doctorName}</td>
                    <td>${appointment.doctorSpecialization}</td>
                    <td>${appointment.appointmentDate}</td>
                    <td>${appointment.appointmentTime}</td>
                    <td><span class="badge ${statusClass}">${appointment.status}</span></td>
                    <td>${appointment.reason}</td>
                </tr>
            `;
        });
        
        tableHtml += `
                </tbody>
            </table>
        `;
        
        appointmentsList.innerHTML = tableHtml;
    } catch (error) {
        console.error('Error loading appointments:', error);
        appointmentsList.innerHTML = '<div class="error-message">Failed to load appointments</div>';
    }
}

// Close modal when clicking outside
window.onclick = function(event) {
    const addDoctorModal = document.getElementById('addDoctorModal');
    if (event.target == addDoctorModal) {
        closeAddDoctorModal();
    }
}
