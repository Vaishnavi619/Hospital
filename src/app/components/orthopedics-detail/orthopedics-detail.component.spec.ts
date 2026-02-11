import { ComponentFixture, TestBed } from '@angular/core/testing';

import { OrthopedicsDetailComponent } from './orthopedics-detail.component';

describe('OrthopedicsDetailComponent', () => {
  let component: OrthopedicsDetailComponent;
  let fixture: ComponentFixture<OrthopedicsDetailComponent>;

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      imports: [OrthopedicsDetailComponent]
    })
    .compileComponents();

    fixture = TestBed.createComponent(OrthopedicsDetailComponent);
    component = fixture.componentInstance;
    fixture.detectChanges();
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });
});
