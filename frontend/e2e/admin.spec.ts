import { expect, test } from '@playwright/test';
import { ACCOUNTS } from './support/accounts';
import { signIn, signOut } from './support/session';

test.beforeEach(async ({ page }) => {
  await signIn(page, ACCOUNTS.admin);
});

test('the dashboard shows claim volumes and the average processing time', async ({ page }) => {
  await expect(page).toHaveURL(/\/admin$/);
  await expect(page.getByTestId('stat-total')).toHaveText(/\d+/);
  await expect(page.getByTestId('stat-average-days')).toHaveText(/\d+,\d j/);
  await expect(
    page.getByRole('list', { name: 'Nombre de sinistres par statut' }).getByRole('listitem'),
  ).toHaveCount(7);
});

test('an administrator runs the documents follow-up and reads its report', async ({ page }) => {
  await page.getByRole('link', { name: 'Traitements' }).click();
  await page.getByTestId('run-follow-up').click();

  const report = page.getByTestId('follow-up-report');
  await expect(report).toContainText('Terminé');
  await expect(page.getByTestId('report-closed')).toHaveText(/\d+/);
  await expect(page.getByRole('cell', { name: /Manuel/ }).first()).toContainText(ACCOUNTS.admin);
});

test('an administrator creates a handler account that can sign in', async ({ page }) => {
  const email = `e2e.gestionnaire.${Date.now()}@horizon-assurances.example`;
  await page.getByRole('link', { name: 'Utilisateurs' }).click();
  await page.getByTestId('create-user').click();
  await page.getByTestId('user-email').fill(email);
  await page.getByTestId('user-first-name').fill('Lucie');
  await page.getByTestId('user-last-name').fill('Martin');
  await page.getByTestId('user-password').fill('Bienvenue-2026');
  await page.getByTestId('user-save').click();

  await page.getByTestId('user-search').fill(email);
  await expect(page.getByTestId('users-table')).toContainText(email);
  await signOut(page);

  await page.getByLabel('Email').fill(email);
  await page.getByLabel('Mot de passe', { exact: true }).fill('Bienvenue-2026');
  await page.getByRole('button', { name: 'Se connecter' }).click();
  await expect(page).toHaveURL(/\/handler$/);
});
