package com.cedarsoftware.io;

import com.cedarsoftware.io.MetaUtils;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;
import java.util.concurrent.Callable;
import static org.mockito.Mockito.*;

public class MetaUtils_safelyIgnoreException_15_STest {

    @Test
    public void testSafelyIgnoreException() throws Exception {
        // Scenario 1: Callable completes normally – the returned value should be used.
        Callable<String> successfulCallable = () -> "result";
        String value = MetaUtils.safelyIgnoreException(successfulCallable, "default");
        assertEquals("result", value);

        // Scenario 2: Callable throws an exception – the default value should be returned
        // and the exception must be ignored.
        @SuppressWarnings("unchecked")
        Callable<String> failingCallable = mock(Callable.class);
        when(failingCallable.call()).thenThrow(new RuntimeException("boom"));

        String fallback = MetaUtils.safelyIgnoreException(failingCallable, "default");
        assertEquals("default", fallback);

        // Verify that the callable was indeed invoked.
        verify(failingCallable, times(1)).call();
    }
}
