import { Component, inject } from '@angular/core';
import { AuthService } from '../auth.service';

@Component({
  selector: 'app-home-dashboard',
  templateUrl: './home-dashboard.html',
})
export class HomeDashboard {
  protected readonly auth = inject(AuthService);
}
