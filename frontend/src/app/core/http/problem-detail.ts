import { HttpErrorResponse } from '@angular/common/http';

export interface FieldViolation {
  field: string;
  message: string;
}

export interface ProblemDetail {
  type?: string;
  title?: string;
  status: number;
  detail?: string;
  code?: string;
  violations?: FieldViolation[];
}

export function asProblemDetail(error: unknown): ProblemDetail | null {
  if (
    error instanceof HttpErrorResponse &&
    error.error &&
    typeof error.error === 'object' &&
    'status' in error.error
  ) {
    return error.error as ProblemDetail;
  }
  return null;
}

export function problemMessage(
  error: unknown,
  fallback = 'Une erreur est survenue. Réessayez plus tard.',
): string {
  const problem = asProblemDetail(error);
  if (problem?.violations?.length) {
    return problem.violations.map((violation) => violation.message).join(' ');
  }
  return problem?.detail ?? fallback;
}
