package com.cedarsoftware.io;

import com.cedarsoftware.io.MetaUtils;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests for {@link MetaUtils#safelyIgnoreException(Runnable)}.
 */
public class MetaUtils_safelyIgnoreException_16_SBTest {

    @Test
    public void testSafelyIgnoreException() {
        // -----------------------------------------------------------------
        // 1. Verify that a Runnable which throws is ignored and the exception
        //    does not propagate out of safelyIgnoreException.
        // -----------------------------------------------------------------
        Runnable throwingRunnable = Mockito.mock(Runnable.class);
        Mockito.doThrow(new RuntimeException("expected")).when(throwingRunnable).run();

        // The call must not throw; if it does, the test will fail automatically.
        MetaUtils.safelyIgnoreException(throwingRunnable);

        // Ensure the runnable's run() method was indeed invoked.
        Mockito.verify(throwingRunnable, Mockito.times(1)).run();

        // -----------------------------------------------------------------
        // 2. Verify that a normal Runnable is executed exactly once.
        // -----------------------------------------------------------------
        final boolean[] executed = {false};
        Runnable normalRunnable = () -> executed[0] = true;

        MetaUtils.safelyIgnoreException(normalRunnable);

        assertTrue("The normal runnable should have been executed", executed[0]);
    }
}
