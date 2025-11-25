package com.tailor.app.service.impl;

import com.tailor.app.exception.NotFoundException;
import com.tailor.app.dto.request.OrderRequest;
import com.tailor.app.dto.request.OrderStatusUpdateRequest;
import com.tailor.app.dto.request.WorkerAssignRequest;
import com.tailor.app.dto.response.OrderResponse;
import com.tailor.app.entity.*;
import com.tailor.app.mapper.OrderMapper;
import com.tailor.app.repository.*;
import com.tailor.app.service.OrderService;
import lombok.RequiredArgsConstructor;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.List;
import java.util.stream.Collectors;
@Service
@RequiredArgsConstructor
public class OrderServiceImpl implements OrderService {

    private final OrderRepository orderRepository;
    private final CustomerRepository customerRepository;
    private final WorkerRepository workerRepository;
    private final MeasurementRepository measurementRepository;
    private final OrderMapper orderMapper;

    /* --------------------------------------------------
        CREATE ORDER
    -------------------------------------------------- */
    @Override
    public OrderResponse create(OrderRequest request) {

        validateOrderInputs(request);

        Customer customer = customerRepository.findById(request.getCustomerId())
                .orElseThrow(() -> new NotFoundException("Customer not found"));

        Measurement measurement = null;
        if (request.getMeasurementId() != null) {
            measurement = measurementRepository.findById(request.getMeasurementId())
                    .orElseThrow(() -> new NotFoundException("Measurement not found"));
        }

        OrderEntity order = OrderEntity.builder()
                .customer(customer)
                .measurement(measurement)
                .itemType(request.getItemType().trim())
                .price(request.getPrice())
                .advance(request.getAdvance() == null ? 0.0 : request.getAdvance())
                .deliveryDate(request.getDeliveryDate() == null ?
                        null : LocalDate.parse(request.getDeliveryDate()))
                .urgent(request.isUrgent())
                .build();

        OrderEntity saved = orderRepository.save(order);
        return orderMapper.toResponse(saved);
    }

    /* --------------------------------------------------
        GET BY ID
    -------------------------------------------------- */
    @Override
    public OrderResponse getById(Long id) {
        OrderEntity o = orderRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("Order not found"));
        return orderMapper.toResponse(o);
    }

    /* --------------------------------------------------
        GET ALL
    -------------------------------------------------- */
    @Override
    public List<OrderResponse> getAll() {
        return orderRepository.findAll()
                .stream()
                .map(orderMapper::toResponse)
                .toList();
    }

    /* --------------------------------------------------
        UPDATE STATUS
    -------------------------------------------------- */
    @Override
    public OrderResponse updateStatus(Long id, OrderStatusUpdateRequest request) {

        OrderEntity o = orderRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("Order not found"));

        if (request.getStatus() == null)
            throw new IllegalArgumentException("Status cannot be null");

        o.setStatus(request.getStatus());

        return orderMapper.toResponse(orderRepository.save(o));
    }

    /* --------------------------------------------------
        ASSIGN WORKER
    -------------------------------------------------- */
    @Override
    public OrderResponse assignWorker(Long id, WorkerAssignRequest request) {

        OrderEntity o = orderRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("Order not found"));

        Worker w = workerRepository.findById(request.getWorkerId())
                .orElseThrow(() -> new NotFoundException("Worker not found"));

        o.setAssignedWorker(w);

        return orderMapper.toResponse(orderRepository.save(o));
    }

    /* --------------------------------------------------
        UPDATE ORDER
    -------------------------------------------------- */
    @Override
    public OrderResponse update(Long id, OrderRequest request) {

        validateOrderInputs(request);

        OrderEntity o = orderRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("Order not found"));

        o.setItemType(request.getItemType());
        o.setPrice(request.getPrice());
        o.setAdvance(request.getAdvance());
        o.setBalance(request.getPrice() - request.getAdvance());

        if (request.getDeliveryDate() == null || request.getDeliveryDate().isBlank()) {
            o.setDeliveryDate(null);
        } else {
            LocalDate date = LocalDate.parse(request.getDeliveryDate());
            if (date.isBefore(LocalDate.now()))
                throw new IllegalArgumentException("Delivery date cannot be in the past");
            o.setDeliveryDate(date);
        }

        o.setUrgent(request.isUrgent());

        return orderMapper.toResponse(orderRepository.save(o));
    }

    /* --------------------------------------------------
        DELETE
    -------------------------------------------------- */
    @Override
    public void delete(Long id) {
        OrderEntity o = orderRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("Order not found"));
        orderRepository.delete(o);
    }

    /* --------------------------------------------------
        GET BY STATUS
    -------------------------------------------------- */
    @Override
    public List<OrderResponse> getOrdersByStatus(String status) {
        OrderStatus st = OrderStatus.valueOf(status.toUpperCase());
        return orderRepository.findByStatus(st)
                .stream()
                .map(orderMapper::toResponse)
                .toList();
    }

    /* --------------------------------------------------
        PAGINATION
    -------------------------------------------------- */
    @Override
    public Page<OrderResponse> getAllPaged(int page, int size) {
        Pageable pageable = PageRequest.of(page, size, Sort.by("id").descending());

        return orderRepository.findAll(pageable)
                .map(orderMapper::toResponse);
    }

    /* --------------------------------------------------
        VALIDATION METHOD
    -------------------------------------------------- */
    private void validateOrderInputs(OrderRequest request) {

        if (request.getItemType() == null || request.getItemType().trim().isEmpty())
            throw new IllegalArgumentException("Item type cannot be empty");

        if (request.getPrice() == null || request.getPrice() < 0)
            throw new IllegalArgumentException("Price must be 0 or positive");

        if (request.getAdvance() != null && request.getAdvance() < 0)
            throw new IllegalArgumentException("Advance must be 0 or positive");

        if (request.getAdvance() != null && request.getAdvance() > request.getPrice())
            throw new IllegalArgumentException("Advance cannot be more than price");

        if (request.getDeliveryDate() != null && !request.getDeliveryDate().isBlank()) {
            LocalDate date = LocalDate.parse(request.getDeliveryDate());
            if (date.isBefore(LocalDate.now()))
                throw new IllegalArgumentException("Delivery date cannot be in the past");
        }
    }
}
