package com.tailor.app.service;

import com.tailor.app.dto.response.BillResponse;

public interface BillService {
    BillResponse generateBill(Long orderId);
    BillResponse getById(Long id);
    BillResponse getByOrderId(Long orderId);
    byte[] generatePdf(Long billId) throws Exception;
}
