package com.fulfilment.application.monolith.stores;

import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.transaction.Status;
import jakarta.transaction.Synchronization;
import jakarta.transaction.TransactionSynchronizationRegistry;
import org.jboss.logging.Logger;

@ApplicationScoped
public class StoreAfterCommit {

  private static final Logger LOGGER = Logger.getLogger(StoreAfterCommit.class.getName());

  private final TransactionSynchronizationRegistry transactionSynchronizationRegistry;

  @Inject
  public StoreAfterCommit(TransactionSynchronizationRegistry transactionSynchronizationRegistry) {
    this.transactionSynchronizationRegistry = transactionSynchronizationRegistry;
  }

  public void run(Runnable synchronization) {
    transactionSynchronizationRegistry.registerInterposedSynchronization(
        new Synchronization() {
          @Override
          public void beforeCompletion() {}

          @Override
          public void afterCompletion(int status) {
            if (status != Status.STATUS_COMMITTED) {
              return;
            }
            try {
              synchronization.run();
            } catch (RuntimeException exception) {
              LOGGER.error("Store was committed, but legacy synchronization failed.", exception);
            }
          }
        });
  }
}
