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
  private PATIENT_API = 'http://localhost:8081/api/patients';

  constructor(private http: HttpClient, private router: Router) {}

  // =========================
  //      REGISTRATION
  // =========================

  register(user: any): Observable<any> {
    return this.http.post(this.USER_API, user);
  }

  registerPatient(data: any): Observable<any> {
    return this.http.post(`${this.BASE_URL}/register-patient`, data);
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

  /**
   * FIX: Added isLoggedIn method for the Navbar
   * Returns true if a token exists in local storage.
   */
  isLoggedIn(): boolean {
    return !!this.getToken();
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
    this.router.navigate(['/']);
  }

  /*
   * Extracts the username (sub) from the JWT payload
   */
  getLoggedInUsername(): string | null {
    const token = this.getToken();
    if (!token) return null;
    try {
      // Decodes the middle part of the JWT (the payload)
      const payload = JSON.parse(atob(token.split('.')[1]));
      return payload.sub; 
    } catch (e) {
      console.error('Error decoding token:', e);
      return null;
    }
  }
}