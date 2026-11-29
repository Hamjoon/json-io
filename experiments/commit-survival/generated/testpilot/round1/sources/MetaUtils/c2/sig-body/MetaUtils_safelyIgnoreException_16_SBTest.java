package com.cedarsoftware.io;

import com.cedarsoftware.io.MetaUtils;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.concurrent.atomic.AtomicBoolean;

public class MetaUtils_safelyIgnoreException_16_SBTest {

    @Test
    public void testSafelyIgnoreException() {
        // Scenario 1: runnable completes without throwing
        AtomicBoolean normalRun = new AtomicBoolean(false);
        Runnable normalRunnable = () -> normalRun.set(true);
        // should not throw any exception
        MetaUtils.safelyIgnoreException(normalRunnable);
        assertTrue("Runnable should have been executed", normalRun.get());

        // Scenario 2: runnable throws an exception – it must be ignored
        AtomicBoolean exceptionRun = new AtomicBoolean(false);
        Runnable throwingRunnable = () -> {
            exceptionRun.set(true);
            throw new RuntimeException("expected");
        };
        // The call must not propagate the exception
        try {
            MetaUtils.safelyIgnoreException(throwingRunnable);
        } catch (Throwable t) {
            fail("Exception should have been ignored by safelyIgnoreException");
        }
        assertTrue("Runnable that throws should still have been executed before exception", exceptionRun.get());
    }
}
