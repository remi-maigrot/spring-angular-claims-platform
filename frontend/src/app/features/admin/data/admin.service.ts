import { HttpClient, HttpParams } from '@angular/common/http';
import { inject, Injectable } from '@angular/core';
import { Observable } from 'rxjs';
import { Page } from '../../../core/api/page';
import { UserProfile } from '../../../core/auth/auth.models';
import {
  ClaimStatistics,
  CreateUserRequest,
  FollowUpExecution,
  UpdateUserRequest,
  UserQuery,
} from './admin.models';

@Injectable({ providedIn: 'root' })
export class AdminService {
  private readonly http = inject(HttpClient);

  statistics(from?: string, to?: string): Observable<ClaimStatistics> {
    let params = new HttpParams();
    if (from) {
      params = params.set('from', from);
    }
    if (to) {
      params = params.set('to', to);
    }
    return this.http.get<ClaimStatistics>('/api/admin/statistics', { params });
  }

  users(query: UserQuery): Observable<Page<UserProfile>> {
    let params = new HttpParams().set('page', query.page).set('size', query.size).set('sort', 'lastName');
    if (query.search) {
      params = params.set('search', query.search);
    }
    if (query.role) {
      params = params.set('role', query.role);
    }
    return this.http.get<Page<UserProfile>>('/api/admin/users', { params });
  }

  createUser(request: CreateUserRequest): Observable<UserProfile> {
    return this.http.post<UserProfile>('/api/admin/users', request);
  }

  updateUser(id: number, request: UpdateUserRequest): Observable<UserProfile> {
    return this.http.put<UserProfile>(`/api/admin/users/${id}`, request);
  }

  followUpExecutions(): Observable<FollowUpExecution[]> {
    return this.http.get<FollowUpExecution[]>('/api/admin/follow-up/executions');
  }

  runFollowUp(): Observable<FollowUpExecution> {
    return this.http.post<FollowUpExecution>('/api/admin/follow-up/executions', {});
  }
}
