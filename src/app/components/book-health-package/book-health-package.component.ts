import { Component, OnInit } from '@angular/core';
import { ActivatedRoute, Router } from '@angular/router';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { HealthPackageService } from '../../services/health-package.service';
import Swal from 'sweetalert2'; // ✅ Added SweetAlert2

@Component({
  selector: 'app-book-health-package',
  standalone: true,
  imports: [CommonModule, FormsModule],
  templateUrl: './book-health-package.component.html'
})
export class BookHealthPackageComponent implements OnInit {

  packageId!: number;

  booking = {
    patientName: '',
    email: '',
    phone: '',
    healthPackageId: 0
  };

  constructor(
    private route: ActivatedRoute,
    private router: Router,
    private healthPackageService: HealthPackageService
  ) {}

  ngOnInit(): void {
    this.packageId = Number(this.route.snapshot.paramMap.get('id'));
    this.booking.healthPackageId = this.packageId;
  }

  submitBooking(): void {
    // ✅ Added Loading State
    Swal.fire({
      title: 'Processing Booking...',
      text: 'Please wait while we secure your slot.',
      allowOutsideClick: false,
      didOpen: () => {
        Swal.showLoading();
      }
    });

    this.healthPackageService.bookPackage(this.booking)
      .subscribe({
        next: () => {
          // ✅ Replaced alert with Success SweetAlert
          Swal.fire({
            icon: 'success',
            title: 'Booking Confirmed!',
            text: 'Your health package booking has been submitted successfully.',
            timer: 2000,
            showConfirmButton: false,
            timerProgressBar: true
          }).then(() => {
            this.router.navigate(['/booking-success']);
          });
        },
        error: (err) => {
          console.error(err);
          // ✅ Added Error SweetAlert
          Swal.fire({
            icon: 'error',
            title: 'Booking Failed',
            text: 'Something went wrong. Please try again later.',
            confirmButtonColor: '#d33'
          });
        }
      });
  }
}