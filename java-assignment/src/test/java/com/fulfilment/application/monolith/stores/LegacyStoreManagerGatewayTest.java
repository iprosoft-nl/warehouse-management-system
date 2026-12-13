package com.fulfilment.application.monolith.stores;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertThrows;

import org.junit.jupiter.api.Test;

class LegacyStoreManagerGatewayTest {

  private final LegacyStoreManagerGateway gateway = new LegacyStoreManagerGateway();

  @Test
  void createsStoreOnLegacySystem() {
    assertDoesNotThrow(() -> gateway.createStoreOnLegacySystem(new Store("Postman Store")));
  }

  @Test
  void updatesStoreOnLegacySystem() {
    assertDoesNotThrow(() -> gateway.updateStoreOnLegacySystem(new Store("Postman Store")));
  }

  @Test
  void handlesNullAndShortNamesWhenCreatingTemporaryFiles() {
    assertDoesNotThrow(() -> gateway.createStoreOnLegacySystem(new Store(null)));
    assertDoesNotThrow(() -> gateway.updateStoreOnLegacySystem(new Store("A")));
  }

  @Test
  void wrapsFilesystemFailures() {
    var store = new Store("x".repeat(300));

    assertThrows(IllegalStateException.class, () -> gateway.createStoreOnLegacySystem(store));
  }
}
