import { Injectable } from '@angular/core';
import { HttpClient, HttpHeaders } from '@angular/common/http';
import { Observable } from 'rxjs';
import { Appointment } from '../models/appointment'; // ✅ Import Appointment model

@Injectable({
  providedIn: 'root'
})
export class AppointmentService {
  private baseUrl = 'http://localhost:8081/api/appointments';

  constructor(private http: HttpClient) {}

  // ✅ Auth headers for secured API
  private getAuthHeaders(): HttpHeaders {
    const token = localStorage.getItem('token');
    return new HttpHeaders({
      'Content-Type': 'application/json',
      'Authorization': `Bearer ${token}`
    });
  }

  // ✅ Update appointment by ID
updateAppointment(id: number, appointment: Partial<Appointment>) {
  return this.http.put(
    `${this.baseUrl}/${id}`,
    appointment
  );
}


  // ✅ Delete appointment by ID
  deleteAppointment(id: number): Observable<any> {
    return this.http.delete(`${this.baseUrl}/${id}`, {
      headers: this.getAuthHeaders()
    });
  }

  // (Optional) Add a getAllAppointments() method if needed
 getAllAppointments(): Observable<any> {
  const token = localStorage.getItem('token');

  const headers = new HttpHeaders({
    'Authorization': `Bearer ${token}`
  });

  return this.http.get(
    'http://localhost:8081/api/appointments',
    { headers }
  );
}


  scheduleAppointment(appointment: any): Observable<any> {
  return this.http.post(this.baseUrl, appointment, {
    headers: this.getAuthHeaders()
  });
}
getAppointmentById(id: number): Observable<any> {
  return this.http.get(`${this.baseUrl}/${id}`, {
    headers: this.getAuthHeaders()
  });
}
getAppointmentsForLoggedInDoctor(): Observable<Appointment[]> {
  return this.http.get<Appointment[]>(`${this.baseUrl}/doctor/appointments`);
}
getAppointmentsForLoggedInPatient(): Observable<{
  statuscode: number,
  message: string,
  data: Appointment[]
}> {

  const token = localStorage.getItem('token');

  const headers = new HttpHeaders({
    Authorization: `Bearer ${token}`
  });

  return this.http.get<{
    statuscode: number,
    message: string,
    data: Appointment[]
  }>(
    'http://localhost:8081/api/patients/appointments',
    { headers }
  );
}


getAvailableSlots(doctorId: number, date: string): Observable<any[]> {
  return this.http.get<any[]>(
    `http://localhost:8081/api/doctor-availability/${doctorId}/slots?date=${date}`,
    { headers: this.getAuthHeaders() }
  );
}


cancelAppointment(id: number) {
  return this.http.post(`${this.baseUrl}/${id}/cancel`, {});
}
approveAppointment(id: number) {
  return this.http.put(
    `${this.baseUrl}/${id}/approve`,
    {},
    { headers: this.getAuthHeaders() }
  );
}

rejectAppointment(id: number) {
  return this.http.put(
    `${this.baseUrl}/${id}/reject`,
    {},
    { headers: this.getAuthHeaders() }
  );
}


}
