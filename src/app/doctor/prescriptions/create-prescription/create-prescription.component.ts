import { Component, OnInit } from '@angular/core';
import { FormArray, FormBuilder, FormGroup, ReactiveFormsModule, Validators } from '@angular/forms';
import { PrescriptionService } from '../../../services/prescription.service';
import { MedicineService } from '../../../services/medicine.service';
import { ActivatedRoute, Router } from '@angular/router';
import { CommonModule, NgFor } from '@angular/common';
import { BackButtonComponent } from '../../../components/shared/back-button/back-button.component';

@Component({
  selector: 'app-create-prescription',
  templateUrl: './create-prescription.component.html',
  styleUrls: ['./create-prescription.component.css'],
  imports: [CommonModule, BackButtonComponent, NgFor, ReactiveFormsModule]
})
export class CreatePrescriptionComponent implements OnInit {

  prescriptionForm!: FormGroup;
  appointmentId!: number;
  allMedicines: any[] = [];

  constructor(
    private fb: FormBuilder,
    private prescriptionService: PrescriptionService,
    private medicineService: MedicineService,
    private route: ActivatedRoute,
    private router: Router
  ) {}

  ngOnInit(): void {
    // read appointmentId from query params first, fall back to route params
const qId = this.route.snapshot.queryParamMap.get('appointmentId');
const pId = this.route.snapshot.paramMap.get('appointmentId');
this.appointmentId = Number(qId ?? pId ?? 0);
console.log('create-prescription: appointmentId=', this.appointmentId);


    // Initialize form
    this.prescriptionForm = this.fb.group({
      diagnosis: ['', Validators.required],
      advice: ['', Validators.required],
      date: [new Date().toISOString().substring(0, 10), Validators.required],
      medicines: this.fb.array([])
    });

    // Load medicines for dropdown
    this.loadMedicines();

    // Add one default medicine row
    this.addMedicine();
  }

  get medicines(): FormArray {
    return this.prescriptionForm.get('medicines') as FormArray;
  }

  addMedicine(): void {
    const medicineGroup = this.fb.group({
      medicationName: ['', Validators.required], // this will hold medicineId
      dosage: ['', Validators.required],
      frequency: ['', Validators.required],
      morning: [false],
      noon: [false],
      evening: [false],
      specialInstructions: [''],
      myNotes: [''],
      medicinePrice: [0, [Validators.required, Validators.min(0)]]
    });

    this.medicines.push(medicineGroup);
  }

  removeMedicine(index: number): void {
    this.medicines.removeAt(index);
  }

  loadMedicines(): void {
    this.medicineService.getAllMedicines().subscribe({
      next: (res: any) => {
        console.log('Medicines API Response:', res);
        if (Array.isArray(res)) {
          this.allMedicines = res.map((med: any) => ({
            medicineId: med.medicineId,
            name: med.name,
            price: med.price
          }));
          console.log('Mapped allMedicines:', this.allMedicines);
        } else {
          console.error('Unexpected response structure:', res);
        }
      },
      error: err => {
        console.error('Error loading medicines', err);
        alert('Failed to load medicines for dropdown');
      }
    });
  }

  savePrescription(): void {
    if (this.prescriptionForm.invalid) {
      alert('Please fill all required fields.');
      return;
    }

    const formData = this.prescriptionForm.value;

    const payload = {
      appointmentId: this.appointmentId,
      diagnosis: formData.diagnosis,
      advice: formData.advice,
      date: formData.date,
      medicines: formData.medicines.map((m: any) => ({
        medicineId: m.medicationName,   // Pass selected medicineId
        dosage: m.dosage,
        frequency: m.frequency,
        morning: m.morning,
        noon: m.noon,
        evening: m.evening,
        specialInstructions: m.specialInstructions,
        myNotes: m.myNotes,
        medicinePrice: m.medicinePrice
      }))
    };

this.prescriptionService.createPrescription(this.appointmentId, payload).subscribe(
  (raw: any) => {
    console.log('Raw server response (text):', raw);

    // Try to parse JSON safely
    try {
      const parsed = typeof raw === 'string' ? JSON.parse(raw) : raw;
      console.log('Parsed response:', parsed);
       alert('Prescription saved successfully!');
    this.router.navigate(['/doctor/prescriptions/view']);
    } catch (e) {
      console.error('Response is not valid JSON:', e);
    }
  },
  (err: any) => {
    console.error('HTTP error (post):', err);
  }
);


  }
}
