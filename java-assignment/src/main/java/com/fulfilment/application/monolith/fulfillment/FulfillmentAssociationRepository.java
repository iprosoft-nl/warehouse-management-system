package com.fulfilment.application.monolith.fulfillment;

import io.quarkus.hibernate.orm.panache.PanacheRepository;
import jakarta.enterprise.context.ApplicationScoped;
import java.util.List;

@ApplicationScoped
public class FulfillmentAssociationRepository implements PanacheRepository<FulfillmentAssociation> {

  public boolean exists(Long productId, Long storeId, Long warehouseId) {
    return count("product.id = ?1 and store.id = ?2 and warehouse.id = ?3",
        productId, storeId, warehouseId) > 0;
  }

  public boolean existsWarehouseForStore(Long storeId, Long warehouseId) {
    return count("store.id = ?1 and warehouse.id = ?2", storeId, warehouseId) > 0;
  }

  public boolean existsProductForWarehouse(Long productId, Long warehouseId) {
    return count("product.id = ?1 and warehouse.id = ?2", productId, warehouseId) > 0;
  }

  public long countWarehousesForProductAtStore(Long productId, Long storeId) {
    return getEntityManager().createQuery(
        "select count(distinct association.warehouse.id) from FulfillmentAssociation association "
            + "where association.product.id = :productId and association.store.id = :storeId",
        Long.class)
        .setParameter("productId", productId)
        .setParameter("storeId", storeId)
        .getSingleResult();
  }

  public long countWarehousesForStore(Long storeId) {
    return getEntityManager().createQuery(
        "select count(distinct association.warehouse.id) from FulfillmentAssociation association "
            + "where association.store.id = :storeId",
        Long.class)
        .setParameter("storeId", storeId)
        .getSingleResult();
  }

  public long countProductsForWarehouse(Long warehouseId) {
    return getEntityManager().createQuery(
        "select count(distinct association.product.id) from FulfillmentAssociation association "
            + "where association.warehouse.id = :warehouseId",
        Long.class)
        .setParameter("warehouseId", warehouseId)
        .getSingleResult();
  }

  public List<FulfillmentAssociation> findForStore(Long storeId) {
    return list("store.id = ?1 order by id", storeId);
  }
}
