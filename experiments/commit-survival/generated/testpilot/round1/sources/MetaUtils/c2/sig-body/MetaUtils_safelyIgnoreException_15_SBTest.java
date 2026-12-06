package com.cedarsoftware.io;

import com.cedarsoftware.io.MetaUtils;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.concurrent.Callable;
import org.mockito.Mockito;

/**
 * Tests for {@link MetaUtils#safelyIgnoreException(Callable, Object)}.
 */
public class MetaUtils_safelyIgnoreException_15_SBTest {

    @Test
    public void testSafelyIgnoreException() throws Exception {
        // 1. Callable that returns a value – the method should return that value.
        @SuppressWarnings("unchecked")
        Callable<String> successCallable = (Callable<String>) Mockito.mock(Callable.class);
        Mockito.when(successCallable.call()).thenReturn("result");
        String success = MetaUtils.safelyIgnoreException(successCallable, "default");
        assertEquals("result", success);

        // 2. Callable that throws an exception – the method should return the supplied default.
        @SuppressWarnings("unchecked")
        Callable<String> failingCallable = (Callable<String>) Mockito.mock(Callable.class);
        Mockito.when(failingCallable.call()).thenThrow(new RuntimeException("boom"));
        String fallback = MetaUtils.safelyIgnoreException(failingCallable, "default");
        assertEquals("default", fallback);

        // 3. Callable that throws and the default value is null – should return null.
        Callable<Object> nullDefaultCallable = () -> { throw new Exception("oops"); };
        Object nullResult = MetaUtils.safelyIgnoreException(nullDefaultCallable, null);
        assertNull(nullResult);
    }
}
