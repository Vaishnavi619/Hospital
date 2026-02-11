import { HttpClient } from '@angular/common/http';
import { Injectable } from '@angular/core';
import { Observable } from 'rxjs';
import { HealthPackage } from '../models/health-package.model';
import { HealthPackageBooking } from '../models/health-package-booking.model';

@Injectable({
  providedIn: 'root'
})
export class HealthPackageService {

  // USER APIs (ACTIVE only)
  private readonly userBaseUrl = 'http://localhost:8081/api/health-packages';

  // ADMIN APIs (ALL packages)
  private readonly adminBaseUrl = 'http://localhost:8081/api/admin/health-packages';

  constructor(private http: HttpClient) {}

  /* ================= USER ================= */

  // User sees ONLY ACTIVE packages
  getAllPackages(): Observable<HealthPackage[]> {
    return this.http.get<HealthPackage[]>(this.userBaseUrl);
  }

  // User booking
  bookPackage(booking: HealthPackageBooking): Observable<string> {
    return this.http.post(
      `${this.userBaseUrl}/book`,
      booking,
      { responseType: 'text' }
    );
  }

  /* ================= ADMIN ================= */

  // Admin sees ALL packages (ACTIVE + INACTIVE)
  getAllPackagesForAdmin(): Observable<HealthPackage[]> {
    return this.http.get<HealthPackage[]>(this.adminBaseUrl);
  }

  // Add new health package
  addHealthPackage(data: any): Observable<any> {
    return this.http.post(this.userBaseUrl, data);
  }

  // Disable package (hide from user)
  disablePackage(packageId: number): Observable<string> {
    return this.http.put(
      `${this.adminBaseUrl}/disable/${packageId}`,
      {},
      { responseType: 'text' }
    );
  }

  // Enable package (show to user)
  enablePackage(packageId: number): Observable<string> {
    return this.http.put(
      `${this.adminBaseUrl}/enable/${packageId}`,
      {},
      { responseType: 'text' }
    );
  }
}
