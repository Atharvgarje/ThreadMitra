package com.tailor.app.service.impl;

import com.tailor.app.dto.response.BillResponse;
import com.tailor.app.entity.Bill;
import com.tailor.app.entity.OrderEntity;
import com.tailor.app.mapper.BillMapper;
import com.tailor.app.repository.BillRepository;
import com.tailor.app.repository.OrderRepository;
import com.tailor.app.service.BillService;
import lombok.RequiredArgsConstructor;
import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.pdmodel.PDPage;
import org.apache.pdfbox.pdmodel.PDPageContentStream;
import org.apache.pdfbox.pdmodel.common.PDRectangle;
import org.apache.pdfbox.pdmodel.font.PDType1Font;
import org.springframework.stereotype.Service;

import java.io.ByteArrayOutputStream;
import java.time.LocalDateTime;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class BillServiceImpl implements BillService {

    private final BillRepository billRepository;
    private final OrderRepository orderRepository;
    private final BillMapper billMapper;

    @Override
    public BillResponse generateBill(Long orderId) {

        OrderEntity order = orderRepository.findById(orderId)
                .orElseThrow(() -> new RuntimeException("Order not found"));

        // prevent duplicate bill
        Optional<Bill> existing = billRepository.findByOrder_Id(orderId);
        if (existing.isPresent()) {
            return billMapper.toResponse(existing.get());
        }

        String billNumber = nextBillNumber();

        Bill bill = Bill.builder()
                .order(order)
                .billNumber(billNumber)
                .totalAmount(order.getPrice())
                .advance(order.getAdvance())
                .balance(order.getBalance())
                .build();

        Bill saved = billRepository.save(bill);
        return billMapper.toResponse(saved);
    }

    @Override
    public BillResponse getById(Long id) {
        Bill b = billRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Bill not found"));
        return billMapper.toResponse(b);
    }

    @Override
    public BillResponse getByOrderId(Long orderId) {
        Bill b = billRepository.findByOrder_Id(orderId)
                .orElseThrow(() -> new RuntimeException("Bill not found for order"));
        return billMapper.toResponse(b);
    }

    private String nextBillNumber() {
        String year = String.valueOf(LocalDateTime.now().getYear());
        int next = 1;

        Optional<Bill> last = billRepository.findTopByOrderByIdDesc();
        if (last.isPresent()) {
            String lastNum = last.get().getBillNumber();
            if (lastNum != null && lastNum.contains("-")) {
                try {
                    next = Integer.parseInt(lastNum.split("-")[2]) + 1;
                } catch (Exception ignored) {}
            }
        }
        return String.format("BILL-%s-%04d", year, next);
    }

    @Override
    public byte[] generatePdf(Long billId) throws Exception {

        Bill b = billRepository.findById(billId)
                .orElseThrow(() -> new RuntimeException("Bill not found"));

        OrderEntity o = b.getOrder();

        // SAFEGUARDS

        if (o == null)
            throw new IllegalStateException("Bill is linked to a null order");

        if (o.getCustomer() == null)
            throw new IllegalStateException("Order has no customer assigned");

        // PREVENT NULLS FROM BREAKING PDF
        String customerName = safe(o.getCustomer().getName());
        String customerPhone = safe(o.getCustomer().getPhone());
        String customerAddress = safe(o.getCustomer().getAddress());
        String item = safe(o.getItemType());
        String delivery = o.getDeliveryDate() != null ? o.getDeliveryDate().toString() : "N/A";

        double price = safeAmount(b.getTotalAmount());
        double advance = safeAmount(b.getAdvance());
        double balance = safeAmount(b.getBalance());

        try (PDDocument doc = new PDDocument()) {

            PDPage page = new PDPage(PDRectangle.A4);
            doc.addPage(page);

            float pageWidth = page.getMediaBox().getWidth();
            float margin = 40;
            float y = 810;

            try (PDPageContentStream cs = new PDPageContentStream(doc, page)) {

                drawPageBorder(cs, page);
                drawStatusStamp(cs, pageWidth, balance);

                /* ========= HEADER ========= */
                center(cs, pageWidth, PDType1Font.HELVETICA_BOLD, 20, y,
                        "Nirmadeep Ladies Tailor Shop");

                y -= 30;

                center(cs, pageWidth, PDType1Font.HELVETICA_BOLD, 14, y,
                        "INVOICE / BILL");

                y -= 40;

                /* ========= BILL DETAILS ========= */
                float boxHeight = 75;
                drawBox(cs, margin, y - boxHeight, pageWidth - 2 * margin, boxHeight);

                write(cs, margin + 10, y - 15, PDType1Font.HELVETICA_BOLD, 13,
                        "BILL DETAILS");

                write(cs, margin + 10, y - 35, PDType1Font.HELVETICA, 12,
                        "Bill Number: " + safe(b.getBillNumber()));

                write(cs, margin + 260, y - 35, PDType1Font.HELVETICA, 12,
                        "Date: " + safe(b.getCreatedAt() == null ? null : b.getCreatedAt().toString()));

                y -= (boxHeight + 20);


                /* ========= CUSTOMER INFO ========= */
                boxHeight = 80;
                drawBox(cs, margin, y - boxHeight, pageWidth - 2 * margin, boxHeight);

                write(cs, margin + 10, y - 15, PDType1Font.HELVETICA_BOLD, 13,
                        "CUSTOMER INFORMATION");

                write(cs, margin + 10, y - 35, PDType1Font.HELVETICA, 12,
                        "Name: " + customerName);

                write(cs, margin + 260, y - 35, PDType1Font.HELVETICA, 12,
                        "Phone: " + customerPhone);

                write(cs, margin + 10, y - 55, PDType1Font.HELVETICA, 12,
                        "Address: " + customerAddress);

                y -= (boxHeight + 20);


                /* ========= ORDER DETAILS ========= */
                boxHeight = 70;
                drawBox(cs, margin, y - boxHeight, pageWidth - 2 * margin, boxHeight);

                write(cs, margin + 10, y - 15, PDType1Font.HELVETICA_BOLD, 13,
                        "ORDER DETAILS");

                write(cs, margin + 10, y - 35, PDType1Font.HELVETICA, 12,
                        "Order ID: " + o.getId());

                write(cs, margin + 260, y - 35, PDType1Font.HELVETICA, 12,
                        "Item: " + item);

                write(cs, margin + 10, y - 55, PDType1Font.HELVETICA, 12,
                        "Delivery Date: " + delivery);

                y -= (boxHeight + 20);


                /* ========= AMOUNT DETAILS ========= */
                boxHeight = 80;
                drawBox(cs, margin, y - boxHeight, pageWidth - 2 * margin, boxHeight);

                write(cs, margin + 10, y - 15, PDType1Font.HELVETICA_BOLD, 13,
                        "AMOUNT SUMMARY");

                write(cs, margin + 10, y - 35, PDType1Font.HELVETICA, 12,
                        "Total Amount: Rs. " + String.format("%.2f", price));

                write(cs, margin + 260, y - 35, PDType1Font.HELVETICA, 12,
                        "Advance Paid: Rs. " + String.format("%.2f", advance));

                write(cs, margin + 10, y - 55, PDType1Font.HELVETICA_BOLD, 12,
                        "Balance Due: Rs. " + String.format("%.2f", balance));

                y -= (boxHeight + 30);

                drawSignatureBox(cs);

                /* ========= FOOTER ========= */
                center(cs, pageWidth, PDType1Font.HELVETICA_OBLIQUE, 10, y,
                        "Thank you for choosing Nirmadeep Ladies Tailor Shop");
            }

            ByteArrayOutputStream out = new ByteArrayOutputStream();
            doc.save(out);
            return out.toByteArray();
        }
    }



    /* ---------------- SAFETY HELPERS ---------------- */

    private String safe(String s) {
        return (s == null || s.isBlank()) ? "N/A" : s;
    }

    private double safeAmount(Double v) {
        if (v == null) return 0.0;
        return Math.max(v, 0.0);
    }



    /* ---------------- DRAWING HELPERS ---------------- */

    private void drawBox(PDPageContentStream cs, float x, float y, float width, float height) throws Exception {
        cs.addRect(x, y, width, height);
        cs.stroke();
    }

    private void write(PDPageContentStream cs, float x, float y, PDType1Font font, int size, String text)
            throws Exception {

        if (text == null) text = "";

        cs.beginText();
        cs.setFont(font, size);
        cs.newLineAtOffset(x, y);
        cs.showText(text);
        cs.endText();
    }

    private void center(PDPageContentStream cs, float pageWidth, PDType1Font font, int size, float y, String text)
            throws Exception {

        String safeText = safe(text);
        float textWidth = font.getStringWidth(safeText) / 1000 * size;
        float startX = (pageWidth - textWidth) / 2;
        write(cs, startX, y, font, size, safeText);
    }

    private void drawPageBorder(PDPageContentStream cs, PDPage page) throws Exception {
        PDRectangle box = page.getMediaBox();
        cs.addRect(5, 5, box.getWidth() - 10, box.getHeight() - 10);
        cs.stroke();
    }

    private void drawSignatureBox(PDPageContentStream cs) throws Exception {
        float x = 350;
        float y = 120;
        float w = 200;
        float h = 50;

        cs.addRect(x, y, w, h);
        cs.stroke();

        write(cs, x + 10, y + 20, PDType1Font.HELVETICA, 12, "Customer Signature");
    }

    private void drawStatusStamp(PDPageContentStream cs, float pageWidth, double balance) throws Exception {
        String text = balance <= 0 ? "PAID" : "UNPAID";
        PDType1Font font = PDType1Font.HELVETICA_BOLD;

        float fontSize = 36;
        float textWidth = font.getStringWidth(text) / 1000 * fontSize;
        float x = (pageWidth - textWidth) / 2;
        float y = 680;

        cs.beginText();
        cs.setNonStrokingColor(180, 180, 180);
        cs.setFont(font, fontSize);
        cs.newLineAtOffset(x, y);
        cs.showText(text);
        cs.endText();

        cs.setNonStrokingColor(0, 0, 0);
    }
}
