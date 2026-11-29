import { HttpClient, HttpParams } from '@angular/common/http';
import { inject, Injectable } from '@angular/core';
import { Observable } from 'rxjs';
import { Page } from '../../core/api/page';
import {
  ClaimCommand,
  ClaimDetail,
  ClaimDocument,
  ClaimQuery,
  ClaimSummary,
  Contract,
  DeclareClaimRequest,
} from './claim.models';

@Injectable({ providedIn: 'root' })
export class ClaimService {
  private readonly http = inject(HttpClient);

  search(query: ClaimQuery): Observable<Page<ClaimSummary>> {
    let params = new HttpParams().set('page', query.page).set('size', query.size);
    if (query.sort) {
      params = params.set('sort', query.sort);
    }
    query.status?.forEach((status) => (params = params.append('status', status)));
    for (const key of ['type', 'contractType', 'reference', 'assignment'] as const) {
      const value = query[key];
      if (value) {
        params = params.set(key, value);
      }
    }
    return this.http.get<Page<ClaimSummary>>('/api/claims', { params });
  }

  get(id: number): Observable<ClaimDetail> {
    return this.http.get<ClaimDetail>(`/api/claims/${id}`);
  }

  declare(request: DeclareClaimRequest): Observable<ClaimDetail> {
    return this.http.post<ClaimDetail>('/api/claims', request);
  }

  uploadDocuments(claimId: number, files: File[]): Observable<ClaimDocument[]> {
    const body = new FormData();
    files.forEach((file) => body.append('files', file, file.name));
    return this.http.post<ClaimDocument[]>(`/api/claims/${claimId}/documents`, body);
  }

  downloadDocument(claimId: number, documentId: number): Observable<Blob> {
    return this.http.get(`/api/claims/${claimId}/documents/${documentId}/content`, { responseType: 'blob' });
  }

  execute(claimId: number, command: ClaimCommand, comment?: string): Observable<ClaimDetail> {
    return this.http.post<ClaimDetail>(`/api/claims/${claimId}/${command}`, { comment: comment || null });
  }

  accept(claimId: number, assessedAmount: number, comment?: string): Observable<ClaimDetail> {
    return this.http.post<ClaimDetail>(`/api/claims/${claimId}/acceptance`, {
      assessedAmount,
      comment: comment || null,
    });
  }

  myContracts(): Observable<Contract[]> {
    return this.http.get<Contract[]>('/api/contracts');
  }
}
