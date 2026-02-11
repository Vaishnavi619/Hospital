import { ComponentFixture, TestBed } from '@angular/core/testing';

import { BookHealthPackageComponent } from './book-health-package.component';

describe('BookHealthPackageComponent', () => {
  let component: BookHealthPackageComponent;
  let fixture: ComponentFixture<BookHealthPackageComponent>;

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      imports: [BookHealthPackageComponent]
    })
    .compileComponents();

    fixture = TestBed.createComponent(BookHealthPackageComponent);
    component = fixture.componentInstance;
    fixture.detectChanges();
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });
});
