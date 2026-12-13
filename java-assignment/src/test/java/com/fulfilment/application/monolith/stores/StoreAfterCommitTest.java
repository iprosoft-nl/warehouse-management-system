package com.fulfilment.application.monolith.stores;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;

import jakarta.transaction.Status;
import jakarta.transaction.Synchronization;
import jakarta.transaction.TransactionSynchronizationRegistry;
import java.lang.reflect.Proxy;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.AtomicReference;
import org.junit.jupiter.api.Test;

class StoreAfterCommitTest {

  @Test
  void runsGatewayActionOnlyAfterCommit() {
    var synchronization = new AtomicReference<Synchronization>();
    var afterCommit = new StoreAfterCommit(registryCapturing(synchronization));
    var calls = new AtomicInteger();

    afterCommit.run(calls::incrementAndGet);

    assertEquals(0, calls.get());
    synchronization.get().afterCompletion(Status.STATUS_COMMITTED);
    assertEquals(1, calls.get());
  }

  @Test
  void doesNotRunGatewayActionAfterRollback() {
    var synchronization = new AtomicReference<Synchronization>();
    var afterCommit = new StoreAfterCommit(registryCapturing(synchronization));
    var calls = new AtomicInteger();

    afterCommit.run(calls::incrementAndGet);
    synchronization.get().afterCompletion(Status.STATUS_ROLLEDBACK);

    assertEquals(0, calls.get());
  }

  @Test
  void downstreamFailureDoesNotEscapeAndCannotUndoCommittedChange() {
    var synchronization = new AtomicReference<Synchronization>();
    var afterCommit = new StoreAfterCommit(registryCapturing(synchronization));
    var calls = new AtomicInteger();
    afterCommit.run(() -> {
      calls.incrementAndGet();
      throw new IllegalStateException("legacy unavailable");
    });

    assertDoesNotThrow(() -> synchronization.get().afterCompletion(Status.STATUS_COMMITTED));
    assertEquals(1, calls.get());
  }

  private static TransactionSynchronizationRegistry registryCapturing(
      AtomicReference<Synchronization> synchronization) {
    return (TransactionSynchronizationRegistry)
        Proxy.newProxyInstance(
            TransactionSynchronizationRegistry.class.getClassLoader(),
            new Class<?>[] {TransactionSynchronizationRegistry.class},
            (proxy, method, args) -> {
              if (method.getName().equals("registerInterposedSynchronization")) {
                synchronization.set((Synchronization) args[0]);
              }
              return null;
            });
  }
}
