import { Component } from '@angular/core';
import { CommonModule } from '@angular/common'; // Required for @if
import { BackButtonComponent } from './shared/back-button/back-button.component';

@Component({
  selector: 'app-contact',
  standalone: true,
  imports: [CommonModule, BackButtonComponent],
  templateUrl: './contact.component.html',
  styleUrl: './contact.component.css'
})
export class ContactComponent {
  // Flag to toggle between Form and Success Message
  isSubmitted = false;

  submitMessage() {
    // In a real app, you'd validate here. 
    // For now, we just flip the switch!
    this.isSubmitted = true;
  }

  resetForm() {
    this.isSubmitted = false;
  }
}