import { Component, OnInit } from '@angular/core';
import { HealthPackageService } from '../../services/health-package.service';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';

@Component({
  selector: 'app-health-packages',
  standalone: true,
  imports: [CommonModule, FormsModule],
  templateUrl: './health-packages.component.html',
  styleUrls: ['./health-packages.component.css']
})
export class HealthPackagesComponent implements OnInit {

  packages: any[] = [];

  successMessage = '';

  booking: {
  patientName: string;
  email: string;
  phone: string;
  healthPackageId: number;
} = {
  patientName: '',
  email: '',
  phone: '',
  healthPackageId: 0   // ✅ number ONLY
};


  constructor(private healthPackageService: HealthPackageService) {}

  ngOnInit(): void {
    this.loadPackages();
  }

  loadPackages(): void {
    this.healthPackageService.getAllPackages().subscribe({
      next: (data) => this.packages = data,
      error: (err) => console.error(err)
    });
  }

  submitBooking(): void {

  if (this.booking.healthPackageId === 0) {
    this.successMessage = 'Please select a health package';
    return;
  }

  this.healthPackageService.bookPackage(this.booking).subscribe({
    next: () => {
      this.successMessage = 'Booking done successfully';

      // reset form safely
      this.booking = {
        patientName: '',
        email: '',
        phone: '',
        healthPackageId: 0
      };
    },
    error: () => {
      this.successMessage = 'Booking failed. Please try again.';
    }
  });
}

}
