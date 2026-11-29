import { documentProblem } from './document-picker.component';

describe('documentProblem', () => {
  it('accepts PDF, JPEG and PNG files up to 10 MB', () => {
    expect(documentProblem(new File(['x'], 'devis.pdf', { type: 'application/pdf' }))).toBeNull();
    expect(documentProblem(new File(['x'], 'photo.jpg', { type: 'image/jpeg' }))).toBeNull();
  });

  it('rejects other file types', () => {
    expect(documentProblem(new File(['x'], 'notes.docx', { type: 'application/msword' }))).toContain(
      'notes.docx',
    );
  });

  it('rejects files larger than 10 MB', () => {
    const large = new File([new Uint8Array(10 * 1024 * 1024 + 1)], 'scan.pdf', { type: 'application/pdf' });

    expect(documentProblem(large)).toContain('10 Mo');
  });
});
