package com.fulfilment.application.monolith.fulfillment;

public record FulfillmentAssociationRequest(Long productId, Long storeId, Long warehouseId) {}
