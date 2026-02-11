import { Component } from '@angular/core';
import { Router } from '@angular/router';

@Component({
  selector: 'app-orthopedics-detail',
  imports: [],
  templateUrl: './orthopedics-detail.component.html',
  styleUrl: './orthopedics-detail.component.css'
})
export class OrthopedicsDetailComponent {
   constructor(private router: Router) { }

  ngOnInit(): void {
    // This ensures the user starts at the top of the page when they arrive
    window.scrollTo(0, 0);
  }

  onBookAppointment() {
    // Navigates to your appointment booking page
    this.router.navigate(['/register']); 
  }
}
