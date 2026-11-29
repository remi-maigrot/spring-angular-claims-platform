import { HttpClient } from '@angular/common/http';
import { computed, inject, Injectable, signal } from '@angular/core';
import { Router } from '@angular/router';
import { map, Observable, tap } from 'rxjs';
import { AuthSession, LoginResponse, UserProfile } from './auth.models';
import { clearStoredSession, readStoredSession, storeSession } from './session-storage';

@Injectable({ providedIn: 'root' })
export class AuthService {
  private readonly http = inject(HttpClient);
  private readonly router = inject(Router);
  private readonly session = signal<AuthSession | null>(readStoredSession());

  readonly user = computed(() => this.session()?.user ?? null);
  readonly role = computed(() => this.user()?.role ?? null);
  readonly isAuthenticated = computed(() => this.session() !== null);

  login(email: string, password: string): Observable<UserProfile> {
    return this.http.post<LoginResponse>('/api/auth/login', { email, password }).pipe(
      tap((response) => {
        const session: AuthSession = {
          accessToken: response.accessToken,
          expiresAt: response.expiresAt,
          user: response.user,
        };
        storeSession(session);
        this.session.set(session);
      }),
      map((response) => response.user),
    );
  }

  accessToken(): string | null {
    const session = this.session();
    if (!session) {
      return null;
    }
    if (new Date(session.expiresAt) <= new Date()) {
      this.clear();
      return null;
    }
    return session.accessToken;
  }

  logout(): void {
    this.clear();
    void this.router.navigate(['/login']);
  }

  expireSession(): void {
    this.clear();
    void this.router.navigate(['/login'], { queryParams: { expired: true } });
  }

  private clear(): void {
    clearStoredSession();
    this.session.set(null);
  }
}
