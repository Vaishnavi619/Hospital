import { ComponentFixture, TestBed } from '@angular/core/testing';

import { NephroUrologyDetailComponent } from './nephro-urology-detail.component';

describe('NephroUrologyDetailComponent', () => {
  let component: NephroUrologyDetailComponent;
  let fixture: ComponentFixture<NephroUrologyDetailComponent>;

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      imports: [NephroUrologyDetailComponent]
    })
    .compileComponents();

    fixture = TestBed.createComponent(NephroUrologyDetailComponent);
    component = fixture.componentInstance;
    fixture.detectChanges();
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });
});
