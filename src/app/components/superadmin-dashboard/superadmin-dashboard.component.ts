import { Component } from '@angular/core';
import { CommonModule } from '@angular/common';
import { Router, RouterModule } from '@angular/router';
import { BackButtonComponent } from '../shared/back-button/back-button.component';
import { FormsModule } from '@angular/forms';
import Swal from 'sweetalert2'; // ✅ Integrated SweetAlert2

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
    { label: 'System Uptime', value: '99.9%', icon: 'bi-cpu', color: '#10b981' },
    { label: 'Total Branches', value: '12', icon: 'bi-building', color: '#3b82f6' },
    { label: 'Active Admins', value: '24', icon: 'bi-shield-lock', color: '#8b5cf6' },
    { label: 'Server Load', value: '14%', icon: 'bi-speedometer2', color: '#f59e0b' }
  ];

  auditLogs = [
    { time: '10:45 AM', event: 'Admin Login', user: 'Admin_South_Branch', status: 'Success' },
    { time: '09:12 AM', event: 'Password Reset', user: 'Dr. Smith', status: 'Verified' },
    { time: '08:00 AM', event: 'System Backup', user: 'Auto-Bot', status: 'Completed' },
    { time: 'Yesterday', event: 'Failed Login', user: 'Unknown_IP', status: 'Blocked' }
  ];

  constructor(public router: Router) {}

  toggleMaintenance() {
    if (!this.isMaintenanceMode) {
      Swal.fire({
        title: 'Activate Maintenance?',
        text: "This will restrict access for all non-superadmin users across the global network.",
        icon: 'warning',
        showCancelButton: true,
        confirmButtonColor: '#d33',
        cancelButtonColor: '#3085d6',
        confirmButtonText: 'Yes, Activate'
      }).then((result) => {
        if (result.isConfirmed) {
          this.isMaintenanceMode = true;
          Swal.fire('Activated!', 'System-wide maintenance mode is now ON.', 'error');
        }
      });
    } else {
      this.isMaintenanceMode = false;
      Swal.fire('Restored!', 'System is now back online.', 'success');
    }
  }

  onLogout() {
    Swal.fire({
      title: 'End Session?',
      text: "Logout from CityCare Command Center?",
      icon: 'question',
      showCancelButton: true,
      confirmButtonColor: '#3b82f6',
      confirmButtonText: 'Logout'
    }).then((result) => {
      if (result.isConfirmed) {
        localStorage.clear();
        this.router.navigate(['/login']);
      }
    });
  }
}