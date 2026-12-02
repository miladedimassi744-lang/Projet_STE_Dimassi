import { Component, inject, signal } from '@angular/core';
import { RouterLink, RouterLinkActive, RouterOutlet } from '@angular/router';
import { AuthService } from '../auth.service';

@Component({
  imports: [RouterLink, RouterLinkActive, RouterOutlet],
  selector: 'app-home',
  templateUrl: './home.html',
})
export class Home {
  protected readonly auth = inject(AuthService);
  protected readonly sidebarOpen = signal(false);
  protected get userInitial(): string {
    return this.auth.user()?.displayName.trim().charAt(0).toUpperCase() || 'U';
  }
  protected toggleSidebar(): void {
    this.sidebarOpen.update((open) => !open);
  }

  protected closeSidebar(): void {
    this.sidebarOpen.set(false);
  }

  protected showHome(): void {
    this.closeSidebar();
  }

  protected signOut(): void {
    this.closeSidebar();
    this.auth.signOut();
  }
}
