import { Injectable } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable } from 'rxjs';

@Injectable({
  providedIn: 'root'
})
export class BookingService {
  private baseUrl = 'http://localhost:8081/api/bookings';

  constructor(private http: HttpClient) {}

  getDoctorsWithSlots(): Observable<any> {
    return this.http.get(`${this.baseUrl}/doctors`);
  }

  getAvailableSlots(doctorId: number, date: string): Observable<any> {
    return this.http.get(`${this.baseUrl}/doctors/${doctorId}/available-slots?date=${date}`);
  }

  // Adjusted to match your backend DTO field names
  scheduleAppointment(appointmentData: any): Observable<any> {
    return this.http.post(`${this.baseUrl}/appointments/book`, appointmentData);
  }
}