import { Component, OnInit } from '@angular/core';
import { CommonModule } from '@angular/common'; 
import { Router, RouterModule } from '@angular/router';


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
  adminItems = [
    { label: 'Patient Dashboard', link: '/patients' },
    { label: 'Doctor Dashboard', link: '/admin/doctor-dashboard' },
    { label: 'Medicine Dashboard', link: '/admin/medicine-dashboard' },
  ];

  doctorItems = [
    { label: 'Appointments', link: '/appointments' },
    { label: 'Prescriptions', link: '/prescriptions' },
  ];

  receptionistItems = [
    { label: 'Manage Appointments', link: '/appointments' },
    { label: 'Manage Patients', link: '/patients' },
    { label: 'Manage Bills', link: '/manage-bill' },
  ];
  
  patientItems = [
    { label: "Book Appointment", link: "/book-appointment" },
    { label: 'Appointments', link: '/patient/appointments' },
    { label: 'Prescriptions', link: '/patient/prescriptions' },
    { label: 'Bills', link: '/patient/bills' }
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
  // This fixes the [ERROR] NG9: Property 'onLogout' does not exist
  onLogout(): void {
    localStorage.clear(); // Clear session
    this.router.navigate(['/login']); // Go back to login
  }
}