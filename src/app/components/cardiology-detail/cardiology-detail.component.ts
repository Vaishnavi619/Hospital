import { Component, OnInit } from '@angular/core';
import { Router } from '@angular/router';

@Component({
  selector: 'app-cardiology-detail',
  templateUrl: './cardiology-detail.component.html',
  styleUrls: ['./cardiology-detail.component.css']
})
export class CardiologyDetailComponent implements OnInit {

  constructor(private router: Router) { }

  ngOnInit(): void {
    // Scroll to top when page loads
    window.scrollTo(0, 0);
  }
   goToSignUp() {
    this.router.navigate(['/register']);
  }
 
}