package com.tailor.app.service;

import com.tailor.app.dto.request.OrderRequest;
import com.tailor.app.dto.request.OrderStatusUpdateRequest;
import com.tailor.app.dto.request.WorkerAssignRequest;
import com.tailor.app.dto.response.OrderResponse;

import java.util.List;

public interface OrderService {

    OrderResponse create(OrderRequest request);

    OrderResponse getById(Long id);

    List<OrderResponse> getAll();

    OrderResponse updateStatus(Long id, OrderStatusUpdateRequest request);

    OrderResponse assignWorker(Long id, WorkerAssignRequest request);
    
    OrderResponse update(Long id, OrderRequest request);

    void delete(Long id);
    public List<OrderResponse> getOrdersByStatus(String status);
}
