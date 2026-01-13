const EmailService = require('../services/email.service');

class UserController {
    // POST /api/v1/users
    static validateUsers(req, res) {
        try {
            const { users } = req.body;

            if (!users || !Array.isArray(users) || users.length === 0) {
                return res.status(400).json({
                    success: false,
                    error: 'Users array is required'
                });
            }

            const processedUsers = EmailService.processUsers(users);

            // إرجاع النتيجة
            return res.json({
                success: true,
                count: processedUsers.length,
                data: processedUsers
            });

        } catch (error) {
            return res.status(500).json({
                success: false,
                error: error.message
            });
        }
    }
}

module.exports = UserController;

