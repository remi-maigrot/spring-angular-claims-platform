/** Same rule as IndemnityCalculator on the server, used only to preview the amount before submitting. */
export function indemnityFor(assessedAmount: number, deductible: number, ceiling: number): number {
  const afterDeductible = Math.max(assessedAmount - deductible, 0);
  return Math.round(Math.min(afterDeductible, ceiling) * 100) / 100;
}
