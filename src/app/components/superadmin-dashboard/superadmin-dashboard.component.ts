import { Component } from '@angular/core';
import { CommonModule } from '@angular/common';
import { Router, RouterModule } from '@angular/router';
import { BackButtonComponent } from '../shared/back-button/back-button.component';
import { FormsModule } from '@angular/forms'; // Added for the Announcement input

@Component({
  selector: 'app-superadmin-dashboard',
  standalone: true,
  imports: [CommonModule, RouterModule, BackButtonComponent, FormsModule],
  templateUrl: './superadmin-dashboard.component.html',
  styleUrls: ['./superadmin-dashboard.component.css']
})
export class SuperadminDashboardComponent {
  isMaintenanceMode = false;
  announcementText = "Welcome to CityCare Global Management System. All systems operational.";

  sidebarItems = [
    { label: 'Manage Doctors', link: '/admin/doctor-dashboard', icon: 'bi-person-badge' },
    { label: 'Manage Patients', link: '/patients', icon: 'bi-people' },
    { label: 'Manage Appointments', link: '/appointments', icon: 'bi-calendar-check' },
    { label: 'Manage Medicines', link: '/admin/medicine-dashboard', icon: 'bi-capsule' },
    { label: 'View Prescriptions', link: '/prescriptions', icon: 'bi-file-earmark-medical' },
    { label: 'View Bills', link: '/manage-bill', icon: 'bi-currency-dollar' }
  ];

  stats = [
    { label: 'System Uptime', value: '99.9%', icon: 'bi-cpu', color: '#198754' },
    { label: 'Total Branches', value: '12', icon: 'bi-building', color: '#0d6efd' },
    { label: 'Active Admins', value: '24', icon: 'bi-shield-lock', color: '#6f42c1' },
    { label: 'Server Load', value: '14%', icon: 'bi-speedometer2', color: '#fd7e14' }
  ];

  auditLogs = [
    { time: '10:45 AM', event: 'Admin Login', user: 'Admin_South_Branch', status: 'Success' },
    { time: '09:12 AM', event: 'Password Reset', user: 'Dr. Smith', status: 'Verified' },
    { time: '08:00 AM', event: 'System Backup', user: 'Auto-Bot', status: 'Completed' },
    { time: 'Yesterday', event: 'Failed Login', user: 'Unknown_IP', status: 'Blocked' }
  ];

  toggleMaintenance() {
    this.isMaintenanceMode = !this.isMaintenanceMode;
    if(this.isMaintenanceMode) {
      alert("⚠️ SYSTEM-WIDE MAINTENANCE MODE ACTIVATED");
    }
  }

  constructor(public router: Router) {}

  onLogout() {
    localStorage.clear();
    this.router.navigate(['/login']);
  }
}