// This file can be replaced during build by using the `fileReplacements` array.
// `ng build` replaces `environment.ts` with `environment.prod.ts`.
// The list of file replacements can be found in `angular.json`.
 
export const environment = {
  production: false,  // Set to false for development
  apiUrl: 'https://visitor.aavantikagas.com/visitors',  // Local development API URL
  apiKey: 'YOUR_DEV_API_KEY_HERE',  // Replace with your development API key

  // Timeout settings (customize based on your needs)
  timeoutSettings: {
    requestTimeout: 30000,  // 30 seconds
    sessionTimeout: 3600000,  // 1 hour
  },

  // Logging settings
  logging: {
    level: 'debug',  // Set the logging level (debug, info, warn, error)
    enableConsoleLogging: true,  // Enable logging to the browser console
  },

  // Feature flags to enable or disable features dynamically
  featureFlags: {
    enableNewFeature: true,  // Enable new feature in development
    enableBetaTesting: false,  // Disable beta testing in development
  },

  // Application settings (basic info)
  appSettings: {
    appName: 'Visitor Management System',
    version: '1.0.0',
    supportEmail: 'support@example.com',  // Change this to your support email
  },

  // Environment-specific configurations
  environment: {
    production: false,  // False for development, true for production
    apiKey: 'YOUR_DEV_API_KEY_HERE',  // Replace with actual API key for dev
  },
};

/*
 * For easier debugging in development mode, you can import the following file
 * to ignore zone related error stack frames such as `zone.run`, `zoneDelegate.invokeTask`.
 *
 * This import should be commented out in production mode because it will have a negative impact
 * on performance if an error is thrown.
 */
// import 'zone.js/plugins/zone-error';  // Included with Angular CLI.
