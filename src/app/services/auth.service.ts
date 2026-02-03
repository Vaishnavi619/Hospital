import { HttpClient } from '@angular/common/http';
import { Injectable } from '@angular/core';
import { Observable } from 'rxjs';
import { Router } from '@angular/router';

@Injectable({
  providedIn: 'root'
})
export class AuthService {
  private BASE_URL = 'http://localhost:8081/auth';
  private USER_API = 'http://localhost:8081/api/users';
  private PATIENT_API = 'http://localhost:8081/api/patients'; // Assuming this endpoint exists for patients

  constructor(private http: HttpClient, private router: Router) {}

  
  register(user: any): Observable<any> {
    return this.http.post(this.USER_API, user);
  }

  


  // =========================
  //      AUTHENTICATION
  // =========================

  sendOtp(email: string): Observable<any> {
    return this.http.post(`${this.BASE_URL}/login`, { email });
  }

  verifyOtp(data: { email: string; otp: string }): Observable<any> {
    return this.http.post(`${this.BASE_URL}/verify-otp`, data);
  }

  // =========================
  //      DATA PERSISTENCE
  // =========================

  saveToken(token: string) {
    localStorage.setItem('token', token);
  }

  saveRole(role: string) {
    localStorage.setItem('role', role);
  }

  getToken(): string | null {
    return localStorage.getItem('token');
  }

  getRole(): string | null {
    return localStorage.getItem('role');
  }

  clearAuthData() {
    localStorage.removeItem('token');
    localStorage.removeItem('role');
  }

  logout(): void {
    this.clearAuthData();
    this.router.navigate(['/login']); 
  }

  getLoggedInUsername(): string | null {
    const token = this.getToken();
    if (!token) return null;
    try {
      const payload = JSON.parse(atob(token.split('.')[1]));
      return payload.sub; 
    } catch (e) {
      return null;
    }
  }
  registerPatient(data: any) {
  return this.http.post(
    'http://localhost:8081/auth/register-patient',
    data
  );
}

}