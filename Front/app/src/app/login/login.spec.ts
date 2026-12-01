import { provideHttpClient } from '@angular/common/http';
import { HttpTestingController, provideHttpClientTesting } from '@angular/common/http/testing';
import { provideRouter, Router } from '@angular/router';
import { ComponentFixture, TestBed } from '@angular/core/testing';
import { AuthService, API_BASE_URL } from '../auth.service';
import { Home } from '../home/home';
import { Login } from './login';

describe('Login', () => {
  let component: Login;
  let fixture: ComponentFixture<Login>;
  let httpTesting: HttpTestingController;

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      imports: [Login],
      providers: [
        provideHttpClient(),
        provideHttpClientTesting(),
        provideRouter([{ path: 'home', component: Home }]),
      ],
    }).compileComponents();

    fixture = TestBed.createComponent(Login);
    component = fixture.componentInstance;
    await fixture.whenStable();
    httpTesting = TestBed.inject(HttpTestingController);
  });

  afterEach(() => {
    httpTesting.verify();
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });

  it('should render the company sign-in form and logo', () => {
    const element = fixture.nativeElement as HTMLElement;

    expect(element.querySelector('.company-logo')?.getAttribute('src')).toBe('/pictures/logo1.png');
    expect(element.querySelector('input[type="email"]')).toBeTruthy();
    expect(element.querySelector('input[type="password"]')).toBeTruthy();
    expect(element.querySelector('button')?.textContent).toContain('Se connecter');
  });

  it('should authenticate and navigate to home', async () => {
    component.email = 'worker@example.com';
    component.password = 'correct-password';

    const signIn = component.signIn();
    const request = httpTesting.expectOne(`${API_BASE_URL}/auth/login`);
    expect(request.request.method).toBe('POST');
    expect(request.request.body).toEqual({
      email: 'worker@example.com',
      password: 'correct-password',
    });
    request.flush({
      token: 'signed-token',
      user: { id: 1, displayName: 'Alex Dimassi', email: 'worker@example.com' },
    });
    await signIn;

    expect(TestBed.inject(Router).url).toBe('/home');
    expect(TestBed.inject(AuthService).user()?.displayName).toBe('Alex Dimassi');
  });

  it('should show a clear message when credentials are rejected', async () => {
    component.email = 'worker@example.com';
    component.password = 'wrong-password';

    const signIn = component.signIn();
    httpTesting
      .expectOne(`${API_BASE_URL}/auth/login`)
      .flush(
        { message: 'Invalid email or password.' },
        { status: 401, statusText: 'Unauthorized' },
      );
    await signIn;

    expect(component.errorMessage).toContain('incorrect');
    expect(TestBed.inject(Router).url).toBe('/');
  });
});
