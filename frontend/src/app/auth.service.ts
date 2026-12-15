import { HttpClient } from '@angular/common/http';
import { Injectable, inject } from '@angular/core';
import { BehaviorSubject, Observable, catchError, map, of, switchMap, tap, throwError, timeout } from 'rxjs';

export interface AuthUser {
  email: string;
  displayName: string;
}

export interface LoginCredentials {
  email: string;
  password: string;
}

@Injectable({ providedIn: 'root' })
export class AuthService {
  private readonly http = inject(HttpClient);
  private readonly base = '/api/v1/auth';
  private readonly userSubject = new BehaviorSubject<AuthUser | null>(null);
  private sessionLoaded = false;
  readonly user$ = this.userSubject.asObservable();

  get currentUser(): AuthUser | null {
    return this.userSubject.value;
  }

  loadSession(): Observable<AuthUser | null> {
    if (this.sessionLoaded) return of(this.currentUser);
    return this.http.get<AuthUser>(this.base + '/me').pipe(
      timeout({ first: 12_000 }),
      tap((user) => this.setUser(user)),
      catchError(() => {
        this.setUser(null);
        return of(null);
      }),
    );
  }

  login(credentials: LoginCredentials): Observable<AuthUser> {
    return this.csrf().pipe(
      switchMap(() => this.http.post<AuthUser>(this.base + '/login', credentials)),
      tap((user) => this.setUser(user)),
      switchMap((user) => this.csrf().pipe(map(() => user))),
    );
  }

  logout(): Observable<void> {
    return this.csrf().pipe(
      switchMap(() => this.http.post<void>(this.base + '/logout', {})),
      tap(() => this.setUser(null)),
      catchError((error) => {
        this.setUser(null);
        return throwError(() => error);
      }),
    );
  }

  clearSession(): void {
    this.setUser(null);
  }

  private csrf(): Observable<{ token: string }> {
    return this.http.get<{ token: string }>(this.base + '/csrf');
  }

  private setUser(user: AuthUser | null): void {
    this.sessionLoaded = true;
    this.userSubject.next(user);
  }
}

