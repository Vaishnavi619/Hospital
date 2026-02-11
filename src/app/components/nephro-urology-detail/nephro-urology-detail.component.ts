import { Component, OnInit } from '@angular/core';
import { Router } from '@angular/router';

@Component({
  selector: 'app-nephro-urology-detail',
  templateUrl: './nephro-urology-detail.component.html',
  styleUrls: ['./nephro-urology-detail.component.css']
})
export class NephroUrologyDetailComponent implements OnInit {

  constructor(private router: Router) { }

  ngOnInit(): void {
    window.scrollTo(0, 0);
  }

  onBookAppointment() {
    this.router.navigate(['/appointments']);
  }

   goToSignUp() {
    this.router.navigate(['/register']);
  }
}