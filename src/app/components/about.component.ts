import { Component } from '@angular/core';
import { CommonModule } from '@angular/common';
import { BackButtonComponent } from './shared/back-button/back-button.component';

@Component({
  selector: 'app-about',
  standalone: true,
  imports: [CommonModule, BackButtonComponent],
  templateUrl: './about.component.html',
  styleUrl: './about.component.css'
})
export class AboutComponent {
  doctors = [
    {
      name: 'Dr. Sarah Jenkins',
      title: 'Chief Medical Officer',
      dept: 'Cardiology',
      speciality: 'Heart Transplant & Robotic Surgery',
      exp: '15+ Years',
      image: 'https://img.freepik.com/free-photo/woman-doctor-wearing-lab-coat-with-stethoscope-isolated_1303-29791.jpg'
    },
    {
      name: 'Dr. Marcus Chen',
      title: 'Senior Surgeon',
      dept: 'Neurology',
      speciality: 'Neuro-oncology & Spinal Surgery',
      exp: '12+ Years',
      image: 'https://img.freepik.com/free-photo/doctor-with-his-arms-crossed-white-background_1368-5790.jpg'
    },
    {
      name: 'Dr. Elena Rodriguez',
      title: 'Department Head',
      dept: 'Pediatrics',
      speciality: 'Neonatal Intensive Care (NICU)',
      exp: '10+ Years',
      image: 'https://img.freepik.com/free-photo/pleased-young-female-doctor-wearing-medical-robe-with-stethoscope-around-neck-standing-with-folded-arms_409827-254.jpg'
    },
    {
    name: 'Dr. James Wilson',
    title: 'Lead Consultant',
    dept: 'Orthopedics',
    speciality: 'Sports Medicine & Joint Replacement',
    exp: '14+ Years',
    // High-quality AI Orthopedic Surgeon Portrait
    image: 'https://images.unsplash.com/photo-1612349317150-e413f6a5b16d?auto=format&fit=crop&q=80&w=1000' 
  },
  {
    name: 'Dr. Robert Vance',
    title: 'ENT Specialist',
    dept: 'Otolaryngology (ENT)',
    speciality: 'Cochlear Implants & Sinus Surgery',
    exp: '11+ Years',
    // High-quality AI ENT Specialist Portrait
    image: 'https://images.unsplash.com/photo-1622253692010-333f2da6031d?auto=format&fit=crop&q=80&w=1000'
  },
    {
      name: 'Dr. Sophia Patel',
      title: 'Senior Ophthalmologist',
      dept: 'Ophthalmology (Eyes)',
      speciality: 'Lasik Surgery & Glaucoma Treatment',
      exp: '9+ Years',
      image: 'https://img.freepik.com/free-photo/portrait-female-doctor-white-coat-isolated_1303-29793.jpg'
    },

   {
  name: 'Dr. David Miller',
  title: 'Consultant Dermatologist',
  dept: 'Dermatology',
  speciality: 'Laser Skin Therapy & Medical Aesthetics',
  exp: '13+ Years',
  /* Matches the white background and centered pose of your Neurologist card */
  image: 'https://img.freepik.com/free-photo/doctor-with-his-arms-crossed-white-background_1368-5790.jpg'
},
     {
      name: 'Dr. Alicia Keyser',
      title: 'Cosmetic Dentist',
      dept: 'Dental Science',
      speciality: 'Orthodontics & Oral Maxillofacial Surgery',
      exp: '8+ Years',
      image: 'https://img.freepik.com/free-photo/beautiful-young-female-doctor-looking-camera-office_23-2147896196.jpg'
    }
  ];
}