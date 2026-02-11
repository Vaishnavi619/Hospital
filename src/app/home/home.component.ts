import { Component } from '@angular/core';
import { Router } from '@angular/router';
import { ReviewService } from '../services/review.service';
import { CommonModule } from '@angular/common';

@Component({
  selector: 'app-home',
   standalone: true,
  imports: [CommonModule],
  templateUrl: './home.component.html',
  styleUrls: ['./home.component.css']
})
export class HomeComponent {

  currentYear: number = new Date().getFullYear();
  reviews: any[] = [];

  constructor(private router: Router,private reviewService: ReviewService) {}
   ngOnInit(): void {
    this.loadReviews();
  }

  loadReviews(): void {
    this.reviewService.getApprovedReviews().subscribe({
      next: res => this.reviews = res,
      error: err => console.error('Review load failed', err)
    });
  }

  goToSignUp() {
    this.router.navigate(['/register']);
  }

  goToSignIn() {
    this.router.navigate(['/login']);
  }
  // 3. Define the missing method
goToService(serviceName: string): void {
  const routes: { [key: string]: string } = {
    'cardiology': '/cardiology-detail',
    'orthopedics': '/orthopedics-detail',
    'oncology': '/oncology-detail',
    'neurology': '/neurology-detail',
    'gastro': '/gastro-detail',
    'nephro':'/nephro-urology-detail'
  };

  if (routes[serviceName]) {
    this.router.navigate([routes[serviceName]]);
  }
}
   goToHealthPackages(): void {
    this.router.navigate(['/health-packages']);
  }
}


