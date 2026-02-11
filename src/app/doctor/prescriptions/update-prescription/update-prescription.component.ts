import { Component, OnInit } from '@angular/core';
import { ActivatedRoute, Router } from '@angular/router';
import {
  FormArray,
  FormBuilder,
  FormGroup,
  Validators,
  ReactiveFormsModule
} from '@angular/forms';
import { HttpClient, HttpClientModule } from '@angular/common/http';
import { CommonModule } from '@angular/common';
import { NgSelectModule } from '@ng-select/ng-select';
import { BackButtonComponent } from '../../../components/shared/back-button/back-button.component';
import Swal from 'sweetalert2'; // ✅ Added SweetAlert2

@Component({
  selector: 'app-update-prescription',
  standalone: true,
  imports: [
    CommonModule,
    ReactiveFormsModule,
    HttpClientModule,
    NgSelectModule,
    BackButtonComponent
  ],
  templateUrl: './update-prescription.component.html',
  styleUrls: ['./update-prescription.component.css']
})
export class UpdatePrescriptionComponent implements OnInit {

  prescriptionForm!: FormGroup;
  prescriptionId!: number;
  medicineList: any[] = [];

  constructor(
    private route: ActivatedRoute,
    private fb: FormBuilder,
    private http: HttpClient,
    private router: Router
  ) {}

  // ---------------- INIT ----------------
  ngOnInit(): void {
    this.prescriptionId = Number(this.route.snapshot.params['prescriptionId']);

    this.prescriptionForm = this.fb.group({
      diagnosis: ['', Validators.required],
      date: ['', Validators.required],
      medicines: this.fb.array([])
    });

    this.loadMedicines();
    this.loadPrescription();
  }

  get medicines(): FormArray {
    return this.prescriptionForm.get('medicines') as FormArray;
  }

  // ---------------- LOAD MEDICINES ----------------
  loadMedicines(): void {
    this.http.get<any>('http://localhost:8081/api/medicines').subscribe({
      next: res => this.medicineList = res.data || res,
      error: err => {
        console.error('Error fetching medicines', err);
        Swal.fire({ icon: 'error', title: 'Load Error', text: 'Failed to fetch medicine database.', confirmButtonColor: '#3b82f6' });
      }
    });
  }

  // ---------------- LOAD PRESCRIPTION ----------------
  loadPrescription(): void {
    this.http
      .get<any>(`http://localhost:8081/api/prescriptions/${this.prescriptionId}`)
      .subscribe({
        next: res => {
          const p = res.data;

          this.prescriptionForm.patchValue({
            diagnosis: p.diagnosis,
            date: p.date
          });

          const meds = p.medicinesJson
            ? JSON.parse(p.medicinesJson)
            : [];

          meds.forEach((m: any) => {
            const group = this.createMedicineGroup(m);
            this.medicines.push(group);
          });
        },
        error: err => {
          console.error('Error loading prescription', err);
          Swal.fire({ icon: 'error', title: 'Error', text: 'Could not load the existing prescription details.', confirmButtonColor: '#3b82f6' });
        }
      });
  }

  // ---------------- CREATE MEDICINE GROUP ----------------
  createMedicineGroup(med?: any): FormGroup {

    const group = this.fb.group({
      medicineId: [med?.medicineId || '', Validators.required],
      medicineName: [med?.medicineName || ''],
      dosage: [med?.dosage || '', Validators.required],

      morning: [med?.morning || false],
      afternoon: [med?.afternoon || false],
      night: [med?.night || false],

      durationDays: [
        med?.durationDays || 1,
        [Validators.required, Validators.min(1)]
      ],

      quantity: [{ value: med?.quantity || 0, disabled: true }]
    });

    // 🔥 auto-calc quantity (same as create)
    group.valueChanges.subscribe(() => {
      this.calculateQuantityFromGroup(group);
    });

    return group;
  }

  // ---------------- QUANTITY CALC ----------------
  calculateQuantityFromGroup(group: FormGroup): void {

    const morning = group.get('morning')?.value;
    const afternoon = group.get('afternoon')?.value;
    const night = group.get('night')?.value;
    const duration = Number(group.get('durationDays')?.value) || 0;

    const timesPerDay =
      (morning ? 1 : 0) +
      (afternoon ? 1 : 0) +
      (night ? 1 : 0);

    const quantity = timesPerDay * duration;

    group.patchValue(
      { quantity },
      { emitEvent: false }
    );
  }

  // ---------------- ADD / REMOVE ----------------
  addMedicine(): void {
    this.medicines.push(this.createMedicineGroup());
  }

  removeMedicine(index: number): void {
    if (this.medicines.length > 1) {
      this.medicines.removeAt(index);
    } else {
      Swal.fire({ icon: 'warning', title: 'Action Not Allowed', text: 'A prescription must have at least one medicine.', confirmButtonColor: '#3b82f6' });
    }
  }

  // ---------------- MEDICINE SELECT ----------------
  onMedicineSelected(index: number): void {
    const medId = this.medicines.at(index).get('medicineId')?.value;
    if (!medId) return;

    this.http
      .get<any>(`http://localhost:8081/api/medicines/${medId}`)
      .subscribe({
        next: res => {
          const med = res.data || res;
          this.medicines.at(index).patchValue({
            medicineName: med.name
          });
        }
      });
  }

  // ---------------- SUBMIT ----------------
  onSubmit(): void {

    if (this.prescriptionForm.invalid) {
      Swal.fire({ icon: 'warning', title: 'Validation Error', text: 'Please ensure all fields are filled correctly before updating.', confirmButtonColor: '#3b82f6' });
      return;
    }

    const payload = {
      diagnosis: this.prescriptionForm.value.diagnosis,
      date: this.prescriptionForm.value.date,
      medicinesJson: JSON.stringify(
        this.prescriptionForm.getRawValue().medicines
      )
    };

    Swal.fire({
      title: 'Update Prescription?',
      text: "Changes made to this record will be saved.",
      icon: 'question',
      showCancelButton: true,
      confirmButtonColor: '#1e3a8a', // CityCare Blue
      cancelButtonColor: '#6c757d',
      confirmButtonText: 'Yes, update it!'
    }).then((result) => {
      if (result.isConfirmed) {
        // Show Loading Overlay
        Swal.fire({
          title: 'Updating Record...',
          allowOutsideClick: false,
          didOpen: () => { Swal.showLoading(); }
        });

        this.http
          .put(
            `http://localhost:8081/api/prescriptions/${this.prescriptionId}`,
            payload
          )
          .subscribe({
            next: () => {
              Swal.fire({
                icon: 'success',
                title: 'Record Updated!',
                text: 'The prescription has been successfully updated.',
                timer: 2000,
                showConfirmButton: false
              }).then(() => {
                this.router.navigate(['/doctor/prescriptions/view']);
              });
            },
            error: err => {
              console.error(err);
              Swal.fire({ icon: 'error', title: 'Update Failed', text: 'Something went wrong while saving the changes.', confirmButtonColor: '#3b82f6' });
            }
          });
      }
    });
  }
}