import { Component, inject } from '@angular/core';
import { AuthService } from '../auth.service';

@Component({
  imports: [],
  selector: 'app-home',
  styleUrl: './home.css',
  templateUrl: './home.html',
})
export class Home {
  protected readonly auth = inject(AuthService);

  protected signOut(): void {
    this.auth.signOut();
  }
}
