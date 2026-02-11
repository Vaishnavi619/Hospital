import { ComponentFixture, TestBed } from '@angular/core/testing';

import { CardiologyDetailComponent } from './cardiology-detail.component';

describe('CardiologyDetailComponent', () => {
  let component: CardiologyDetailComponent;
  let fixture: ComponentFixture<CardiologyDetailComponent>;

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      imports: [CardiologyDetailComponent]
    })
    .compileComponents();

    fixture = TestBed.createComponent(CardiologyDetailComponent);
    component = fixture.componentInstance;
    fixture.detectChanges();
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });
});
