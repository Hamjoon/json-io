package com.cedarsoftware.io;

import com.cedarsoftware.io.MetaUtils;
import org.junit.Test;
import java.util.concurrent.Callable;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests for {@link MetaUtils#safelyIgnoreException(Callable, Object)}.
 */
public class MetaUtils_safelyIgnoreException_15_STest {

    @Test
    public void testSafelyIgnoreException() throws Exception {
        // 1️⃣ Successful callable – should return the callable's result.
        Callable<String> success = () -> "result";
        String successResult = MetaUtils.safelyIgnoreException(success, "default");
        assertEquals("result", successResult);

        // 2️⃣ Callable that throws – should return the supplied default value.
        @SuppressWarnings("unchecked")
        Callable<String> failing = (Callable<String>) Mockito.mock(Callable.class);
        Mockito.when(failing.call()).thenThrow(new RuntimeException("boom"));

        String failureResult = MetaUtils.safelyIgnoreException(failing, "default");
        assertEquals("default", failureResult);

        // Verify that the mock was indeed invoked.
        Mockito.verify(failing).call();
    }
}
