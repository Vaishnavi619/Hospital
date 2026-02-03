import { Injectable } from '@angular/core';
import { HttpClient, HttpHeaders } from '@angular/common/http';
import { Observable } from 'rxjs';
import { Prescription } from '../models/Prescription';

@Injectable({
  providedIn: 'root'
})
export class PrescriptionService {
  private baseUrl = 'http://localhost:8081/api/prescriptions';

  constructor(private http: HttpClient) {}

 createPrescription(appointmentId: number, data: any): Observable<any> {
  return this.http.post(`${this.baseUrl}/${appointmentId}`, data);
}

 
  // fallback if backend supports POST /api/prescriptions (without appointment)
  createPrescriptionWithoutAppointment(prescriptionData: any): Observable<any> {
    return this.http.post<any>(this.baseUrl, prescriptionData);
  }
getPrescriptionsForLoggedInDoctor(): Observable<any> {
  return this.http.get('http://localhost:8081/api/prescriptions/doctor/view-prescriptions');
}


getPrescriptionsForLoggedInPatient(): Observable<any> {
  return this.http.get('http://localhost:8081/api/prescriptions/patient/view-prescriptions');
}


  // ✅ Get all prescriptions
getAllPrescriptions(): Observable<{ message: string; statuscode: number; data: Prescription[] }> {
  return this.http.get<{ message: string; statuscode: number; data: Prescription[] }>(
    'http://localhost:8081/api/prescriptions',
    {
      headers: new HttpHeaders({
        Authorization: `Bearer ${localStorage.getItem('token')}`,
      }),
    }
  );
}

}
