import { ComponentFixture, TestBed } from '@angular/core/testing';

import { NeurologyDetailComponent } from './neurology-detail.component';

describe('NeurologyDetailComponent', () => {
  let component: NeurologyDetailComponent;
  let fixture: ComponentFixture<NeurologyDetailComponent>;

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      imports: [NeurologyDetailComponent]
    })
    .compileComponents();

    fixture = TestBed.createComponent(NeurologyDetailComponent);
    component = fixture.componentInstance;
    fixture.detectChanges();
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });
});
