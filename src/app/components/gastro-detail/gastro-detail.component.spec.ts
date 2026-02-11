import { ComponentFixture, TestBed } from '@angular/core/testing';

import { GastroDetailComponent } from './gastro-detail.component';

describe('GastroDetailComponent', () => {
  let component: GastroDetailComponent;
  let fixture: ComponentFixture<GastroDetailComponent>;

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      imports: [GastroDetailComponent]
    })
    .compileComponents();

    fixture = TestBed.createComponent(GastroDetailComponent);
    component = fixture.componentInstance;
    fixture.detectChanges();
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });
});
