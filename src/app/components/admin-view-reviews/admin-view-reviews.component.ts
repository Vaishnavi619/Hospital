import { Component, OnInit } from '@angular/core';
import { CommonModule } from '@angular/common';
import { HttpClient } from '@angular/common/http';
import { BackButtonComponent } from '../shared/back-button/back-button.component';
import Swal from 'sweetalert2'; // ✅ Added SweetAlert2

@Component({
  selector: 'app-admin-view-reviews',
  standalone: true,
  imports: [CommonModule, BackButtonComponent],
  templateUrl: './admin-view-reviews.component.html',
  styleUrls: ['./admin-view-reviews.component.css']
})
export class AdminViewReviewsComponent implements OnInit {

  reviews: any[] = [];

  constructor(private http: HttpClient) {}

  ngOnInit(): void {
    this.loadReviews();
  }

  // ✅ Load pending reviews
  loadReviews() {
    this.http.get<any>('http://localhost:8081/api/reviews/pending')
      .subscribe({
        next: (res) => {
          this.reviews = res;
        },
        error: () => {
          // ✅ Replaced alert with SweetAlert
          Swal.fire({
            icon: 'error',
            title: 'Load Failed',
            text: 'Failed to load pending reviews. Please check the server connection.',
            confirmButtonColor: '#3b82f6'
          });
        }
      });
  }

  // ✅ Approve
  approve(id: number) {
    // Show a small processing loader
    Swal.fire({
      title: 'Processing Approval...',
      allowOutsideClick: false,
      didOpen: () => {
        Swal.showLoading();
      }
    });

    this.http.put(
      `http://localhost:8081/api/reviews/${id}/approve`,
      {},
      { responseType: 'text' }
    ).subscribe({
      next: (res) => {
        // ✅ Close loader and show success toast
        Swal.fire({
          icon: 'success',
          title: 'Approved!',
          text: res,
          timer: 2000,
          showConfirmButton: false,
          timerProgressBar: true
        });
        this.loadReviews();
      },
      error: () => {
        // ✅ Replaced alert with error modal
        Swal.fire({
          icon: 'error',
          title: 'Approval Failed',
          text: 'Something went wrong while approving this review.',
          confirmButtonColor: '#ef4444'
        });
      }
    });
  }


  // ✅ Reject
  reject(id: number) {
    // ✅ Added a confirmation dialog before rejection
    Swal.fire({
      title: 'Are you sure?',
      text: "This review will be permanently rejected.",
      icon: 'warning',
      showCancelButton: true,
      confirmButtonColor: '#ef4444',
      cancelButtonColor: '#6c757d',
      confirmButtonText: 'Yes, Reject it!',
      reverseButtons: true
    }).then((result) => {
      if (result.isConfirmed) {
        
        this.http.put(
          `http://localhost:8081/api/reviews/${id}/reject`,
          {}
        ).subscribe({
          next: () => {
            Swal.fire({
              icon: 'success',
              title: 'Rejected',
              text: 'Review has been successfully rejected.',
              timer: 1500,
              showConfirmButton: false
            });
            this.loadReviews();
          },
          error: () => {
             Swal.fire('Error', 'Rejection failed. Please try again.', 'error');
          }
        });
      }
    });
  }

}