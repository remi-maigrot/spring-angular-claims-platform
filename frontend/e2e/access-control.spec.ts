import { expect, test } from '@playwright/test';
import { ACCOUNTS } from './support/accounts';
import { apiToken, declareClaimThroughApi, signIn } from './support/session';

test.describe('Authentication and access control', () => {
  test('rejects wrong credentials with an explicit message', async ({ page }) => {
    await page.goto('/login');
    await page.getByLabel('Email').fill(ACCOUNTS.policyholder);
    await page.getByLabel('Mot de passe', { exact: true }).fill('mauvais-mot-de-passe');
    await page.getByRole('button', { name: 'Se connecter' }).click();

    await expect(page.getByRole('alert')).toHaveText('Email ou mot de passe incorrect.');
    await expect(page).toHaveURL(/\/login/);
  });

  test('sends each role to its own area and keeps policyholders out of the others', async ({ page }) => {
    await signIn(page, ACCOUNTS.policyholder);
    await expect(page).toHaveURL(/\/policyholder$/);

    await page.goto('/admin/users');
    await expect(page).toHaveURL(/\/policyholder$/);
    await page.goto('/handler');
    await expect(page).toHaveURL(/\/policyholder$/);
  });

  test("a policyholder cannot open another policyholder's claim, even by its URL", async ({
    page,
    request,
  }) => {
    const othersClaim = await declareClaimThroughApi(
      request,
      'thomas.girard@example.com',
      'AUT-2025-005317',
      'Rayure profonde sur la portière avant gauche, constatée sur le parking du travail.',
    );

    await signIn(page, ACCOUNTS.policyholder);
    await page.goto(`/policyholder/claims/${othersClaim.id}`);
    await expect(page.getByText('Ce dossier est introuvable.')).toBeVisible();

    const token = await apiToken(request, ACCOUNTS.policyholder);
    const response = await request.get(`/api/claims/${othersClaim.id}`, {
      headers: { Authorization: `Bearer ${token}` },
    });
    expect(response.status()).toBe(404);
  });

  test('an expired or forged token sends the user back to the login page', async ({ page }) => {
    await page.goto('/login');
    await page.evaluate(() => {
      sessionStorage.setItem(
        'claims.session',
        JSON.stringify({
          accessToken: 'forged.token.value',
          expiresAt: new Date(Date.now() + 3_600_000).toISOString(),
          user: {
            id: 1,
            email: 'x@example.com',
            firstName: 'X',
            lastName: 'Y',
            role: 'POLICYHOLDER',
            enabled: true,
          },
        }),
      );
    });
    await page.goto('/policyholder');

    await expect(page).toHaveURL(/\/login\?expired=true/);
    await expect(page.getByText('Votre session a expiré')).toBeVisible();
  });
});
