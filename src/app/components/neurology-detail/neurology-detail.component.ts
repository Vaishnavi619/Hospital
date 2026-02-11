import { Component, OnInit } from '@angular/core';
import { Router } from '@angular/router';

@Component({
  selector: 'app-neurology-detail',
  templateUrl: './neurology-detail.component.html',
  styleUrls: ['./neurology-detail.component.css']
})
export class NeurologyDetailComponent implements OnInit {

  constructor(private router: Router) { }

  ngOnInit(): void {
    window.scrollTo(0, 0);
  }

  onBookAppointment() {
    this.router.navigate(['/register']);
  }
}