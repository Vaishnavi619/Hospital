import { Component, OnInit } from '@angular/core';
import { AdminHealthPackageService } from '../../../services/admin-health-package.service';
import { CommonModule } from '@angular/common';

@Component({
  standalone: true,
  imports: [CommonModule],
  selector: 'app-admin-health-package-bookings',
  templateUrl: './admin-health-package-bookings.component.html'
})
export class AdminHealthPackageBookingsComponent implements OnInit {

  bookings: any[] = [];

  constructor(private adminService: AdminHealthPackageService) {}

  ngOnInit(): void {
    this.loadBookings();
  }

  loadBookings(): void {
    this.adminService.getAllBookings().subscribe({
      next: (data) => this.bookings = data,
      error: (err) => console.error(err)
    });
  }

  approveBooking(id: number): void {
    this.adminService.approveBooking(id).subscribe(() => {
      this.loadBookings();
    });
  }

  rejectBooking(id: number): void {
    this.adminService.rejectBooking(id).subscribe(() => {
      this.loadBookings();
    });
  }
}
