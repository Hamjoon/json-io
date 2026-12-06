package com.cedarsoftware.io;

import com.cedarsoftware.io.MetaUtils;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests for {@link MetaUtils#safelyIgnoreException(Runnable)}.
 */
public class MetaUtils_safelyIgnoreException_16_STest {

    @Test
    public void testSafelyIgnoreException() {
        // 1) Verify that a normal Runnable is executed.
        final int[] counter = {0};
        Runnable normal = () -> counter[0]++;
        MetaUtils.safelyIgnoreException(normal);
        assertEquals("Runnable should have been executed once", 1, counter[0]);

        // 2) Verify that an exception thrown by the Runnable is ignored.
        Runnable throwing = Mockito.mock(Runnable.class);
        Mockito.doThrow(new IllegalStateException("expected")).when(throwing).run();

        // The call must not propagate the exception.
        MetaUtils.safelyIgnoreException(throwing);

        // Ensure the Runnable's run() method was indeed invoked.
        Mockito.verify(throwing, Mockito.times(1)).run();
    }
}
