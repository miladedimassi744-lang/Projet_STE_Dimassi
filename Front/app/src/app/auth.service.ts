import { HttpClient } from '@angular/common/http';
import { Injectable, inject, signal } from '@angular/core';
import { Router } from '@angular/router';
import { firstValueFrom } from 'rxjs';

export interface UserIdentity {
  id: number;
  displayName: string;
  email: string;
}

interface LoginResponse {
  token: string;
  user: UserIdentity;
}

export const API_BASE_URL = 'http://localhost:8080/api';

@Injectable({ providedIn: 'root' })
export class AuthService {
  private readonly http = inject(HttpClient);
  private readonly router = inject(Router);
  private readonly accessToken = signal<string | null>(null);
  readonly user = signal<UserIdentity | null>(null);

  async signIn(email: string, password: string): Promise<void> {
    const response = await firstValueFrom(
      this.http.post<LoginResponse>(`${API_BASE_URL}/auth/login`, { email, password }),
    );

    this.accessToken.set(response.token);
    this.user.set(response.user);
    await this.router.navigateByUrl('/home');
  }

  signOut(): void {
    this.accessToken.set(null);
    this.user.set(null);
    void this.router.navigateByUrl('/login');
  }

  token(): string | null {
    return this.accessToken();
  }
}
