import { indemnityFor } from './indemnity';

describe('indemnityFor', () => {
  it('subtracts the deductible from the assessed damage', () => {
    expect(indemnityFor(1500, 300, 20000)).toBe(1200);
  });

  it('never returns a negative amount', () => {
    expect(indemnityFor(120, 300, 20000)).toBe(0);
  });

  it('caps the indemnity at the contract ceiling', () => {
    expect(indemnityFor(45000, 300, 20000)).toBe(20000);
  });
});
