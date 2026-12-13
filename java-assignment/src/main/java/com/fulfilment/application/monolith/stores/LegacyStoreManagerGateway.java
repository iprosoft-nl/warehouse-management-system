package com.fulfilment.application.monolith.stores;

import jakarta.enterprise.context.ApplicationScoped;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

@ApplicationScoped
public class LegacyStoreManagerGateway {

  public void createStoreOnLegacySystem(Store store) {
    // just to emulate as this would send this to a legacy system, let's write a temp file with the
    writeToFile(store);
  }

  public void updateStoreOnLegacySystem(Store store) {
    // just to emulate as this would send this to a legacy system, let's write a temp file with the
    writeToFile(store);
  }

  private void writeToFile(Store store) {
    try {
      // Step 1: Create a temporary file
      Path tempFile;

      String prefix = store.name == null ? "store" : store.name;
      tempFile = Files.createTempFile(prefix.length() < 3 ? (prefix + "___").substring(0, 3) : prefix, ".txt");

      // Step 2: Write data to the temporary file
      String content =
          "Store created. [ name ="
              + store.name
              + " ] [ items on stock ="
              + store.quantityProductsInStock
              + "]";
      Files.writeString(tempFile, content);

      // Step 3: Optionally, read the data back to verify
      Files.readString(tempFile);

      // Step 4: Delete the temporary file when done
      Files.delete(tempFile);
    } catch (IOException e) {
      throw new IllegalStateException("Failed to synchronize store with legacy system.", e);
    }
  }
}
