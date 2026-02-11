import { Component, OnInit } from '@angular/core';
import { FormBuilder, FormGroup, FormsModule, ReactiveFormsModule, Validators } from '@angular/forms';
import { MedicineService } from '../../services/medicine.service';
import { CommonModule } from '@angular/common';
import { BackButtonComponent } from '../../components/shared/back-button/back-button.component';
import { Router } from '@angular/router';
import Swal from 'sweetalert2'; // ✅ Added SweetAlert2

@Component({
  selector: 'app-add-medicine',
  standalone: true,
  templateUrl: './add-medicine.component.html',
  styleUrls: ['./add-medicine.component.css'],
  imports: [CommonModule, ReactiveFormsModule, FormsModule, BackButtonComponent]
})
export class AddMedicineComponent implements OnInit {
  medicineForm!: FormGroup;

  constructor(
    private fb: FormBuilder, 
    private medicineService: MedicineService, 
    private router: Router
  ) {}

  ngOnInit(): void {
    this.medicineForm = this.fb.group({
      name: ['', Validators.required],
      price: ['', [Validators.required, Validators.pattern('^[1-9][0-9]*$')]],
      isDiscontinued: [false, Validators.required],
      manufacturerName: ['', Validators.required],
      type: ['', Validators.required],
      packSizeLabel: ['', Validators.required],
      shortComposition1: ['', Validators.required],
      shortComposition2: ['']
    });
  }

  allowOnlyDigits(event: KeyboardEvent) {
    if (!/[0-9]/.test(event.key)) {
      event.preventDefault();
    }
  }

  onSubmit() {
    if (this.medicineForm.valid) {
      // ✅ Show loading state
      Swal.fire({
        title: 'Saving...',
        text: 'Adding medicine to inventory',
        allowOutsideClick: false,
        didOpen: () => { Swal.showLoading(); }
      });

      this.medicineService.addMedicine(this.medicineForm.value).subscribe({
        next: (res) => {
          // ✅ Success SweetAlert
          Swal.fire({
            icon: 'success',
            title: 'Inventory Updated!',
            text: 'Medicine added successfully.',
            timer: 2000,
            showConfirmButton: false
          }).then(() => {
            this.medicineForm.reset({ isDiscontinued: false });
            this.router.navigate(['/admin/view-medicines']);
          });
        },
        error: (err) => {
          console.error(err);
          // ✅ Error SweetAlert
          Swal.fire({
            icon: 'error',
            title: 'Process Failed',
            text: 'Could not add medicine. Please check the network.',
            confirmButtonColor: '#0d6efd'
          });
        }
      });
    }
  }
}