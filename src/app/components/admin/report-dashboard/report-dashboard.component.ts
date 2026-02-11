import { Component, OnInit } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { ChartConfiguration, ChartData, ChartType } from 'chart.js';
import { CommonModule } from '@angular/common';
import { NgChartsModule } from 'ng2-charts';


@Component({
  selector: 'app-report-dashboard',
  templateUrl: './report-dashboard.component.html',
  styleUrls: ['./report-dashboard.component.css'],
  standalone: true,
  imports: [CommonModule, NgChartsModule]
})
export class ReportDashboardComponent implements OnInit {
public quickStats = [
    { label: 'Total Visits', value: '4,281', icon: 'bi-people', trend: '+12%', trendClass: 'trend-up', bgClass: 'bg-soft-primary' },
    { label: 'Net Revenue', value: '₹12.4L', icon: 'bi-cash-stack', trend: '+8%', trendClass: 'trend-up', bgClass: 'bg-soft-success' },
    { label: 'Pending Bills', value: '18', icon: 'bi-clock-history', trend: '-2%', trendClass: 'trend-down', bgClass: 'bg-soft-warning' },
    { label: 'Wait Time', value: '14m', icon: 'bi-hourglass-split', trend: '-5%', trendClass: 'trend-up', bgClass: 'bg-soft-danger' }
  ];
  // Bar Chart Data (Appointments)
  public barChartType: ChartType = 'bar';
  public barChartData: ChartData<'bar'> = {
    labels: [],
    datasets: [{ 
      data: [], 
      label: 'Monthly Appointments',
      backgroundColor: '#3b82f6', // Modern Blue
      hoverBackgroundColor: '#2563eb',
      borderRadius: 10, // Rounded bars for "Impressive" look
      barThickness: 40
    }]
  };

  public barChartOptions: ChartConfiguration['options'] = {
    responsive: true,
    maintainAspectRatio: false,
    plugins: {
      legend: { display: false }, // Cleaner look without legend
      tooltip: {
        backgroundColor: '#1e293b',
        padding: 12,
        cornerRadius: 8
      }
    },
    scales: {
      x: { grid: { display: false } }, // Remove vertical lines
      y: { 
        beginAtZero: true,
        grid: { color: '#f1f5f9' } // Subtle horizontal lines
      }
    }
  };

  // Pie Chart Data (Bill Status)
  public pieChartType: ChartType = 'pie';
  public pieChartData: ChartData<'pie'> = {
    labels: [],
    datasets: [{ 
      data: [],
      backgroundColor: ['#10b981', '#3b82f6', '#f59e0b', '#ef4444'], // Success, Primary, Warning, Danger
      borderWidth: 0,
      hoverOffset: 20
    }]
  };

  public pieChartOptions: ChartConfiguration['options'] = {
    responsive: true,
    maintainAspectRatio: false,
    plugins: {
      legend: { 
        position: 'bottom',
        labels: {
          usePointStyle: true,
          padding: 25,
          font: { size: 12, weight: 'bold' }
        }
      }
    }
  };

  constructor(private http: HttpClient) {}

  ngOnInit(): void {
    this.loadAppointmentsChart();
    this.loadBillStatusChart();
  }

  loadAppointmentsChart() {
    this.http.get<any[]>('http://localhost:8081/api/reports/appointments-per-month')
      .subscribe({
        next: (res) => {
          this.barChartData.labels = res.map(d => d.month);
          this.barChartData.datasets[0].data = res.map(d => d.count);
          this.barChartData = { ...this.barChartData }; 
        },
        error: (err) => console.error('Failed to load appointments', err)
      });
  }

  loadBillStatusChart() {
    this.http.get<any[]>('http://localhost:8081/api/reports/bills-status')
      .subscribe({
        next: (res) => {
          this.pieChartData.labels = res.map(d => d.status);
          this.pieChartData.datasets[0].data = res.map(d => d.count);
          this.pieChartData = { ...this.pieChartData }; 
        },
        error: (err) => console.error('Failed to load bill status', err)
      });
  }
}