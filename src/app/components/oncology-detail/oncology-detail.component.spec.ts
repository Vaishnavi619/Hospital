import { ComponentFixture, TestBed } from '@angular/core/testing';

import { OncologyDetailComponent } from './oncology-detail.component';

describe('OncologyDetailComponent', () => {
  let component: OncologyDetailComponent;
  let fixture: ComponentFixture<OncologyDetailComponent>;

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      imports: [OncologyDetailComponent]
    })
    .compileComponents();

    fixture = TestBed.createComponent(OncologyDetailComponent);
    component = fixture.componentInstance;
    fixture.detectChanges();
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });
});
