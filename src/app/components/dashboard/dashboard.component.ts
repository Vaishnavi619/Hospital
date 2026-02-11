import { Component, OnInit } from '@angular/core';
import { CommonModule } from '@angular/common'; 
import { Router, RouterModule } from '@angular/router';
import Swal from 'sweetalert2';

// Define an interface to prevent NG9 property errors
interface NavItem {
  label: string;
  link: string;
  icon: string;
}

@Component({
  selector: 'app-dashboard',
  standalone: true,
  imports: [CommonModule, RouterModule],
  templateUrl: './dashboard.component.html',
  styleUrls: ['./dashboard.component.css']
})
export class DashboardComponent implements OnInit {
  role = localStorage.getItem('role');
  activeAction: string | null = null;
  
  // Admin Items (Already had icons)
  adminItems: NavItem[] = [
    { label: 'Patient Dashboard', link: '/patients', icon: 'bi-people' },
    { label: 'Doctor Dashboard', link: '/admin/doctor-dashboard', icon: 'bi-person-badge' },
    { label: 'Medicine Dashboard', link: '/admin/medicine-dashboard', icon: 'bi-capsule' },
    { label: 'Contact Messages', link: '/admin/messages', icon: 'bi-envelope' },
    { label: 'All Appointments', link: '/admin/appointments', icon: 'bi-calendar-check' },
    { label: 'View Prescriptions', link: '/admin/prescriptions', icon: 'bi-file-earmark-medical' },
    { label: 'Bills', link: '/view-bills', icon: 'bi-receipt' },
    { label: 'Patient Reviews', link: '/admin/reviews', icon: 'bi-star' },
    { label: 'Add Health Package', link: '/admin/health-packages', icon: 'bi-plus-circle' },
    { label: 'View Health Packages', link: '/admin/health-packages/view', icon: 'bi-eye' },
    { label: 'Health Package Bookings', link: '/admin/health-package-bookings', icon: 'bi-journal-check' }
  ];

  // Fixed: Added icons for Doctor role
  doctorItems: NavItem[] = [
    { label: 'Appointments', link: '/appointments', icon: 'bi-calendar-event' },
    { label: 'Prescriptions', link: '/prescriptions', icon: 'bi-file-earmark-plus' },
  ];

  // Fixed: Added icons for Receptionist role
  receptionistItems: NavItem[] = [
    { label: 'Manage Appointments', link: '/appointments', icon: 'bi-calendar-check' },
    { label: 'Manage Patients', link: '/patients', icon: 'bi-people' },
    { label: 'Manage Bills', link: '/manage-bill', icon: 'bi-wallet2' },
    { label: 'Contact Messages', link: '/admin/messages', icon: 'bi-chat-dots' },
    { label: 'Health Package Bookings', link: '/admin/health-package-bookings', icon: 'bi-journal-medical' }
  ];
  
  // Fixed: Added icons for Patient role
  patientItems: NavItem[] = [
    { label: "Book Appointment", link: "/book-appointment", icon: "bi-plus-square" },
    { label: 'Appointments', link: '/patient/appointments', icon: 'bi-calendar2-week' },
    { label: 'Prescriptions', link: '/patient/prescriptions', icon: 'bi-prescription2' },
    { label: 'Bills', link: '/patient/bills', icon: 'bi-receipt-cutoff' }
  ];

  constructor(private router: Router) {}

  ngOnInit(): void {
    if (this.role === 'SUPER_ADMIN') {
      this.router.navigate(['/superadmin/dashboard']);
    }
  }

  openAction(actionType: string): void {
    this.activeAction = actionType;
  }

  closeAction(): void {
    this.activeAction = null;
  }

  onLogout(): void {
    Swal.fire({
      title: 'Logout?',
      text: "Are you sure you want to end your session?",
      icon: 'question',
      showCancelButton: true,
      confirmButtonColor: '#0d6efd',
      cancelButtonColor: '#6c757d',
      confirmButtonText: 'Yes, Logout',
      cancelButtonText: 'Stay'
    }).then((result) => {
      if (result.isConfirmed) {
        localStorage.clear();
        this.router.navigate(['/login']);
        
        const Toast = Swal.mixin({
          toast: true,
          position: 'top-end',
          showConfirmButton: false,
          timer: 2000,
          timerProgressBar: true
        });
        Toast.fire({
          icon: 'success',
          title: 'Logged out successfully'
        });
      }
    });
  }
}