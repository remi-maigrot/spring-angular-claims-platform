import { HttpErrorResponse } from '@angular/common/http';
import { problemMessage } from './problem-detail';

describe('problemMessage', () => {
  it('uses the detail of an RFC 7807 response', () => {
    const error = new HttpErrorResponse({
      status: 422,
      error: { status: 422, detail: 'Le contrat est résilié.', code: 'CONTRACT_TERMINATED' },
    });

    expect(problemMessage(error)).toBe('Le contrat est résilié.');
  });

  it('joins field violations of a validation error', () => {
    const error = new HttpErrorResponse({
      status: 400,
      error: {
        status: 400,
        detail: 'La requête contient des champs invalides.',
        violations: [
          { field: 'incidentDate', message: 'La date est obligatoire.' },
          { field: 'estimatedAmount', message: 'Le montant doit être positif.' },
        ],
      },
    });

    expect(problemMessage(error)).toBe('La date est obligatoire. Le montant doit être positif.');
  });

  it('falls back to a generic message for network errors', () => {
    expect(problemMessage(new HttpErrorResponse({ status: 0 }), 'Serveur injoignable.')).toBe(
      'Serveur injoignable.',
    );
  });
});
