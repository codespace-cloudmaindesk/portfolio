const { test, expect } = require('@playwright/test');

const pages = [
    '/',
    '/about',
    '/experience',
    '/projects',
    '/certifications',
    '/education',
    '/skills',
    '/professionalDevelopment',
    '/contact'
];

const viewports = [
    { width: 320, height: 740 },
    { width: 375, height: 812 },
    { width: 430, height: 932 },
    { width: 768, height: 1024 },
    { width: 1024, height: 768 },
    { width: 1366, height: 900 },
    { width: 1920, height: 1080 }
];

for (const path of pages) {
    test.describe(`Responsive layout: ${path}`, () => {
        for (const viewport of viewports) {
            test(`${viewport.width} x ${viewport.height}`, async ({ page }) => {
                await page.setViewportSize(viewport);

                const response = await page.goto(path);

                expect(response).not.toBeNull();
                expect(response.status()).toBeLessThan(400);

                await expect(page.locator('body')).toBeVisible();

                const dimensions = await page.evaluate(() => ({
                    documentWidth: document.documentElement.scrollWidth,
                    viewportWidth: document.documentElement.clientWidth
                }));

                expect(
                    dimensions.documentWidth,
                    `Horizontal overflow at ${viewport.width}px`
                ).toBeLessThanOrEqual(dimensions.viewportWidth);
            });
        }
    });
}

test('mobile navigation opens and closes', async ({ page }) => {
    await page.setViewportSize({ width: 375, height: 812 });
    await page.goto('/');

    const toggle = page.locator('.nav-toggle');
    const menu = page.locator('.nav-menu');
    const overlay = page.locator('.nav-overlay');

    await expect(toggle).toBeVisible();
    await toggle.click();

    await expect(menu).toHaveClass(/active/);
    await expect(overlay).toHaveClass(/active/);

    await overlay.click();

    await expect(menu).not.toHaveClass(/active/);
    await expect(overlay).not.toHaveClass(/active/);
});

test('only the current desktop navigation link is active', async ({ page }) => {
    await page.setViewportSize({ width: 1366, height: 900 });

    await page.goto('/experience');

    const desktopLinks = page.locator('.desktop-nav a.active');

    await expect(desktopLinks).toHaveCount(1);

    await expect(
        page.locator('.desktop-nav a[aria-current="page"]')
    ).toHaveText('Experience');
});