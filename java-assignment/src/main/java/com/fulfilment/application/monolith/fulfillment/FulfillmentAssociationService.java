package com.fulfilment.application.monolith.fulfillment;

import com.fulfilment.application.monolith.products.Product;
import com.fulfilment.application.monolith.stores.Store;
import com.fulfilment.application.monolith.warehouses.adapters.database.DbWarehouse;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.persistence.EntityManager;
import jakarta.persistence.LockModeType;
import jakarta.transaction.Transactional;
import jakarta.ws.rs.WebApplicationException;
import java.util.List;

@ApplicationScoped
public class FulfillmentAssociationService {

  private static final long MAX_WAREHOUSES_PER_PRODUCT_PER_STORE = 2;
  private static final long MAX_WAREHOUSES_PER_STORE = 3;
  private static final long MAX_PRODUCTS_PER_WAREHOUSE = 5;

  private final EntityManager entityManager;
  private final FulfillmentAssociationRepository associationRepository;

  public FulfillmentAssociationService(
      EntityManager entityManager, FulfillmentAssociationRepository associationRepository) {
    this.entityManager = entityManager;
    this.associationRepository = associationRepository;
  }

  @Transactional
  public FulfillmentAssociationResponse associate(FulfillmentAssociationRequest request) {
    if (request == null || request.productId() == null || request.storeId() == null
        || request.warehouseId() == null) {
      throw new WebApplicationException("Product, store, and warehouse ids are required.", 422);
    }

    Product product = entityManager.find(Product.class, request.productId(), LockModeType.PESSIMISTIC_WRITE);
    Store store = entityManager.find(Store.class, request.storeId(), LockModeType.PESSIMISTIC_WRITE);
    DbWarehouse warehouse = entityManager.find(
        DbWarehouse.class, request.warehouseId(), LockModeType.PESSIMISTIC_WRITE);

    if (product == null) {
      throw new WebApplicationException("Product with id '" + request.productId() + "' does not exist.", 404);
    }
    if (store == null) {
      throw new WebApplicationException("Store with id '" + request.storeId() + "' does not exist.", 404);
    }
    if (warehouse == null) {
      throw new WebApplicationException("Warehouse with id '" + request.warehouseId() + "' does not exist.", 404);
    }
    if (warehouse.archivedAt != null) {
      throw new WebApplicationException("An archived warehouse cannot fulfill products.", 409);
    }
    if (associationRepository.exists(product.id, store.id, warehouse.id)) {
      throw new WebApplicationException("This product, store, and warehouse are already associated.", 409);
    }
    if (associationRepository.countWarehousesForProductAtStore(product.id, store.id)
        >= MAX_WAREHOUSES_PER_PRODUCT_PER_STORE) {
      throw new WebApplicationException("A product can use at most two warehouses per store.", 422);
    }
    if (associationRepository.countWarehousesForStore(store.id) >= MAX_WAREHOUSES_PER_STORE
        && !associationRepository.existsWarehouseForStore(store.id, warehouse.id)) {
      throw new WebApplicationException("A store can use at most three different warehouses.", 422);
    }
    if (associationRepository.countProductsForWarehouse(warehouse.id) >= MAX_PRODUCTS_PER_WAREHOUSE
        && !associationRepository.existsProductForWarehouse(product.id, warehouse.id)) {
      throw new WebApplicationException("A warehouse can store at most five different products.", 422);
    }

    var association = new FulfillmentAssociation();
    association.product = product;
    association.store = store;
    association.warehouse = warehouse;
    associationRepository.persist(association);

    return toResponse(association);
  }

  @Transactional
  public List<FulfillmentAssociationResponse> listForStore(Long storeId) {
    if (storeId == null || entityManager.find(Store.class, storeId) == null) {
      throw new WebApplicationException("Store with id '" + storeId + "' does not exist.", 404);
    }
    return associationRepository.findForStore(storeId).stream().map(this::toResponse).toList();
  }

  @Transactional
  public void remove(Long associationId) {
    if (associationId == null || !associationRepository.deleteById(associationId)) {
      throw new WebApplicationException(
          "Fulfillment association with id '" + associationId + "' does not exist.", 404);
    }
  }

  private FulfillmentAssociationResponse toResponse(FulfillmentAssociation association) {
    return new FulfillmentAssociationResponse(
        association.id, association.product.id, association.store.id, association.warehouse.id);
  }
}
