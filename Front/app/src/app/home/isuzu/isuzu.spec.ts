import { ComponentFixture, TestBed } from '@angular/core/testing';
import { Isuzu } from './isuzu';

describe('Isuzu', () => {
  let component: Isuzu;
  let fixture: ComponentFixture<Isuzu>;

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      imports: [Isuzu],
    }).compileComponents();

    fixture = TestBed.createComponent(Isuzu);
    component = fixture.componentInstance;
    await fixture.whenStable();
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });
});
