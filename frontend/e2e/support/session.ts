import { APIRequestContext, expect, Page } from '@playwright/test';
import { DEMO_PASSWORD } from './accounts';

export async function signIn(page: Page, email: string): Promise<void> {
  await page.goto('/login');
  await page.getByLabel('Email').fill(email);
  await page.getByLabel('Mot de passe', { exact: true }).fill(DEMO_PASSWORD);
  await page.getByRole('button', { name: 'Se connecter' }).click();
  await expect(page).not.toHaveURL(/\/login/);
}

export async function signOut(page: Page): Promise<void> {
  await page.getByTestId('user-menu').click();
  await page.getByTestId('logout').click();
  await expect(page).toHaveURL(/\/login/);
}

export async function apiToken(request: APIRequestContext, email: string): Promise<string> {
  const response = await request.post('/api/auth/login', { data: { email, password: DEMO_PASSWORD } });
  expect(response.ok()).toBeTruthy();
  return ((await response.json()) as { accessToken: string }).accessToken;
}

/** Declares a claim through the API so that a scenario starts from a known, fresh file. */
export async function declareClaimThroughApi(
  request: APIRequestContext,
  email: string,
  contractNumber: string,
  description: string,
): Promise<{ id: number; reference: string }> {
  const token = await apiToken(request, email);
  const headers = { Authorization: `Bearer ${token}` };
  const contracts = (await (await request.get('/api/contracts', { headers })).json()) as {
    id: number;
    contractNumber: string;
    type: 'AUTO' | 'HOME';
  }[];
  const contract = contracts.find((candidate) => candidate.contractNumber === contractNumber);
  expect(contract, `contract ${contractNumber}`).toBeDefined();
  const yesterday = new Date(Date.now() - 86_400_000).toISOString().slice(0, 10);
  const response = await request.post('/api/claims', {
    headers,
    data: {
      contractId: contract!.id,
      type: contract!.type === 'AUTO' ? 'COLLISION' : 'WATER_DAMAGE',
      incidentDate: yesterday,
      description,
      estimatedAmount: 2400,
    },
  });
  expect(response.status()).toBe(201);
  return (await response.json()) as { id: number; reference: string };
}

/** Opens a Material select by clicking its form field: the floating label otherwise intercepts the click. */
export async function chooseOption(page: Page, selectTestId: string, option: string | RegExp): Promise<void> {
  await page.locator('mat-form-field', { has: page.getByTestId(selectTestId) }).click();
  await page.getByRole('option', { name: option }).click();
}
