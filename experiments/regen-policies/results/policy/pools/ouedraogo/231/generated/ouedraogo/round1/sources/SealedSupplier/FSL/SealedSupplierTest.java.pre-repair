package com.cedarsoftware.io;

import com.cedarsoftware.io.SealedSupplier;
import org.junit.Test;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;
import java.util.function.Supplier;

import static org.junit.Assert.*;

public class SealedSupplierTest {

    @Test
    public void testInitialStateIsUnsealed() {
        SealedSupplier supplier = new SealedSupplier();
        Boolean result = supplier.get();
        assertNotNull("Result should never be null", result);
        assertFalse("Initial state must be false (unsealed)", result);
    }

    @Test
    public void testSealChangesStateToTrue() {
        SealedSupplier supplier = new SealedSupplier();
        supplier.seal();
        assertTrue("After seal() the state must be true", supplier.get());
    }

    @Test
    public void testSealIsIdempotent() {
        SealedSupplier supplier = new SealedSupplier();
        supplier.seal();
        supplier.seal(); // second call should have no adverse effect
        assertTrue("State must remain true after multiple seal() calls", supplier.get());
    }

    @Test
    public void testSupplierInterfaceCompatibility() {
        Supplier<Boolean> supplier = new SealedSupplier(); // verify it can be used as a Supplier
        assertFalse("Before sealing, supplier should return false", supplier.get());
        ((SealedSupplier) supplier).seal();
        assertTrue("After sealing, supplier should return true", supplier.get());
    }

    @Test
    public void testConcurrentSealVisibility() throws InterruptedException {
        final SealedSupplier supplier = new SealedSupplier();
        final CountDownLatch sealStarted = new CountDownLatch(1);
        final CountDownLatch sealDone = new CountDownLatch(1);

        Thread sealer = new Thread(() -> {
            sealStarted.countDown(); // signal that we are about to seal
            supplier.seal();         // perform the seal
            sealDone.countDown();    // signal that seal is complete
        });

        sealer.start();

        // Wait until the sealer thread has started its work
        assertTrue("Sealer thread should start promptly", sealStarted.await(1, TimeUnit.SECONDS));

        // At this point the seal may or may not have happened yet; we just wait for it.
        boolean seenTrue = false;
        for (int i = 0; i < 10 && !seenTrue; i++) {
            if (Boolean.TRUE.equals(supplier.get())) {
                seenTrue = true;
                break;
            }
            // Brief pause to give the other thread a chance to run
            Thread.sleep(10);
        }

        // Ensure the seal thread finished
        assertTrue("Seal thread should finish promptly", sealDone.await(1, TimeUnit.SECONDS));

        assertTrue("Main thread must eventually see true after seal()", seenTrue);
    }
}
