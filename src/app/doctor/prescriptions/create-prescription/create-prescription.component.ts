import { Component, OnInit } from '@angular/core';
import { FormArray, FormBuilder, FormGroup, ReactiveFormsModule, Validators } from '@angular/forms';
import { ActivatedRoute, Router } from '@angular/router';
import { PrescriptionService } from '../../../services/prescription.service';
import { MedicineService } from '../../../services/medicine.service';
import { CommonModule } from '@angular/common';
import { HttpClientModule } from '@angular/common/http';
import { NgSelectModule } from '@ng-select/ng-select';
import Swal from 'sweetalert2'; // ✅ Added SweetAlert2

@Component({
  selector: 'app-create-prescription',
  standalone: true,
  imports: [
    CommonModule,
    ReactiveFormsModule,
    HttpClientModule,
    NgSelectModule
  ],
  templateUrl: './create-prescription.component.html',
  styleUrls: ['./create-prescription.component.css']
})
export class CreatePrescriptionComponent implements OnInit {

  prescriptionForm!: FormGroup;
  medicineList: any[] = [];
  appointmentId!: number;

  constructor(
    private fb: FormBuilder,
    private prescriptionService: PrescriptionService,
    private medicineService: MedicineService,
    private route: ActivatedRoute,
    private router: Router
  ) {}

  ngOnInit(): void {
    this.appointmentId = Number(this.route.snapshot.queryParamMap.get('appointmentId'));

    this.prescriptionForm = this.fb.group({
      diagnosis: ['', Validators.required],
      date: [new Date().toISOString().substring(0, 10)],
      medicines: this.fb.array([])
    });

    this.loadMedicines();
    this.addMedicine();
  }

  get medicines(): FormArray {
    return this.prescriptionForm.get('medicines') as FormArray;
  }

  addMedicine() {
    const group = this.fb.group({
      medicineId: ['', Validators.required],
      medicineName: [''],
      dosage: ['', Validators.required],
      morning: [false],
      noon: [false],
      evening: [false],
      durationDays: [1, [Validators.required, Validators.min(1)]],
      quantity: [0, Validators.required]
    });

    group.valueChanges.subscribe(() => this.calculateQuantity(group));
    this.medicines.push(group);
  }

  removeMedicine(index: number) {
    if (this.medicines.length > 1) {
      this.medicines.removeAt(index);
    } else {
      Swal.fire({
        icon: 'warning',
        title: 'Requirement',
        text: 'At least one medicine is required in a prescription.',
        confirmButtonColor: '#3b82f6'
      });
    }
  }

  loadMedicines() {
    this.medicineService.getAllMedicines().subscribe({
      next: res => this.medicineList = res,
      error: err => {
        console.error(err);
        Swal.fire({
          icon: 'error',
          title: 'Load Error',
          text: 'Failed to load medicine list.',
          confirmButtonColor: '#3b82f6'
        });
      }
    });
  }

  onMedicineSelected(index: number) {
    const medId = this.medicines.at(index).get('medicineId')?.value;
    if (!medId) return;

    this.medicineService.getMedicineById(medId).subscribe(res => {
      this.medicines.at(index).patchValue({
        medicineName: res.data?.name || res.name
      });
    });
  }

  calculateQuantity(group: FormGroup) {
    const m = group.get('morning')?.value ? 1 : 0;
    const n = group.get('noon')?.value ? 1 : 0;
    const e = group.get('evening')?.value ? 1 : 0;
    const days = group.get('durationDays')?.value || 0;

    group.get('quantity')?.setValue((m + n + e) * days, { emitEvent: false });
  }

  onSubmit() {
    if (this.prescriptionForm.invalid) {
      Swal.fire({
        icon: 'warning',
        title: 'Incomplete Form',
        text: 'Please fill in the diagnosis and all medicine details.',
        confirmButtonColor: '#3b82f6'
      });
      return;
    }

    const payload = {
      diagnosis: this.prescriptionForm.value.diagnosis,
      date: this.prescriptionForm.value.date,
      medicines: this.prescriptionForm.getRawValue().medicines
    };

    Swal.fire({
      title: 'Confirm Prescription',
      text: "Are you sure you want to save this prescription?",
      icon: 'question',
      showCancelButton: true,
      confirmButtonColor: '#1e3a8a',
      cancelButtonColor: '#6c757d',
      confirmButtonText: 'Yes, Create it!'
    }).then((result) => {
      if (result.isConfirmed) {
        // Show loading
        Swal.fire({
          title: 'Saving...',
          didOpen: () => { Swal.showLoading(); }
        });

        this.prescriptionService.createPrescription(this.appointmentId, payload)
          .subscribe({
            next: () => {
              Swal.fire({
                icon: 'success',
                title: 'Success!',
                text: 'Prescription created successfully',
                timer: 2000,
                showConfirmButton: false
              }).then(() => {
                this.router.navigate(['/doctor/prescriptions/view']);
              });
            },
            error: () => {
              Swal.fire({
                icon: 'error',
                title: 'Error',
                text: 'Failed to create prescription. Please try again.',
                confirmButtonColor: '#3b82f6'
              });
            }
          });
      }
    });
  }

  goBack() {
    this.router.navigate(['/doctor/prescriptions/view']);
  }
}