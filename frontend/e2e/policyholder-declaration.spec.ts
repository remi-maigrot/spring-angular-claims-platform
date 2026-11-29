import { expect, test } from '@playwright/test';
import path from 'node:path';
import { ACCOUNTS } from './support/accounts';
import { chooseOption, signIn } from './support/session';

test('a policyholder declares a claim with a supporting document and finds it in their files', async ({
  page,
}) => {
  const description = `Bris de glace sur le pare-brise, impact de gravillon sur la rocade (essai ${Date.now()}).`;
  await signIn(page, ACCOUNTS.policyholder);

  await page.getByTestId('declare-claim').click();
  await chooseOption(page, 'contract-select', /Peugeot 308/);
  await chooseOption(page, 'type-select', 'Bris de glace');
  const yesterday = new Date(Date.now() - 86_400_000).toLocaleDateString('fr-FR');
  await page.getByTestId('incident-date').fill(yesterday);
  await page.getByTestId('estimated-amount').fill('640');
  await page.getByTestId('description').fill(description);
  await page
    .getByTestId('document-input')
    .setInputFiles(path.join(__dirname, 'fixtures', 'constat-amiable.pdf'));
  await expect(page.getByText('constat-amiable.pdf')).toBeVisible();
  await page.getByTestId('submit-claim').click();

  await expect(page).toHaveURL(/\/policyholder\/claims\/\d+$/);
  const reference = (await page.getByTestId('claim-reference').textContent())?.trim() ?? '';
  expect(reference).toMatch(/^SIN-\d{4}-\d{6}$/);
  await expect(page.getByTestId('claim-status')).toHaveText('Déclaré');
  await expect(page.getByText(description)).toBeVisible();
  await expect(page.getByRole('button', { name: 'Télécharger constat-amiable.pdf' })).toBeVisible();

  await page.getByRole('link', { name: 'Mes dossiers' }).first().click();
  await expect(page.getByTestId('claims-table').getByRole('link', { name: reference })).toBeVisible();
});

test('the form refuses a contract that is terminated', async ({ page }) => {
  await signIn(page, 'thomas.girard@example.com');
  await page.getByTestId('declare-claim').click();
  await page.locator('mat-form-field', { has: page.getByTestId('contract-select') }).click();

  await expect(page.getByRole('option', { name: /Volkswagen Golf/ })).toBeDisabled();
});
