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

    @Override
    public OrderResponse create(OrderRequest request) {

        Customer customer = customerRepository.findById(request.getCustomerId())
                .orElseThrow(() -> new RuntimeException("Customer not found"));

        Measurement measurement = null;
        if (request.getMeasurementId() != null) {
            measurement = measurementRepository.findById(request.getMeasurementId())
                    .orElseThrow(() -> new RuntimeException("Measurement not found"));
        }
        

        OrderEntity order = OrderEntity.builder()
                .customer(customer)
                .measurement(measurement)
                .itemType(request.getItemType())
                .price(request.getPrice())
                .advance(request.getAdvance() == null ? 0.0 : request.getAdvance())
                .deliveryDate(request.getDeliveryDate() == null ?
                        null : LocalDate.parse(request.getDeliveryDate()))
                .urgent(request.isUrgent())
                .build();

        OrderEntity saved = orderRepository.save(order);

        return orderMapper.toResponse(saved);
    }

    @Override
    public OrderResponse getById(Long id) {
        OrderEntity o = orderRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Order not found"));
        return orderMapper.toResponse(o);
    }

    @Override
    public List<OrderResponse> getAll() {
        return orderRepository.findAll()
                .stream()
                .map(orderMapper::toResponse)
                .collect(Collectors.toList());
    }

    @Override
    public OrderResponse updateStatus(Long id, OrderStatusUpdateRequest request) {
        OrderEntity o = orderRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Order not found"));
        o.setStatus(request.getStatus());
        OrderEntity saved = orderRepository.save(o);
        return orderMapper.toResponse(saved);
    }

    @Override
    public OrderResponse assignWorker(Long id, WorkerAssignRequest request) {
        OrderEntity o = orderRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Order not found"));

        Worker w = workerRepository.findById(request.getWorkerId())
                .orElseThrow(() -> new RuntimeException("Worker not found"));

        o.setAssignedWorker(w);

        OrderEntity saved = orderRepository.save(o);
        return orderMapper.toResponse(saved);
    }
    
    @Override
    public OrderResponse update(Long id, OrderRequest request) {

        OrderEntity o = orderRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("Order not found"));

        // Do NOT update customer or measurement here
        // You're only editing item, price, advance, dates, urgent etc.

        o.setItemType(request.getItemType());
        o.setPrice(request.getPrice());
        o.setAdvance(request.getAdvance());
        o.setBalance(request.getPrice() - request.getAdvance());

        if (request.getDeliveryDate() == null || request.getDeliveryDate().isBlank()) {
            o.setDeliveryDate(null);
        } else {
            o.setDeliveryDate(LocalDate.parse(request.getDeliveryDate()));
        }

        o.setUrgent(request.isUrgent());

        OrderEntity saved = orderRepository.save(o);
        return orderMapper.toResponse(saved);
    }



    @Override
    public void delete(Long id) {
        OrderEntity o = orderRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("Order not found"));
        orderRepository.delete(o);
    }

    public List<OrderResponse> getOrdersByStatus(String status) {
        OrderStatus st = OrderStatus.valueOf(status.toUpperCase());
        return orderRepository.findByStatus(st)
                .stream()
                .map(orderMapper::toResponse)
                .toList();
    }

}
