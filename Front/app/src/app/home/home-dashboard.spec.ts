import { ComponentFixture, TestBed } from '@angular/core/testing';
import { provideHttpClient } from '@angular/common/http';
import { provideRouter } from '@angular/router';
import { HomeDashboard } from './home-dashboard';

describe('HomeDashboard', () => {
  let fixture: ComponentFixture<HomeDashboard>;

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      imports: [HomeDashboard],
      providers: [provideHttpClient(), provideRouter([])],
    }).compileComponents();

    fixture = TestBed.createComponent(HomeDashboard);
    await fixture.whenStable();
  });

  it('should show all three analytics panels without invented values', () => {
    const element = fixture.nativeElement as HTMLElement;

    expect(element.querySelectorAll('.analytics-card')).toHaveLength(3);
    expect(element.querySelectorAll('.metric-tile strong')).toHaveLength(9);
    expect(element.querySelector('.analytics-grid')?.textContent).toContain(
      'Aucune donnée disponible',
    );
  });
});
