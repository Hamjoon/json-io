package com.cedarsoftware.io;

import com.cedarsoftware.io.MetaUtils;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;
import java.util.concurrent.Callable;

public class MetaUtils_safelyIgnoreException_15_SBTest {

    @Test
    public void testSafelyIgnoreException() throws Exception {
        // Scenario 1: Callable completes normally – the returned value should be used.
        Callable<String> normalCallable = () -> "result";
        String normalResult = MetaUtils.safelyIgnoreException(normalCallable, "default");
        assertEquals("result", normalResult);

        // Scenario 2: Callable throws an exception – the default value should be returned.
        @SuppressWarnings("unchecked")
        Callable<String> throwingCallable = (Callable<String>) Mockito.mock(Callable.class);
        Mockito.when(throwingCallable.call()).thenThrow(new RuntimeException("boom"));
        String fallbackResult = MetaUtils.safelyIgnoreException(throwingCallable, "default");
        assertEquals("default", fallbackResult);
    }
}
