import { Component, OnInit } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { Router } from '@angular/router'; // Import Router
import { BackButtonComponent } from './shared/back-button/back-button.component';

@Component({
  selector: 'app-about',
  standalone: true,
  imports: [CommonModule, BackButtonComponent, FormsModule],
  templateUrl: './about.component.html',
  styleUrl: './about.component.css'
})
export class AboutComponent implements OnInit {
  searchTerm: string = '';
  selectedDept: string = 'All';

  doctors = [
    { name: 'Dr. S. Ramachandran', title: 'Chief Medical Officer', dept: 'Cardiology', speciality: 'Heart Transplant & Robotic Surgery', exp: '28+ Years', image: 'https://t3.ftcdn.net/jpg/02/59/31/02/240_F_259310220_3V9P2IJRtpO6jH89qbDTj3HWPAn5iApc.jpg' },
    { name: 'Dr. Karthik Venkatraman', title: 'Senior Surgeon', dept: 'Neurology', speciality: 'Neuro-oncology & Spinal Surgery', exp: '18+ Years', image: 'https://t4.ftcdn.net/jpg/05/41/30/81/240_F_541308113_zllY66Kbfcr78x7INYgvdtStOWYS5LbB.jpg' },
    { name: 'Dr. Ananya Iyer', title: 'Department Head', dept: 'Pediatrics', speciality: 'Neonatal Intensive Care (NICU)', exp: '15+ Years', image: 'https://plus.unsplash.com/premium_photo-1661777828441-986ac014eb74?w=600&auto=format&fit=crop&q=60&ixlib=rb-4.1.0&ixid=M3wxMjA3fDB8MHxzZWFyY2h8MzE4fHx3b21lbiUyMGRvY3RvcnxlbnwwfHwwfHx8MA%3D%3D' },
    { name: 'Dr. Murali Krishna', title: 'Lead Consultant', dept: 'Orthopedics', speciality: 'Sports Medicine & Joint Replacement', exp: '22+ Years', image: 'https://t3.ftcdn.net/jpg/03/75/13/48/240_F_375134897_8aRPqadgNUVanityDPDeuh2ycalJN5hM.jpg' },
    { name: 'Dr. Rajeshwari Swaminathan', title: 'ENT Specialist', dept: 'Otolaryngology (ENT)', speciality: 'Cochlear Implants & Sinus Surgery', exp: '14+ Years', image: 'https://media.istockphoto.com/id/1292015214/photo/portrait-female-doctor-stock-photo.webp?a=1&b=1&s=612x612&w=0&k=20&c=_aAgj9DyOGjHbF12Qmy74PaSJoV7iD61yZ9cKgBW_wc=' },
    { name: 'Dr. Lakshmi Narayanan', title: 'Senior Ophthalmologist', dept: 'Ophthalmology', speciality: 'Lasik Surgery & Glaucoma Treatment', exp: '12+ Years', image: 'https://t4.ftcdn.net/jpg/07/24/81/47/240_F_724814712_fZHLvgs2V4dta7AambPQdXQUHPTLeZL0.jpg' },
    { name: 'Dr. Siddharth Reddy', title: 'Consultant Dermatologist', dept: 'Dermatology', speciality: 'Laser Skin Therapy & Medical Aesthetics', exp: '13+ Years', image: 'https://t3.ftcdn.net/jpg/11/14/44/82/240_F_1114448253_KHriupP2INNDdhQjTnc4A6sk0j7fhE4t.jpg' },
    { name: 'Dr. Meenakshi Sundaram', title: 'Cosmetic Dentist', dept: 'Dental Science', speciality: 'Orthodontics & Maxillofacial Surgery', exp: '10+ Years', image: 'https://media.istockphoto.com/id/1367507209/photo/portrait-of-indian-female-doctor-stock-photo.webp?a=1&b=1&s=612x612&w=0&k=20&c=1AL-5pTDvbBXL4zVSDSDE0NKBW40RWLjKS-QzU35x5A=' }
  ];

  filteredDoctors = [...this.doctors];
  departments: string[] = [];

  constructor(private router: Router) {} // Inject Router

  ngOnInit() {
    this.departments = ['All', ...new Set(this.doctors.map(d => d.dept))];
  }

  applyFilter() {
    this.filteredDoctors = this.doctors.filter(doc => {
      const matchesSearch = doc.name.toLowerCase().includes(this.searchTerm.toLowerCase()) || 
                            doc.speciality.toLowerCase().includes(this.searchTerm.toLowerCase());
      const matchesDept = this.selectedDept === 'All' || doc.dept === this.selectedDept;
      return matchesSearch && matchesDept;
    });
  }

  // Navigate to signup page as requested
  onConnect() {
    this.router.navigate(['/register']);
  }
}