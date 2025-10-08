async function register(e) {
  e.preventDefault();
  const form = e.target;
  const data = Object.fromEntries(new FormData(form).entries());
  const res = await fetch('/api/auth/register', { method: 'POST', headers: { 'Content-Type': 'application/json' }, body: JSON.stringify(data) });
  const json = await res.json();
  alert('Registered: ' + JSON.stringify(json));
}

async function searchDoctors() {
  const spec = document.getElementById('spec').value || '';
  const res = await fetch('/api/public/doctors?spec=' + encodeURIComponent(spec));
  const list = await res.json();
  const ul = document.getElementById('results');
  ul.innerHTML = '';
  list.forEach(d => {
    const li = document.createElement('li');
    li.textContent = `#${d.id} ${d.fullName} - ${d.specialization}`;
    ul.appendChild(li);
  });
}

async function book() {
  const doctorId = document.getElementById('doctorId').value;
  const appointmentTime = document.getElementById('appointmentTime').value;
  const notes = document.getElementById('notes').value;
  const res = await fetch('/api/patient/appointments', {
    method: 'POST', headers: { 'Content-Type': 'application/json' },
    body: JSON.stringify({ doctorId, appointmentTime, notes })
  });
  const json = await res.json();
  alert('Booked: ' + JSON.stringify(json));
}

async function loadMyAppointments() {
  const res = await fetch('/api/patient/appointments');
  const list = await res.json();
  const ul = document.getElementById('apptList');
  ul.innerHTML = '';
  list.forEach(a => {
    const li = document.createElement('li');
    li.textContent = `${a.id} - ${a.appointmentTime} - ${a.status}`;
    ul.appendChild(li);
  });
}

document.getElementById('registerForm').addEventListener('submit', register);
document.getElementById('searchBtn').addEventListener('click', searchDoctors);
document.getElementById('bookBtn').addEventListener('click', book);
document.getElementById('loadAppts').addEventListener('click', loadMyAppointments);

