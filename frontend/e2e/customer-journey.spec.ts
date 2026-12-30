import { expect, test } from '@playwright/test';

function localInputTime(offsetMinutes: number) {
  const date = new Date(Date.now() + offsetMinutes * 60_000);
  date.setMinutes(date.getMinutes() - date.getTimezoneOffset());
  return date.toISOString().slice(0, 16);
}

test('customer can register, manage a garage vehicle, plan, and reserve a charger', async ({ page }) => {
  const email = `e2e-${Date.now()}@example.test`;
  await page.goto('/');

  await page.getByRole('link', { name: 'EV garage' }).click();
  await page.getByRole('button', { name: 'Create account' }).click();
  await page.getByLabel('Email').fill(email);
  await page.getByLabel('Password').fill('VOLTway-test-2026!');
  const registrationResponse = page.waitForResponse(response => response.url().endsWith('/auth/register'));
  await page.getByRole('button', { name: 'Create account', exact: true }).click();
  const registered = await registrationResponse;
  expect(await registered.json()).not.toHaveProperty('refreshToken');
  await expect.poll(async () => (await page.context().cookies()).some(cookie => cookie.name === 'voltway_refresh' && cookie.httpOnly)).toBe(true);
  await expect(page.getByRole('status')).toContainText('Account created');
  await page.reload();
  await expect(page.getByText(`Signed in as ${email}`)).toBeVisible();

  await page.getByRole('button', { name: 'Add your first vehicle' }).click();
  await page.getByLabel('Nickname').fill('Roadrunner');
  await page.getByLabel('Manufacturer').fill('VOLTWAY Test Motors');
  await page.getByLabel('Model', { exact: true }).fill('E1');
  await page.getByRole('button', { name: 'Add to garage' }).click();
  await expect(page.getByRole('heading', { name: 'Roadrunner' })).toBeVisible();

  await page.getByRole('button', { name: 'Vehicle details' }).click();
  await expect(page.getByText('User-provided specifications')).toBeVisible();
  await page.getByRole('button', { name: 'Done' }).click();

  await page.getByRole('link', { name: 'Journey planner' }).click();
  await page.getByRole('button', { name: 'Calculate energy estimate' }).click();
  await expect(page.getByText('km straight-line estimate')).toBeVisible();

  await page.getByRole('link', { name: 'Bookings' }).click();
  const charger = page.getByLabel('Available virtual charger');
  await expect(charger.locator('option').nth(1)).toBeAttached({ timeout: 10_000 });
  await charger.selectOption({ index: 1 });
  const reservationOffset = 1440 + (Date.now() % 720);
  await page.getByLabel('Start time').fill(localInputTime(reservationOffset));
  await page.getByLabel('End time').fill(localInputTime(reservationOffset + 60));
  await page.getByRole('button', { name: 'Reserve charger' }).click();
  await expect(page.locator('.booking-success')).toContainText('Reservation confirmed');
  await expect(page.getByText('CONFIRMED', { exact: true })).toBeVisible();
  await page.getByRole('button', { name: 'Cancel reservation' }).click();
  await expect(page.locator('.booking-success')).toContainText('Reservation cancelled');
  await expect(page.getByText('CANCELLED', { exact: true })).toBeVisible();

  await page.getByRole('link', { name: 'EV garage' }).click();
  await page.getByRole('button', { name: 'Delete vehicle' }).click();
  await page.getByRole('button', { name: 'Remove vehicle' }).click();
  await expect(page.getByRole('heading', { name: 'Your garage is ready' })).toBeVisible();
});
