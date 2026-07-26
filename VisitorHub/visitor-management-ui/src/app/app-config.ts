import { environment } from '../environments/environment';

export const AppConfig = {
    apiUrl: environment.apiUrl,
    acceptanceUrl: '/visitors/visit-acceptance/',
    rejectionUrl: '/visitors/visit-rejection/',
    acceptViaEmailUrl: '/visitors/email-accept/',
    rejectViaEmailUrl: '/visitors/email-reject/',
    fetchEmailVisitor: '/visitors/email-fetch/',
    fetchVisitorImageUrl: '/visitors/image/',

    featureFlags: {
        enableNewFeature: true,
        enableBetaTesting: false,
    },

    appSettings: {
        appName: 'Visitor Management System',
        version: '1.0.0',
        supportEmail: 'support@example.com',
    },

    timeoutSettings: {
        requestTimeout: 30000,
        sessionTimeout: 3600000,
    },

    logging: {
        level: 'debug',
        enableConsoleLogging: true,
    },

    environment: {
        production: environment.production,
        apiKey: environment.apiKey,
    },
};
