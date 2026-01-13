// Simple Node.js service for email validation testing
const express = require('express');
const app = express();
const port = 3000;

// Enable CORS
app.use((req, res, next) => {
    res.header('Access-Control-Allow-Origin', '*');
    res.header('Access-Control-Allow-Methods', 'GET, POST, PUT, DELETE, OPTIONS');
    res.header('Access-Control-Allow-Headers', 'Origin, X-Requested-With, Content-Type, Accept, Authorization');
    next();
});

app.use(express.json());

// Mock users data
const mockUsers = [
    {
        name: "Ahmed Ali",
        email: "ahmed@gmail.com",
        emailType: "PUBLIC"
    },
    {
        name: "Sara Mohamed",
        email: "sara@company.com",
        emailType: "OFFICIAL"
    },
    {
        name: "Omar Hassan",
        email: "omar@yahoo.com",
        emailType: "PUBLIC"
    },
    {
        name: "Suliman Hassan",
        email: "suliman.hassan@securehub.com",
        emailType: "OFFICIAL"
    }
];

// Email validation endpoint
app.get('/api/v1/users', (req, res) => {
    const email = req.query.email;

    console.log(`Received email validation request for: ${email}`);

    if (!email) {
        // Return all users if no email specified
        return res.json({
            success: true,
            count: mockUsers.length,
            data: mockUsers
        });
    }

    // Filter users by email
    const matchingUsers = mockUsers.filter(user =>
        user.email.toLowerCase() === email.toLowerCase()
    );

    const response = {
        success: true,
        count: matchingUsers.length,
        data: matchingUsers
    };

    console.log(`Response:`, response);
    res.json(response);
});

// Health check endpoint
app.get('/health', (req, res) => {
    res.json({ status: 'OK', service: 'Email Validation Service' });
});

app.listen(port, () => {
    console.log(`Email Validation Service running at http://localhost:${port}`);
    console.log(`Available endpoints:`);
    console.log(`  GET /api/v1/users - Get all users or validate specific email`);
    console.log(`  GET /api/v1/users?email=test@example.com - Validate specific email`);
    console.log(`  GET /health - Health check`);
});
