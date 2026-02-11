import { Component, OnInit } from '@angular/core';
import { Router } from '@angular/router';

@Component({
  selector: 'app-gastro-detail',
  templateUrl: './gastro-detail.component.html',
  styleUrls: ['./gastro-detail.component.css']
})
export class GastroDetailComponent implements OnInit {

  constructor(private router: Router) { }

  ngOnInit(): void {
    window.scrollTo(0, 0);
  }

  goToSignUp() {
    this.router.navigate(['/register']);
  }

}