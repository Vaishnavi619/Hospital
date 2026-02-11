import { Component, OnInit } from '@angular/core';
import { Router } from '@angular/router';

@Component({
  selector: 'app-oncology-detail',
  templateUrl: './oncology-detail.component.html',
  styleUrls: ['./oncology-detail.component.css']
})
export class OncologyDetailComponent implements OnInit {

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