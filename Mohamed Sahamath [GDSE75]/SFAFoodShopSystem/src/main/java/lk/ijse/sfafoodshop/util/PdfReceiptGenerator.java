package lk.ijse.sfafoodshop.util;

import lk.ijse.sfafoodshop.model.CartItem;
import lk.ijse.sfafoodshop.model.Customer;
import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.pdmodel.PDPage;
import org.apache.pdfbox.pdmodel.PDPageContentStream;
import org.apache.pdfbox.pdmodel.font.PDType1Font;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

public class PdfReceiptGenerator {
    private PdfReceiptGenerator() {}
    public static Path generate(int orderId, Customer customer, List<CartItem> items, double grandTotal, String orderDateTime) throws Exception {
        Path receiptDir = Path.of("receipts");
        Files.createDirectories(receiptDir);
        Path filePath = receiptDir.resolve("receipt_" + orderId + ".pdf");
        try (PDDocument document = new PDDocument()) {
            PDPage page = new PDPage();
            document.addPage(page);
            try (PDPageContentStream content = new PDPageContentStream(document, page)) {
                float y = 760;
                content.beginText();
                content.setFont(PDType1Font.HELVETICA_BOLD, 18);
                content.newLineAtOffset(50, y);
                content.showText("SFA Food Shop");
                content.endText();

                y -= 25; writeLine(content, y, "Receipt Number: " + orderId);
                y -= 16; writeLine(content, y, "Date & Time: " + orderDateTime);
                y -= 16; writeLine(content, y, "Customer: " + customer.getCustomerName());
                y -= 16; writeLine(content, y, "Phone: " + customer.getPhoneNumber());
                y -= 16; writeLine(content, y, "Address: " + customer.getAddress());
                y -= 30; writeLine(content, y, "Items:");
                y -= 18; writeLine(content, y, "--------------------------------------------------------------");
                for (CartItem item : items) {
                    y -= 18;
                    writeLine(content, y, item.getProductName() + " | Qty: " + item.getQuantity() + " | Unit: " +
                            String.format("%.2f", item.getUnitPrice()) + " | Total: " + String.format("%.2f", item.getLineTotal()));
                }
                y -= 20; writeLine(content, y, "--------------------------------------------------------------");
                y -= 18; writeLine(content, y, "Grand Total: LKR " + String.format("%.2f", grandTotal));
                y -= 18; writeLine(content, y, "Thank you for shopping with SFA Food Shop.");
            }
            document.save(filePath.toFile());
        }
        return filePath;
    }

    public static Path generate(int orderId, Customer customer, List<CartItem> items, java.time.LocalDateTime orderDateTime) throws Exception {
        double grandTotal = 0.0;
        for (CartItem item : items) {
            grandTotal += item.getLineTotal();
        }
        return generate(orderId, customer, items, grandTotal, orderDateTime.toString().replace("T", " "));
    }

    private static void writeLine(PDPageContentStream content, float y, String text) throws Exception {
        content.beginText();
        content.setFont(PDType1Font.HELVETICA, 12);
        content.newLineAtOffset(50, y);
        content.showText(text);
        content.endText();
    }
}
