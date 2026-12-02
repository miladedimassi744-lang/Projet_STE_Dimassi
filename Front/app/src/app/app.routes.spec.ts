import { provideHttpClient } from '@angular/common/http';
import { TestBed } from '@angular/core/testing';
import { Router, provideRouter } from '@angular/router';
import { RouterTestingHarness } from '@angular/router/testing';
import { AuthService } from './auth.service';
import { routes } from './app.routes';

describe('service routes', () => {
  beforeEach(async () => {
    await TestBed.configureTestingModule({
      providers: [provideHttpClient(), provideRouter(routes)],
    }).compileComponents();
  });

  it('renders each service page inside the authenticated Home shell', async () => {
    const auth = TestBed.inject(AuthService);
    auth.user.set({ id: 1, displayName: 'Test User', email: 'test@example.com' });
    const harness = await RouterTestingHarness.create();

    await harness.navigateByUrl('/home/hrms');
    expect(harness.routeNativeElement?.textContent).toContain('hrms works!');

    await harness.navigateByUrl('/home/isuzu');
    expect(harness.routeNativeElement?.textContent).toContain('isuzu works!');

    await harness.navigateByUrl('/home/tracking-system');
    expect(harness.routeNativeElement?.textContent).toContain('tracking-system works!');
  });

  it('redirects protected service pages to login when signed out', async () => {
    const harness = await RouterTestingHarness.create();

    await harness.navigateByUrl('/home/hrms');

    expect(TestBed.inject(Router).url).toBe('/login');
  });
});
