import { ComponentFixture, TestBed } from '@angular/core/testing';
import { TrackingSystem } from './tracking-system';

describe('TrackingSystem', () => {
  let component: TrackingSystem;
  let fixture: ComponentFixture<TrackingSystem>;

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      imports: [TrackingSystem],
    }).compileComponents();

    fixture = TestBed.createComponent(TrackingSystem);
    component = fixture.componentInstance;
    await fixture.whenStable();
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });
});
