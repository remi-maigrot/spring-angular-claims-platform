import { expect, Page, test } from '@playwright/test';
import path from 'node:path';
import { ACCOUNTS } from './support/accounts';
import { declareClaimThroughApi, signIn, signOut } from './support/session';

async function openFromQueue(page: Page, reference: string): Promise<void> {
  await page.getByTestId('filter-reference').fill(reference);
  await page.getByTestId('queue-table').getByRole('link', { name: reference }).click();
  await expect(page.getByTestId('claim-reference')).toHaveText(reference);
}

async function confirmDialog(page: Page, comment?: string): Promise<void> {
  if (comment) {
    const field = page.getByTestId('dialog-comment');
    // The dialog is still animating when it first becomes visible: focus it before typing.
    await field.click();
    await field.fill(comment);
    await expect(field).toHaveValue(comment);
  }
  await page.getByTestId('dialog-confirm').click();
}

test('a claim goes from declaration to a second-approved acceptance, with a documents request on the way', async ({
  page,
  request,
}) => {
  const claim = await declareClaimThroughApi(
    request,
    ACCOUNTS.policyholder,
    'HAB-2025-011734',
    'Dégât des eaux venant de l’appartement du dessus, plafond de la chambre effondré.',
  );

  await test.step('the handler takes charge and asks for documents', async () => {
    await signIn(page, ACCOUNTS.handler);
    await openFromQueue(page, claim.reference);
    await page.getByTestId('action-assign').click();
    await expect(page.getByTestId('claim-status')).toHaveText('En instruction');

    await page.getByTestId('action-request-documents').click();
    await confirmDialog(page, 'Merci de joindre le constat amiable dégât des eaux signé avec votre voisin.');
    await expect(page.getByTestId('claim-status')).toHaveText('Pièces demandées');
    await signOut(page);
  });

  await test.step('the policyholder adds the document and answers', async () => {
    await signIn(page, ACCOUNTS.policyholder);
    await page.goto(`/policyholder/claims/${claim.id}`);
    await expect(page.getByTestId('documents-request')).toContainText('constat amiable dégât des eaux');
    await page
      .getByTestId('document-input')
      .setInputFiles(path.join(__dirname, 'fixtures', 'constat-amiable.pdf'));
    await page.getByTestId('upload-documents').click();
    await expect(page.getByRole('button', { name: 'Télécharger constat-amiable.pdf' })).toBeVisible();
    await page.getByTestId('submit-documents').click();
    await confirmDialog(page);
    await expect(page.getByTestId('claim-status')).toHaveText('En instruction');
    await signOut(page);
  });

  await test.step('above the threshold, the acceptance waits for a second handler', async () => {
    await signIn(page, ACCOUNTS.handler);
    await openFromQueue(page, claim.reference);
    await page.getByTestId('action-accept').click();
    const amount = page.getByTestId('assessed-amount');
    await amount.click();
    await amount.fill('18250');
    await expect(amount).toHaveValue('18250');
    await expect(page.getByTestId('indemnity-preview')).toContainText('18 000,00');
    await expect(page.getByTestId('second-approval-warning')).toBeVisible();
    await page.getByTestId('dialog-confirm').click();

    await expect(page.getByTestId('pending-approval')).toBeVisible();
    await expect(page.getByTestId('claim-status')).toHaveText('En instruction');
    await expect(page.getByTestId('action-approve')).toHaveCount(0);
    await signOut(page);
  });

  await test.step('another handler approves and the history keeps track of both', async () => {
    await signIn(page, ACCOUNTS.secondHandler);
    await openFromQueue(page, claim.reference);
    await page.getByTestId('action-approve').click();
    await confirmDialog(page, 'Montant cohérent avec le devis de l’entreprise de plâtrerie.');

    await expect(page.getByTestId('claim-status')).toHaveText('Accepté');
    await expect(page.getByTestId('indemnity-amount')).toContainText('18 000,00');
    await expect(page.getByText('proposée par Julien Mercier')).toBeVisible();
  });
});

test('a handler cannot act on a claim assigned to a colleague', async ({ page, request }) => {
  await signIn(page, ACCOUNTS.handler);
  await page.getByTestId('filter-mine').click();
  await expect(page.getByTestId('queue-table')).toBeVisible();
  await signOut(page);

  const claim = await declareClaimThroughApi(
    request,
    ACCOUNTS.policyholder,
    'AUT-2025-004821',
    'Rétroviseur droit arraché par un véhicule qui ne s’est pas arrêté, plaque relevée par un témoin.',
  );
  await signIn(page, ACCOUNTS.secondHandler);
  await openFromQueue(page, claim.reference);
  await page.getByTestId('action-assign').click();
  await signOut(page);

  await signIn(page, ACCOUNTS.handler);
  await openFromQueue(page, claim.reference);
  await expect(page.getByTestId('action-accept')).toHaveCount(0);
  await expect(page.getByTestId('action-reject')).toHaveCount(0);
});
