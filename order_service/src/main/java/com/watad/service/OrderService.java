package com.watad.service;

import com.watad.dto.InventoryResponse;
import com.watad.dto.OrderLineItemsDto;
import com.watad.dto.OrderRequest;
import com.watad.model.Order;
import com.watad.model.OrderLineItems;
import com.watad.repository.OrderRepository;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClient;

import java.util.Arrays;
import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@Transactional
public class OrderService {


    private final OrderRepository orderRepository;
    private final WebClient.Builder webClientBuilder;

    public void placeOrder(OrderRequest orderRequest){
        Order order = new Order();
        order.setOrderNumber(UUID.randomUUID().toString());
        List<OrderLineItems> list = orderRequest.getOrderLineItemsDto()
                .stream()
                .map(this::mapToDto)
                .toList();
        order.setOrderLineItemslist(list);

        List<String> skuCodes = order.getOrderLineItemslist()
                .stream()
                .map(OrderLineItems::getSkuCode).
                toList();
        // call the inventory service if the stock
        // is available
     InventoryResponse [] inventoryResponsesArray =    webClientBuilder.build().get()
                        .uri("http://inventory-service/api/inventory",
                                uriBuilder ->
                                        uriBuilder.queryParam("skuCode",skuCodes)
                                                .build())
                        .retrieve()
                        .bodyToMono(InventoryResponse[].class)
                        .block();
        boolean allProductsInStock = Arrays.stream(inventoryResponsesArray)
                .allMatch(InventoryResponse::isInStock);
        if(allProductsInStock) {
            orderRepository.save(order);
        }else {
            throw new IllegalArgumentException("Product is not in stock,please try again later");
        }
    }

    private OrderLineItems mapToDto(OrderLineItemsDto orderLineItemsDto) {
        OrderLineItems orderLineItems = new OrderLineItems();
            orderLineItems.setPrice(orderLineItemsDto.getPrice());
            orderLineItems.setQuantity(orderLineItemsDto.getQuantity());
            orderLineItems.setSkuCode(orderLineItemsDto.getSkuCode());
            return orderLineItems;
    }
}
