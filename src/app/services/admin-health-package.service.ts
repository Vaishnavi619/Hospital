import { HttpClient } from '@angular/common/http';
import { Injectable } from '@angular/core';
import { Observable } from 'rxjs';

@Injectable({
  providedIn: 'root'
})
export class AdminHealthPackageService {

  private baseUrl = 'http://localhost:8081/api/admin/health-packages';

  constructor(private http: HttpClient) {}

  getAllBookings() {
  return this.http.get<any[]>(
    'http://localhost:8081/api/admin/health-packages/bookings'
  );
}


  approveBooking(id: number): Observable<void> {
    return this.http.put<void>(`${this.baseUrl}/bookings/${id}/approve`, {});
  }

  rejectBooking(id: number): Observable<void> {
    return this.http.put<void>(`${this.baseUrl}/bookings/${id}/reject`, {});
  }

  addHealthPackage(data: any): Observable<any> {
    return this.http.post(this.baseUrl, data);
  }

  getAllPackages(): Observable<any[]> {
    return this.http.get<any[]>(this.baseUrl);
  }
}
