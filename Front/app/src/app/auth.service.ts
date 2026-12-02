import { HttpClient } from '@angular/common/http';
import { Injectable, inject, signal } from '@angular/core';
import { Router } from '@angular/router';
import { firstValueFrom } from 'rxjs';

export interface UserIdentity {
  id: number;
  displayName: string;
  email: string;
}

export const API_BASE_URL = 'http://localhost:8081/api';

@Injectable({ providedIn: 'root' })
export class AuthService {
  private readonly http = inject(HttpClient);
  private readonly router = inject(Router);
  readonly user = signal<UserIdentity | null>(null);

  async signIn(email: string, password: string): Promise<void> {
    const user = await firstValueFrom(
      this.http.post<UserIdentity>(`${API_BASE_URL}/auth/login`, { email, password }),
    );

    this.user.set(user);
    await this.router.navigateByUrl('/home');
  }

  signOut(): void {
    this.user.set(null);
    void this.router.navigateByUrl('/login');
  }
}
