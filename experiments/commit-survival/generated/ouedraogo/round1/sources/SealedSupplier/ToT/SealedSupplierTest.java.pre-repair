package com.cedarsoftware.io;

import com.cedarsoftware.io.SealedSupplier;
import org.junit.Test;

import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

import java.util.concurrent.CountDownLatch;
import java.util.concurrent.atomic.AtomicBoolean;

/**
 * Comprehensive JUnit‑4 test suite for {@link SealedSupplier}.
 *
 * <p>Three “experts” contributed the following test ideas:</p>
 *
 * <ul>
 *   <li><strong>Expert 1</strong> – Verify the default (un‑sealed) state.</li>
 *   <li><strong>Expert 2</strong> – Verify that {@code seal()} changes the state to {@code true}
 *       and that the change is visible to subsequent {@code get()} calls.</li>
 *   <li><strong>Expert 3</strong> – Verify thread‑visibility guarantees provided by the
 *       {@code volatile} field and that calling {@code seal()} repeatedly is idempotent.</li>
 * </ul>
 *
 * <p>The tests below combine these ideas into a single, self‑contained test class.</p>
 */
public class SealedSupplierTest {

    /**
     * Expert 1: The supplier must return {@code false} before it is sealed.
     */
    @Test
    public void testInitialStateIsUnsealed() {
        SealedSupplier supplier = new SealedSupplier();
        assertThat("Initially the supplier should be unsealed (false)", supplier.get(), is(false));
    }

    /**
     * Expert 2: After calling {@code seal()}, {@code get()} must return {@code true}.
     */
    @Test
    public void testSealChangesStateToTrue() {
        SealedSupplier supplier = new SealedSupplier();
        supplier.seal();                       // invoke the package‑private method
        assertThat("After seal() the supplier should report true", supplier.get(), is(true));
    }

    /**
     * Expert 3: Re‑sealing must be idempotent – the state stays {@code true}
     * and no exception is thrown.
     */
    @Test
    public void testSealIsIdempotent() {
        SealedSupplier supplier = new SealedSupplier();
        supplier.seal();   // first seal
        assertTrue(supplier.get());

        // second seal – should have no effect and certainly no failure
        supplier.seal();
        assertTrue("Second seal() call must keep the state true", supplier.get());
    }

    /**
     * Expert 3: Visibility test – a thread that calls {@code seal()} must cause
     * another thread reading {@code get()} to see the updated value.
     *
     * <p>We use a {@link CountDownLatch} to orchestrate the two threads and an
     * {@link AtomicBoolean} to capture the observed value.</p>
     */
    @Test
    public void testVolatileVisibilityAcrossThreads() throws Exception {
        final SealedSupplier supplier = new SealedSupplier();
        final CountDownLatch sealReady = new CountDownLatch(1);
        final CountDownLatch readDone = new CountDownLatch(1);
        final AtomicBoolean observed = new AtomicBoolean(false);

        // Thread that will seal the supplier
        Thread sealer = new Thread(() -> {
            try {
                // Wait a moment to ensure the reader has started and is blocked on latch
                Thread.sleep(50);
                supplier.seal();
            } catch (InterruptedException ignored) {
            } finally {
                sealReady.countDown(); // signal that sealing has happened
            }
        });

        // Thread that reads the supplier after sealReady is counted down
        Thread reader = new Thread(() -> {
            try {
                sealReady.await(); // wait until seal() is performed
                observed.set(supplier.get());
            } catch (InterruptedException ignored) {
            } finally {
                readDone.countDown(); // signal that reading is complete
            }
        });

        // Start both threads
        reader.start();
        sealer.start();

        // Wait for both to finish (timeout to avoid hanging tests)
        assertTrue("Reader thread should finish promptly", readDone.await(2, java.util.concurrent.TimeUnit.SECONDS));
        assertTrue("Observed value must be true after seal()", observed.get());
    }
}
