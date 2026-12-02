import { ComponentFixture, TestBed } from '@angular/core/testing';
import { Hrms } from './hrms';

describe('Hrms', () => {
  let component: Hrms;
  let fixture: ComponentFixture<Hrms>;

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      imports: [Hrms],
    }).compileComponents();

    fixture = TestBed.createComponent(Hrms);
    component = fixture.componentInstance;
    await fixture.whenStable();
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });
});
