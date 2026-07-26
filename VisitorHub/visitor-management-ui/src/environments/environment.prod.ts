export const environment = {
  production: true,  // Set to true for production
  apiUrl: 'https://visitor.aavantikagas.com/visitors',  // Replace with your actual production API URL
  apiKey: 'YOUR_PROD_API_KEY_HERE',  // Replace with your production API key

  timeoutSettings: {
    requestTimeout: 30000,  // 30 seconds
    sessionTimeout: 3600000,  // 1 hour
  },

  logging: {
    level: 'info',  // Set to a less verbose level for production
    enableConsoleLogging: false,  // Disable logging to the console in production
  },

  featureFlags: {
    enableNewFeature: false,  // Disable new features in production
    enableBetaTesting: false,  // Disable beta testing in production
  },

  appSettings: {
    appName: 'Visitor Management System',
    version: '1.0.0',
    supportEmail: 'support@example.com',  // Change this to your actual support email
  },

  environment: {
    production: true,  // True for production
    apiKey: 'YOUR_PROD_API_KEY_HERE',  // Replace with actual production API key
  },
};
