import { provideHttpClient } from '@angular/common/http';
import { HttpTestingController, provideHttpClientTesting } from '@angular/common/http/testing';
import { TestBed } from '@angular/core/testing';
import { ClaimService } from './claim.service';

describe('ClaimService', () => {
  let service: ClaimService;
  let http: HttpTestingController;

  beforeEach(() => {
    TestBed.configureTestingModule({ providers: [provideHttpClient(), provideHttpClientTesting()] });
    service = TestBed.inject(ClaimService);
    http = TestBed.inject(HttpTestingController);
  });

  afterEach(() => http.verify());

  it('sends pagination, repeated statuses and only the filters that are set', () => {
    service
      .search({
        page: 2,
        size: 20,
        sort: 'declaredAt,desc',
        status: ['DECLARED', 'UNDER_REVIEW'],
        assignment: 'MINE',
      })
      .subscribe();

    const request = http.expectOne((req) => req.url === '/api/claims');
    expect(request.request.params.get('page')).toBe('2');
    expect(request.request.params.getAll('status')).toEqual(['DECLARED', 'UNDER_REVIEW']);
    expect(request.request.params.get('assignment')).toBe('MINE');
    expect(request.request.params.has('reference')).toBeFalse();
    request.flush({ content: [], page: 2, size: 20, totalElements: 0, totalPages: 0 });
  });

  it('uploads documents as multipart form data under the "files" part', () => {
    const file = new File(['%PDF-1.4'], 'constat.pdf', { type: 'application/pdf' });

    service.uploadDocuments(12, [file]).subscribe();

    const request = http.expectOne('/api/claims/12/documents');
    const body = request.request.body as FormData;
    expect(body.getAll('files').length).toBe(1);
    request.flush([]);
  });
});
