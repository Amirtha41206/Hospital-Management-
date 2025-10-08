// Hospital Booking System - Main JavaScript

// Global variables
const HospitalApp = {
    baseUrl: '/hospital',
    currentUser: null,
    
    // Initialize the application
    init: function() {
        this.setupEventListeners();
        this.loadCurrentUser();
        this.initializeComponents();
    },
    
    // Setup global event listeners
    setupEventListeners: function() {
        // Form submissions
        document.addEventListener('submit', this.handleFormSubmit.bind(this));
        
        // Modal events
        document.addEventListener('click', this.handleModalEvents.bind(this));
        
        // Navigation events
        document.addEventListener('click', this.handleNavigation.bind(this));
        
        // Search functionality
        const searchInputs = document.querySelectorAll('[data-search]');
        searchInputs.forEach(input => {
            input.addEventListener('input', this.debounce(this.handleSearch.bind(this), 300));
        });
    },
    
    // Load current user information
    loadCurrentUser: function() {
        // This would typically be loaded from session or API
        const userElement = document.querySelector('[data-user]');
        if (userElement) {
            this.currentUser = JSON.parse(userElement.textContent);
        }
    },
    
    // Initialize components
    initializeComponents: function() {
        this.initializeDatePickers();
        this.initializeTooltips();
        this.initializeCharts();
    },
    
    // Handle form submissions
    handleFormSubmit: function(event) {
        const form = event.target;
        if (!form.matches('form[data-ajax]')) return;
        
        event.preventDefault();
        this.submitFormAjax(form);
    },
    
    // Submit form via AJAX
    submitFormAjax: function(form) {
        const formData = new FormData(form);
        const submitButton = form.querySelector('button[type="submit"]');
        const originalText = submitButton.textContent;
        
        // Show loading state
        submitButton.disabled = true;
        submitButton.innerHTML = '<span class="spinner"></span> Loading...';
        
        fetch(form.action, {
            method: form.method || 'POST',
            body: formData,
            headers: {
                'X-Requested-With': 'XMLHttpRequest'
            }
        })
        .then(response => response.json())
        .then(data => {
            if (data.success) {
                this.showAlert('success', data.message);
                if (data.redirectUrl) {
                    setTimeout(() => {
                        window.location.href = data.redirectUrl;
                    }, 1500);
                } else {
                    form.reset();
                    this.closeModal();
                    this.refreshCurrentPage();
                }
            } else {
                this.showAlert('danger', data.message);
            }
        })
        .catch(error => {
            console.error('Error:', error);
            this.showAlert('danger', 'An error occurred. Please try again.');
        })
        .finally(() => {
            // Reset button state
            submitButton.disabled = false;
            submitButton.textContent = originalText;
        });
    },
    
    // Handle modal events
    handleModalEvents: function(event) {
        const target = event.target;
        
        // Open modal
        if (target.matches('[data-modal-target]')) {
            event.preventDefault();
            const modalId = target.getAttribute('data-modal-target');
            this.openModal(modalId);
        }
        
        // Close modal
        if (target.matches('[data-modal-close]') || target.matches('.modal')) {
            if (target.matches('.modal') && event.target !== target) return;
            this.closeModal();
        }
    },
    
    // Handle navigation
    handleNavigation: function(event) {
        const target = event.target;
        
        // Handle sidebar navigation
        if (target.matches('.sidebar-nav a')) {
            document.querySelectorAll('.sidebar-nav a').forEach(link => {
                link.classList.remove('active');
            });
            target.classList.add('active');
        }
        
        // Handle tab navigation
        if (target.matches('[data-tab]')) {
            event.preventDefault();
            this.switchTab(target);
        }
    },
    
    // Handle search functionality
    handleSearch: function(event) {
        const input = event.target;
        const searchType = input.getAttribute('data-search');
        const searchTerm = input.value.trim();
        
        if (searchTerm.length < 2) {
            this.clearSearchResults(searchType);
            return;
        }
        
        this.performSearch(searchType, searchTerm);
    },
    
    // Perform search
    performSearch: function(type, term) {
        const searchUrl = `${this.baseUrl}/api/search?type=${type}&term=${encodeURIComponent(term)}`;
        
        fetch(searchUrl)
        .then(response => response.json())
        .then(data => {
            this.displaySearchResults(type, data);
        })
        .catch(error => {
            console.error('Search error:', error);
        });
    },
    
    // Display search results
    displaySearchResults: function(type, results) {
        const resultsContainer = document.querySelector(`[data-search-results="${type}"]`);
        if (!resultsContainer) return;
        
        resultsContainer.innerHTML = '';
        
        if (results.length === 0) {
            resultsContainer.innerHTML = '<p class="text-muted">No results found</p>';
            return;
        }
        
        results.forEach(item => {
            const resultElement = this.createSearchResultElement(type, item);
            resultsContainer.appendChild(resultElement);
        });
    },
    
    // Create search result element
    createSearchResultElement: function(type, item) {
        const div = document.createElement('div');
        div.className = 'search-result-item p-2 border-bottom';
        
        switch (type) {
            case 'doctors':
                div.innerHTML = `
                    <div class="d-flex justify-content-between align-items-center">
                        <div>
                            <h6 class="mb-1">${item.user.firstName} ${item.user.lastName}</h6>
                            <small class="text-muted">${item.specialization.name}</small>
                        </div>
                        <button class="btn btn-sm btn-primary" onclick="HospitalApp.bookAppointment(${item.id})">
                            Book Appointment
                        </button>
                    </div>
                `;
                break;
            case 'patients':
                div.innerHTML = `
                    <div>
                        <h6 class="mb-1">${item.user.firstName} ${item.user.lastName}</h6>
                        <small class="text-muted">${item.user.email}</small>
                    </div>
                `;
                break;
        }
        
        return div;
    },
    
    // Clear search results
    clearSearchResults: function(type) {
        const resultsContainer = document.querySelector(`[data-search-results="${type}"]`);
        if (resultsContainer) {
            resultsContainer.innerHTML = '';
        }
    },
    
    // Open modal
    openModal: function(modalId) {
        const modal = document.getElementById(modalId);
        if (modal) {
            modal.classList.add('show');
            document.body.style.overflow = 'hidden';
        }
    },
    
    // Close modal
    closeModal: function() {
        const modals = document.querySelectorAll('.modal.show');
        modals.forEach(modal => {
            modal.classList.remove('show');
        });
        document.body.style.overflow = '';
    },
    
    // Switch tab
    switchTab: function(tabElement) {
        const tabGroup = tabElement.closest('[data-tab-group]');
        const targetId = tabElement.getAttribute('data-tab');
        
        // Update tab buttons
        tabGroup.querySelectorAll('[data-tab]').forEach(tab => {
            tab.classList.remove('active');
        });
        tabElement.classList.add('active');
        
        // Update tab content
        const tabContent = document.querySelector(`[data-tab-content="${targetId}"]`);
        if (tabContent) {
            document.querySelectorAll('[data-tab-content]').forEach(content => {
                content.style.display = 'none';
            });
            tabContent.style.display = 'block';
        }
    },
    
    // Show alert message
    showAlert: function(type, message, duration = 5000) {
        const alertContainer = document.getElementById('alert-container') || this.createAlertContainer();
        
        const alert = document.createElement('div');
        alert.className = `alert alert-${type} alert-dismissible`;
        alert.innerHTML = `
            ${message}
            <button type="button" class="close" onclick="this.parentElement.remove()">
                <span>&times;</span>
            </button>
        `;
        
        alertContainer.appendChild(alert);
        
        // Auto-remove after duration
        setTimeout(() => {
            if (alert.parentElement) {
                alert.remove();
            }
        }, duration);
    },
    
    // Create alert container
    createAlertContainer: function() {
        const container = document.createElement('div');
        container.id = 'alert-container';
        container.style.cssText = 'position: fixed; top: 20px; right: 20px; z-index: 1060; max-width: 400px;';
        document.body.appendChild(container);
        return container;
    },
    
    // Initialize date pickers
    initializeDatePickers: function() {
        const dateInputs = document.querySelectorAll('input[type="date"]');
        dateInputs.forEach(input => {
            // Set minimum date to today
            if (input.hasAttribute('data-min-today')) {
                input.min = new Date().toISOString().split('T')[0];
            }
        });
    },
    
    // Initialize tooltips
    initializeTooltips: function() {
        const tooltipElements = document.querySelectorAll('[data-tooltip]');
        tooltipElements.forEach(element => {
            element.addEventListener('mouseenter', this.showTooltip.bind(this));
            element.addEventListener('mouseleave', this.hideTooltip.bind(this));
        });
    },
    
    // Show tooltip
    showTooltip: function(event) {
        const element = event.target;
        const tooltipText = element.getAttribute('data-tooltip');
        
        const tooltip = document.createElement('div');
        tooltip.className = 'tooltip';
        tooltip.textContent = tooltipText;
        tooltip.style.cssText = `
            position: absolute;
            background: #333;
            color: white;
            padding: 5px 10px;
            border-radius: 4px;
            font-size: 12px;
            z-index: 1070;
            pointer-events: none;
        `;
        
        document.body.appendChild(tooltip);
        
        const rect = element.getBoundingClientRect();
        tooltip.style.left = rect.left + (rect.width / 2) - (tooltip.offsetWidth / 2) + 'px';
        tooltip.style.top = rect.top - tooltip.offsetHeight - 5 + 'px';
        
        element._tooltip = tooltip;
    },
    
    // Hide tooltip
    hideTooltip: function(event) {
        const element = event.target;
        if (element._tooltip) {
            element._tooltip.remove();
            delete element._tooltip;
        }
    },
    
    // Initialize charts (placeholder for chart library integration)
    initializeCharts: function() {
        const chartElements = document.querySelectorAll('[data-chart]');
        chartElements.forEach(element => {
            const chartType = element.getAttribute('data-chart');
            const chartData = JSON.parse(element.getAttribute('data-chart-data') || '{}');
            this.createChart(element, chartType, chartData);
        });
    },
    
    // Create chart (placeholder implementation)
    createChart: function(element, type, data) {
        // This would integrate with a chart library like Chart.js
        console.log('Creating chart:', type, data);
    },
    
    // Book appointment
    bookAppointment: function(doctorId) {
        window.location.href = `${this.baseUrl}/patient/book-appointment?doctorId=${doctorId}`;
    },
    
    // Approve appointment
    approveAppointment: function(appointmentId) {
        this.updateAppointmentStatus(appointmentId, 'approve');
    },
    
    // Decline appointment
    declineAppointment: function(appointmentId) {
        const reason = prompt('Please provide a reason for declining:');
        if (reason !== null) {
            this.updateAppointmentStatus(appointmentId, 'decline', reason);
        }
    },
    
    // Complete appointment
    completeAppointment: function(appointmentId) {
        this.openModal('complete-appointment-modal');
        document.getElementById('complete-appointment-id').value = appointmentId;
    },
    
    // Update appointment status
    updateAppointmentStatus: function(appointmentId, action, reason = '') {
        const url = `${this.baseUrl}/doctor/${action}-appointment`;
        const formData = new FormData();
        formData.append('appointmentId', appointmentId);
        if (reason) formData.append('reason', reason);
        
        fetch(url, {
            method: 'POST',
            body: formData,
            headers: {
                'X-Requested-With': 'XMLHttpRequest'
            }
        })
        .then(response => response.json())
        .then(data => {
            if (data.success) {
                this.showAlert('success', data.message);
                this.refreshCurrentPage();
            } else {
                this.showAlert('danger', data.message);
            }
        })
        .catch(error => {
            console.error('Error:', error);
            this.showAlert('danger', 'An error occurred. Please try again.');
        });
    },
    
    // Refresh current page
    refreshCurrentPage: function() {
        setTimeout(() => {
            window.location.reload();
        }, 1000);
    },
    
    // Utility function: debounce
    debounce: function(func, wait) {
        let timeout;
        return function executedFunction(...args) {
            const later = () => {
                clearTimeout(timeout);
                func(...args);
            };
            clearTimeout(timeout);
            timeout = setTimeout(later, wait);
        };
    },
    
    // Utility function: format date
    formatDate: function(dateString) {
        const date = new Date(dateString);
        return date.toLocaleDateString('en-US', {
            year: 'numeric',
            month: 'long',
            day: 'numeric'
        });
    },
    
    // Utility function: format time
    formatTime: function(timeString) {
        const time = new Date(`2000-01-01T${timeString}`);
        return time.toLocaleTimeString('en-US', {
            hour: 'numeric',
            minute: '2-digit',
            hour12: true
        });
    },
    
    // Utility function: validate form
    validateForm: function(form) {
        const requiredFields = form.querySelectorAll('[required]');
        let isValid = true;
        
        requiredFields.forEach(field => {
            if (!field.value.trim()) {
                field.classList.add('is-invalid');
                isValid = false;
            } else {
                field.classList.remove('is-invalid');
                field.classList.add('is-valid');
            }
        });
        
        return isValid;
    }
};

// Initialize the application when DOM is loaded
document.addEventListener('DOMContentLoaded', function() {
    HospitalApp.init();
});

// Export for global access
window.HospitalApp = HospitalApp;