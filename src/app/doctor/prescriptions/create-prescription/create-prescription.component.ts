import { Component, OnInit } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormArray, FormBuilder, FormGroup, ReactiveFormsModule, Validators } from '@angular/forms';
import { Router, ActivatedRoute } from '@angular/router';
import { PrescriptionService } from '../../../services/prescription.service';
import { MedicineService } from '../../../services/medicine.service';
import { HttpClientModule } from '@angular/common/http';
import { NgSelectModule } from '@ng-select/ng-select';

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
    private router: Router,
    private route: ActivatedRoute
  ) {}

  ngOnInit(): void {
  // ✅ Read appointmentId from query parameter (?appointmentId=1)
  this.route.queryParamMap.subscribe(params => {
    this.appointmentId = Number(params.get('appointmentId')) || 0;
    console.log('✅ Appointment ID =', this.appointmentId);
  });

  // ✅ Create the form
  this.prescriptionForm = this.fb.group({
    diagnosis: ['', Validators.required],
    date: [new Date().toISOString().substring(0, 10), Validators.required],
    medicines: this.fb.array([])
  });

  this.loadMedicines();
  this.addMedicine();
}


  // Getter for medicines form array
  get medicines(): FormArray {
    return this.prescriptionForm.get('medicines') as FormArray;
  }

  // Add a new medicine row
  addMedicine() {
    const medGroup = this.fb.group({
      medicineId: ['', Validators.required],
      medicineName: [''],
     dosage: ['', [Validators.required, Validators.min(1), Validators.max(30)]],
      morning: [false],
      afternoon: [false],
      night: [false],
      price: []
    });
    this.medicines.push(medGroup);
  }

  // Remove medicine row
  removeMedicine(index: number) {
    this.medicines.removeAt(index);
  }

  // Load all medicines from backend for dropdown
  loadMedicines() {
    this.medicineService.getAllMedicines().subscribe({
      next: (data) => {
        this.medicineList = data;
      },
      error: (err) => console.error('Error loading medicines:', err)
    });
  }

 onMedicineSelected(index: number) {

  const medId = this.medicines.at(index).get('medicineId')?.value;

  if (!medId) return;

  this.medicineService.getMedicineById(medId).subscribe({
    next: (res) => {

      const medicine = res.data ?? res;
      const price = medicine.price ?? medicine.medicinePrice ?? 0;

      this.medicines.at(index).patchValue({
        medicineName: medicine.name,
        price: price
      });
    },

    error: () => {
      this.medicines.at(index).patchValue({
        medicineName: '',
        price: 0
      });
    }
  });
}





  // Submit form
 onSubmit() {
  if (this.prescriptionForm.invalid) {
    alert('Please fill all fields!');
    return;
  }

  const payload = {
    diagnosis: this.prescriptionForm.value.diagnosis,
    date: this.prescriptionForm.value.date,
    medicines: this.prescriptionForm.getRawValue().medicines
  };

  console.log('Submitting prescription for appointment:', this.appointmentId);

  this.prescriptionService.createPrescription(this.appointmentId, payload)
    .subscribe({
      next: (res) => {
        alert('✅ Prescription created successfully!');
        this.router.navigate(['/doctor/prescriptions/view']);
      },
      error: (err) => {
        console.error('❌ Error creating prescription:', err);
        alert('Failed to save prescription');
      }
    });
}


  goBack() {
    this.router.navigate(['/doctor/prescriptions/view']);
  }
}
