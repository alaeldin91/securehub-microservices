export const environment = {
  production: false,
  apiUrl: {
    auth: 'http://localhost:5051',      // خدمة المصادقة
    product: 'http://localhost:5055',   // خدمة المنتجات
    email: 'http://localhost:3000'      // خدمة البريد الإلكتروني
  },
  appName: 'SecureHub Dev',
  version: '1.0.0-dev'
};

