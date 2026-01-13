export const environment = {
  production: true,
  apiUrl: {
    auth: '/api/auth',      // Proxied through Nginx
    email: '/api/email'     // Proxied through Nginx
  },
  appName: 'SecureHub',
  version: '1.0.0'
};

