const { defineConfig } = require('@playwright/test');

module.exports = defineConfig({
    testDir: './src/test',
    fullyParallel: true,
    workers: 2,
    reporter: 'list',

    use: {
        baseURL: process.env.BASE_URL || 'http://localhost:8082',
        browserName: 'chromium',
        headless: true
    },

    timeout: 30000
});
