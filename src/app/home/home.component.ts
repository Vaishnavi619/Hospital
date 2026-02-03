import { Component } from '@angular/core';
import { Router } from '@angular/router';

@Component({
  selector: 'app-home',
  templateUrl: './home.component.html',
  styleUrls: ['./home.component.css']
})
export class HomeComponent {

  currentYear: number = new Date().getFullYear();

  constructor(private router: Router) {}

  goToSignUp() {
    this.router.navigate(['/register']);
  }

  goToSignIn() {
    this.router.navigate(['/login']);
  }
}
