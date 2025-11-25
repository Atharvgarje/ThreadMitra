package com.tailor.app.controller;

import com.tailor.app.dto.response.BillResponse;
import com.tailor.app.service.BillService;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/bills")
@RequiredArgsConstructor
public class BillController {

    private final BillService billService;

    @PostMapping("/{orderId}")
    public ResponseEntity<BillResponse> generate(@PathVariable @Valid Long orderId) {
        return ResponseEntity.status(201).body(billService.generateBill(orderId));
    }

    @GetMapping("/{id}")
    public ResponseEntity<BillResponse> getById(@PathVariable Long id) {
        return ResponseEntity.ok(billService.getById(id));
    }

    @GetMapping("/order/{orderId}")
    public ResponseEntity<BillResponse> getByOrder(@PathVariable Long orderId) {
        return ResponseEntity.ok(billService.getByOrderId(orderId));
    }

    @GetMapping("/{id}/pdf")
    public ResponseEntity<byte[]> downloadPdf(@PathVariable Long id) {
        try {
            byte[] pdf = billService.generatePdf(id);

            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_PDF);
            headers.setContentDispositionFormData("attachment", "bill-" + id + ".pdf");

            return ResponseEntity.ok().headers(headers).body(pdf);

        } catch (Exception e) {
            e.printStackTrace();  // <<< SHOW REAL ERROR IN BACKEND CONSOLE
            throw new RuntimeException(e); // <<< DON’T HIDE IT
        }
    }

    }
