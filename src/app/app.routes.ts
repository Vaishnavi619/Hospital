import { Routes } from '@angular/router';
import { PatientComponent } from './components/patient/patient.component';
import { DoctorComponent } from './components/doctor/doctor.component';
import { MedicineComponent } from './components/medicine/medicine.component';
import { AppointmentComponent } from './components/appointment/appointment.component';
import { PrescriptionComponent } from './components/prescription/prescription.component';

import { RegisterComponent } from './components/register/register.component';
import { LoginComponent } from './components/login/login.component';
import { DashboardComponent } from './components/dashboard/dashboard.component';
import { HomeComponent } from './home/home.component';
import { AdminDashboardComponent } from './admin/admin-dashboard/admin-dashboard.component';
import { DoctorListComponent } from './admin/doctor-list/doctor-list.component';
import { ScheduleAppointmentComponent } from './components/appointments/schedule-appointment/schedule-appointment.component';
import { ViewAppointmentComponent } from './components/appointments/view-appointments/view-appointments.component';
import { RegisterPatientComponent } from './components/patients/register-patient/register-patient.component';
import { ViewPatientsComponent } from './components/patients/view-patients/view-patients.component';
import { UpdatePatientComponent } from './components/patients/update-patient/update-patient.component';
import { UpdateAppointmentComponent } from './components/appointments/update-appointment/update-appointment.component';
import { ViewAppointmentsComponent } from './components/doctor/view-appointments/view-appointments.component';
import { CreatePrescriptionComponent } from './doctor/prescriptions/create-prescription/create-prescription.component';
import { ViewPrescriptionsComponent } from './doctor/prescriptions/view-prescriptions/view-prescriptions.component';
import { UpdatePrescriptionComponent } from './doctor/prescriptions/update-prescription/update-prescription.component';
import { DoctorDashboardComponent } from './admin/doctor-dashboard/doctor-dashboard.component';
import { RegisterDoctorComponent } from './admin/register-doctor/register-doctor.component';
import { ViewDoctorsComponent } from './admin/view-doctors/view-doctors.component';
import { UpdateDoctorComponent } from './admin/update-doctor/update-doctor.component';
import { MedicineDashboardComponent } from './admin/medicine-dashboard/medicine-dashboard.component';
import { AddMedicineComponent } from './admin/add-medicine/add-medicine.component';
import { ViewMedicinesComponent } from './admin/view-medicines/view-medicines.component';
import { UpdateMedicineComponent } from './admin/update-medicine/update-medicine.component';
import { GenerateBillComponent } from './components/bill/generate-bill/generate-bill.component';
import { ManageBillsComponent } from './components/bill/manage-bills/manage-bills.component';
import { UpdateBillComponent } from './components/bill/update-bill/update-bill.component';
import { ViewBillsComponent } from './components/bill/view-bills/view-bills.component';
import { AboutComponent } from './components/about.component';
import { ContactComponent } from './components/contact.component';
import { PatientViewAppointmentComponent } from './components/patient-view-appointment/patient-view-appointment.component';
import { PatientViewPrescriptionComponent } from './components/patient-view-prescription/patient-view-prescription.component';
import { PatientViewBillComponent } from './components/patient-view-bill/patient-view-bill.component';
import { VerifyOtpComponent } from './verify-otp/verify-otp.component';
import { SuperadminDashboardComponent } from './components/superadmin-dashboard/superadmin-dashboard.component';
import { ReportDashboardComponent } from './components/admin/report-dashboard/report-dashboard.component';
import { DoctorAvailabilityComponent } from './components/doctor-availability/doctor-availability.component';
import { BookAppointmentComponent } from './components/booking/book-appointment/book-appointment.component';
import { MessagesComponent } from './admin/messages/messages.component';
import { CardiologyDetailComponent } from './components/cardiology-detail/cardiology-detail.component';
import { OrthopedicsDetailComponent } from './components/orthopedics-detail/orthopedics-detail.component';
import { OncologyDetailComponent } from './components/oncology-detail/oncology-detail.component';
import { NeurologyDetailComponent } from './components/neurology-detail/neurology-detail.component';
import { GastroDetailComponent } from './components/gastro-detail/gastro-detail.component';
import { NephroUrologyDetailComponent } from './components/nephro-urology-detail/nephro-urology-detail.component';
import { HistoryAppointmentsComponent } from './components/appointments/history-appointments/history-appointments.component';
import { AdminViewReviewsComponent } from './components/admin-view-reviews/admin-view-reviews.component';
import { BookHealthPackageComponent } from './components/book-health-package/book-health-package.component';
import { HealthPackagesComponent } from './components/health-packages/health-packages.component';
import { AdminHealthPackageBookingsComponent } from './components/admin/admin-health-package-bookings/admin-health-package-bookings.component';
import { AddHealthPackageComponent } from './components/admin/add-health-package/add-health-package.component';
import { ViewHealthPackagesComponent } from './components/admin/view-health-packages/view-health-packages.component';
export const routes: Routes = [

  { path: '', component: HomeComponent },

  { path: 'patients', component: PatientComponent },
  {path:'doctors',component:DoctorComponent},
  { path: 'medicines', component: MedicineComponent },
   { path: 'appointments', component: AppointmentComponent },
   {path:'prescriptions', component:PrescriptionComponent},
   
    { path: 'register', component: RegisterComponent },
    { path: 'login', component: LoginComponent },
     { path: 'dashboard', component: DashboardComponent },
      { path: 'admin/dashboard', component: AdminDashboardComponent },
      { path: 'admin/doctor-list', component: DoctorListComponent },
      { path: 'appointments/schedule', component: ScheduleAppointmentComponent },
  { path: 'appointments/view', component: ViewAppointmentComponent },
   { path: 'register-patient', component: RegisterPatientComponent },
  { path: 'view-patients', component: ViewPatientsComponent },
  { path: 'update-patient/:patientId', component: UpdatePatientComponent },
  { path: 'update-appointment/:id', component:UpdateAppointmentComponent},
  { path: 'doctor/view-appointments', component: ViewAppointmentsComponent },
  { path: 'doctor/prescriptions',component: PrescriptionComponent},
{path: 'doctor/prescriptions/create',component: CreatePrescriptionComponent},
{ path: 'doctor/prescriptions/view',component: ViewPrescriptionsComponent},
{path: 'doctor/prescriptions/update/:prescriptionId',component: UpdatePrescriptionComponent},
{ path: 'admin/doctor-dashboard',component: DoctorDashboardComponent},
{path: 'admin/register-doctor',component: RegisterDoctorComponent},
{ path: 'admin/view-doctors',component: ViewDoctorsComponent},
{path: 'admin/update-doctor/:doctorId',component: UpdateDoctorComponent},
{ path: 'admin/medicine-dashboard',component: MedicineDashboardComponent,title: 'Medicine Dashboard'},
{path: 'admin/add-medicine',component: AddMedicineComponent,title: 'Add Medicine'},
{path: 'admin/view-medicines',component: ViewMedicinesComponent,title: 'View Medicines'},
{path: 'admin/update-medicine/:medicineId',component: UpdateMedicineComponent,title: 'Update Medicine'},
{path:'generate-bill',component:GenerateBillComponent},
{path:'manage-bill',component:ManageBillsComponent},
{path:'admin/update-bill/:billId',component:UpdateBillComponent},
{path:'view-bills',component:ViewBillsComponent},
{path:'about',component:AboutComponent},
{path:'contact',component:ContactComponent},
{
  path: 'patient/appointments',
  component: PatientViewAppointmentComponent
},
{
  path: 'patient/prescriptions',
  component: PatientViewPrescriptionComponent
},
{
  path: 'patient/bills',
  component: PatientViewBillComponent
},

  { path: 'verify-otp', component: VerifyOtpComponent },
  {path: 'superadmin/dashboard',
  component: SuperadminDashboardComponent},
  { path: 'admin/reports', component: ReportDashboardComponent },

  { path: 'doctor-availability/:id', component: DoctorAvailabilityComponent },
  

  {
  path: 'book-appointment',
  component: BookAppointmentComponent
},
{
  path: 'admin/messages',
  component: MessagesComponent
},
{
  path: 'admin/appointments',
  component: ViewAppointmentComponent
}

,{
  path: 'admin/prescriptions',
  component: ViewPrescriptionsComponent
}
,
{
  path: 'admin/view-bills',
  component: ViewBillsComponent
}
,
{ path: 'cardiology-detail', component: CardiologyDetailComponent },
{ path: 'orthopedics-detail', component: OrthopedicsDetailComponent },
{ path: 'oncology-detail', component: OncologyDetailComponent },
{ path: 'neurology-detail', component: NeurologyDetailComponent },
{ path: 'gastro-detail', component: GastroDetailComponent },

{ path: 'nephro-urology-detail', component: NephroUrologyDetailComponent },
{
  path: 'appointments/history',
  component: HistoryAppointmentsComponent
},
{
  path: 'admin/reviews',
  component: AdminViewReviewsComponent
},
{ path: 'health-packages', component: HealthPackagesComponent },
 // { path: 'book-health-package', component: BookHealthPackageComponent },
  {
  path: 'admin/health-package-bookings',
  component: AdminHealthPackageBookingsComponent
},
{ path: 'book-health-package/:id', component: BookHealthPackageComponent },
{
    path: 'admin/health-packages',
    component: AddHealthPackageComponent
  },
  {
  path: 'admin/health-packages/view',
  component: ViewHealthPackagesComponent
}



];
