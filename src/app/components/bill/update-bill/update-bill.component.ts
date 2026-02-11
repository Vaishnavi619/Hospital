import { Component, OnInit } from '@angular/core';
import { ActivatedRoute, Router } from '@angular/router';
import { FormBuilder, FormGroup, FormsModule, ReactiveFormsModule, Validators } from '@angular/forms';
import { BillService } from '../../../services/bill.service';
import { CommonModule } from '@angular/common';
import { BackButtonComponent } from '../../shared/back-button/back-button.component';
import Swal from 'sweetalert2'; // ✅ Added SweetAlert2

@Component({
  selector: 'app-update-bill',
  templateUrl: './update-bill.component.html',
  styleUrls: ['./update-bill.component.css'],
  standalone: true,
  imports: [FormsModule, ReactiveFormsModule, CommonModule, BackButtonComponent]
})
export class UpdateBillComponent implements OnInit {
  billForm!: FormGroup;
  billId!: number;

  constructor(
    private route: ActivatedRoute,
    private fb: FormBuilder,
    private billService: BillService,
    private router: Router
  ) {}

  ngOnInit(): void {
    // ✅ Build the form with validation
    this.billForm = this.fb.group({
      consultationFee: ['', [Validators.required, Validators.min(1)]]
    });

    // ✅ Get billId from URL and fetch existing bill
    this.billId = this.route.snapshot.params['billId'];
    
    // Show a small loader while fetching
    this.billService.getBillById(this.billId).subscribe({
      next: (res) => {
        const bill = res.data;
        this.billForm.patchValue({
          consultationFee: bill.consultationFee
        });
      },
      error: (err) => {
        console.error('Error fetching bill:', err);
        Swal.fire({
          icon: 'error',
          title: 'Load Failed',
          text: 'Failed to load bill data. Please try again later.',
          confirmButtonColor: '#3b82f6'
        });
      }
    });
  }

  updateBill(): void {
    if (this.billForm.invalid) {
      return;
    }

    // Confirmation Dialog before updating
    Swal.fire({
      title: 'Update Fee?',
      text: "This will modify the financial record for this patient.",
      icon: 'question',
      showCancelButton: true,
      confirmButtonColor: '#198754',
      cancelButtonColor: '#6c757d',
      confirmButtonText: 'Yes, update it!'
    }).then((result) => {
      if (result.isConfirmed) {
        
        // Show loading state
        Swal.fire({
          title: 'Processing...',
          didOpen: () => { Swal.showLoading(); }
        });

        const updatedBill = {
          consultationFee: this.billForm.value.consultationFee
        };

        this.billService.updateBill(this.billId, updatedBill).subscribe({
          next: () => {
            Swal.fire({
              icon: 'success',
              title: 'Updated!',
              text: 'Bill updated successfully!',
              timer: 1500,
              showConfirmButton: false
            }).then(() => {
              this.router.navigate(['/view-bills']);
            });
          },
          error: (err) => {
            console.error('Update error:', err);
            Swal.fire({
              icon: 'error',
              title: 'Update Failed',
              text: 'Failed to update bill. Please check your connection.',
              confirmButtonColor: '#3b82f6'
            });
          }
        });
      }
    });
  }
}