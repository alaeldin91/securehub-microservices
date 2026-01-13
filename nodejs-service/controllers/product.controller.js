const PDFService = require('../services/pdf.service');

class ProductController {
    // POST /api/v1/product/pdf
    static generatePDF(req, res) {
        try {
            const product = req.body;

            if (!product || !product.name) {
                return res.status(400).json({
                    success: false,
                    error: 'Product name is required'
                });
            }

            // إنشاء PDF
            PDFService.createPDF(product, res);

        } catch (error) {
            return res.status(500).json({
                success: false,
                error: error.message
            });
        }
    }
}

module.exports = ProductController;

