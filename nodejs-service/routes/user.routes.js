const express = require('express');
const router = express.Router();
const UserController = require('../controllers/user.controller');

// POST /api/v1/users
router.post('/', UserController.validateUsers);

module.exports = router;

