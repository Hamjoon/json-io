package com.cedarsoftware.io;

import com.cedarsoftware.io.MetaUtils;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;
import java.util.concurrent.atomic.AtomicBoolean;

public class MetaUtils_safelyIgnoreException_16_STest {

    @Test
    public void testSafelyIgnoreException() {
        // Scenario 1: Runnable completes normally
        AtomicBoolean flag = new AtomicBoolean(false);
        Runnable normalRunnable = () -> flag.set(true);
        MetaUtils.safelyIgnoreException(normalRunnable);
        assertTrue("Runnable should have been executed", flag.get());

        // Scenario 2: Runnable throws an exception which must be ignored
        Runnable throwingRunnable = Mockito.mock(Runnable.class);
        Mockito.doThrow(new IllegalStateException("boom")).when(throwingRunnable).run();

        try {
            MetaUtils.safelyIgnoreException(throwingRunnable);
        } catch (Exception e) {
            fail("Exception should have been ignored by safelyIgnoreException");
        }

        // Verify that the runnable's run method was still invoked exactly once
        Mockito.verify(throwingRunnable, Mockito.times(1)).run();
    }
}
