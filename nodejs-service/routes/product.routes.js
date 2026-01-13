const express = require('express');
const router = express.Router();
const ProductController = require('../controllers/product.controller');

// POST /api/v1/product/pdf
router.post('/pdf', ProductController.generatePDF);

module.exports = router;

