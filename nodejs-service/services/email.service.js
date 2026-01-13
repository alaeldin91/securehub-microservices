const validator = require('validator');

const PUBLIC_DOMAINS = [
    'gmail.com', 'yahoo.com', 'hotmail.com', 'outlook.com',
    'live.com', 'icloud.com', 'aol.com', 'mail.com',
    'protonmail.com', 'zoho.com', 'yandex.com'
];

class EmailService {

    static isValidEmail(email) {
        return validator.isEmail(email);
    }

    static getDomain(email) {
        return email.split('@')[1].toLowerCase();
    }

    static getEmailType(email) {
        const domain = this.getDomain(email);
        return PUBLIC_DOMAINS.includes(domain) ? 'PUBLIC' : 'OFFICIAL';
    }

    static processUsers(users) {
        return users.map(user => ({
            ...user,
            emailType: this.getEmailType(user.email)
        }));
    }
}

module.exports = EmailService;

