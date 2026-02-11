import { ComponentFixture, TestBed } from '@angular/core/testing';

import { AddHealthPackageComponent } from './add-health-package.component';

describe('AddHealthPackageComponent', () => {
  let component: AddHealthPackageComponent;
  let fixture: ComponentFixture<AddHealthPackageComponent>;

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      imports: [AddHealthPackageComponent]
    })
    .compileComponents();

    fixture = TestBed.createComponent(AddHealthPackageComponent);
    component = fixture.componentInstance;
    fixture.detectChanges();
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });
});
