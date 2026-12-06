package com.cedarsoftware.io;

import org.junit.Test;
import static org.junit.Assert.*;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.atomic.AtomicReference;

public class SealedSupplierTest {

    @Test
    public void testInitialStateIsUnsealed() {
        SealedSupplier supplier = new SealedSupplier();
        // The supplier should start un‑sealed, i.e. `false`.
        assertEquals(Boolean.FALSE, supplier.get());
    }

    @Test
    public void testSealChangesStateToTrue() {
        SealedSupplier supplier = new SealedSupplier();
        // Before sealing the state is false.
        assertEquals(Boolean.FALSE, supplier.get());

        // seal() has package‑private visibility, the test lives in the same package.
        supplier.seal();

        // After sealing the state must be true.
        assertEquals(Boolean.TRUE, supplier.get());
    }

    @Test
    public void testSealIsIdempotent() {
        SealedSupplier supplier = new SealedSupplier();

        supplier.seal();
        assertEquals(Boolean.TRUE, supplier.get());

        // Sealing again must leave the state unchanged (still true).
        supplier.seal();
        assertEquals(Boolean.TRUE, supplier.get());
    }

    @Test
    public void testSealVisibilityAcrossThreads() throws Exception {
        final SealedSupplier supplier = new SealedSupplier();
        final CountDownLatch sealLatch = new CountDownLatch(1);
        final CountDownLatch readLatch = new CountDownLatch(1);
        final AtomicReference<Boolean> observedValue = new AtomicReference<>(null);

        // Thread that will seal the supplier.
        Thread sealingThread = new Thread(() -> {
            try {
                // Wait until the main thread is ready to read.
                sealLatch.await();
                supplier.seal();
                // Signal that sealing is done.
                readLatch.countDown();
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }
        });

        sealingThread.start();

        // Main thread checks the value before sealing.
        assertEquals(Boolean.FALSE, supplier.get());

        // Allow the sealing thread to proceed.
        sealLatch.countDown();

        // Wait until sealing is performed.
        readLatch.await();

        // After the sealing thread has run, the value must be true.
        assertEquals(Boolean.TRUE, supplier.get());

        sealingThread.join();
    }

    @Test
    public void testConcurrentReadersObserveSealedStateEventually() throws Exception {
        final SealedSupplier supplier = new SealedSupplier();
        final int readerCount = 10;
        final CountDownLatch startLatch = new CountDownLatch(1);
        final CountDownLatch doneLatch = new CountDownLatch(readerCount);
        final AtomicReference<Boolean> finalObserved = new AtomicReference<>(null);

        // Readers continuously poll get() until they see true.
        for (int i = 0; i < readerCount; i++) {
            new Thread(() -> {
                try {
                    startLatch.await(); // wait for the go‑signal
                    while (true) {
                        Boolean value = supplier.get();
                        if (Boolean.TRUE.equals(value)) {
                            finalObserved.compareAndSet(null, true);
                            break;
                        }
                    }
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                } finally {
                    doneLatch.countDown();
                }
            }).start();
        }

        // Give the readers a moment to start and block on the latch.
        Thread.sleep(50);
        // Release readers.
        startLatch.countDown();

        // Seal after a short pause.
        Thread.sleep(100);
        supplier.seal();

        // Wait for all readers to finish.
        doneLatch.await();

        // All readers should have observed the sealed state.
        assertTrue(finalObserved.get());
        assertEquals(Boolean.TRUE, supplier.get());
    }
}
