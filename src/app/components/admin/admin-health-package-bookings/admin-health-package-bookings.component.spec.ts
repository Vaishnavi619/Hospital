import { ComponentFixture, TestBed } from '@angular/core/testing';

import { AdminHealthPackageBookingsComponent } from './admin-health-package-bookings.component';

describe('AdminHealthPackageBookingsComponent', () => {
  let component: AdminHealthPackageBookingsComponent;
  let fixture: ComponentFixture<AdminHealthPackageBookingsComponent>;

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      imports: [AdminHealthPackageBookingsComponent]
    })
    .compileComponents();

    fixture = TestBed.createComponent(AdminHealthPackageBookingsComponent);
    component = fixture.componentInstance;
    fixture.detectChanges();
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });
});
