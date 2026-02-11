import { ComponentFixture, TestBed } from '@angular/core/testing';

import { ViewHealthPackagesComponent } from './view-health-packages.component';

describe('ViewHealthPackagesComponent', () => {
  let component: ViewHealthPackagesComponent;
  let fixture: ComponentFixture<ViewHealthPackagesComponent>;

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      imports: [ViewHealthPackagesComponent]
    })
    .compileComponents();

    fixture = TestBed.createComponent(ViewHealthPackagesComponent);
    component = fixture.componentInstance;
    fixture.detectChanges();
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });
});
