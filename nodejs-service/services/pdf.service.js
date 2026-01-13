const PDFDocument = require('pdfkit');
const fs = require('fs');
const path = require('path');

class PDFService {
    static createPDF(product, res) {
        const doc = new PDFDocument();

        res.setHeader('Content-Type', 'application/pdf');
        res.setHeader('Content-Disposition', `attachment; filename="product-${Date.now()}.pdf"`);

        doc.pipe(res);

        doc.fontSize(20).text('Product Details', { align: 'center' });
        doc.moveDown();
        doc.fontSize(12).text(`Name: ${product.name}`);
        doc.text(`Price: $${product.price || 0}`);

        if (product.description) {
            doc.moveDown();
            doc.text(`Description: ${product.description}`);
        }

        if (product.stockQuantity) {
            doc.text(`Stock: ${product.stockQuantity}`);
        }

        if (product.status) {
            doc.text(`Status: ${product.status}`);
        }

        doc.moveDown();
        doc.fontSize(10).text(`Generated: ${new Date().toLocaleString()}`);

        doc.end();
    }
}

module.exports = PDFService;

