import { Injectable, inject } from '@angular/core';
import { CanActivate, ActivatedRouteSnapshot, RouterStateSnapshot } from '@angular/router';
import { ContextService } from '@app/shared/data/context.service';

@Injectable({ providedIn: 'root' })
export class ClearContextGuard implements CanActivate {
  private contextService = inject(ContextService);

  canActivate(route: ActivatedRouteSnapshot, state: RouterStateSnapshot): boolean {
    this.contextService.clear();
    return true;
  }
}
