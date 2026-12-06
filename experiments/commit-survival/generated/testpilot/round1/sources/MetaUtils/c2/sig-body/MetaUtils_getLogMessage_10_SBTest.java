package com.cedarsoftware.io;

import com.cedarsoftware.io.MetaUtils;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;
import org.mockito.MockedStatic;
import org.mockito.stubbing.Answer;

public class MetaUtils_getLogMessage_10_SBTest {

    @Test
    public void testGetLogMessage() {
        // Mock the static helper that converts arguments to JSON strings
        try (MockedStatic<MetaUtils> mocked = Mockito.mockStatic(MetaUtils.class)) {
            // Default behavior for any arg: return its toString()
            mocked.when(() -> MetaUtils.getJsonStringToMaxLength(Mockito.any(), Mockito.anyInt()))
                  .thenAnswer((Answer<String>) invocation -> {
                      Object arg = invocation.getArgument(0);
                      // Simulate a simple JSON‑like representation
                      return arg == null ? "null" : arg.toString();
                  });

            // First scenario: two arguments
            String methodName = "myMethod";
            Object[] args = new Object[]{"abc", 123};
            int argCharLen = 5; // length is irrelevant because we stubbed the method
            String result = MetaUtils.getLogMessage(methodName, args, argCharLen);
            // Expected format: methodName(arg1  arg2)
            assertEquals("myMethod(abc  123)", result);

            // Second scenario: no arguments
            Object[] emptyArgs = new Object[0];
            String emptyResult = MetaUtils.getLogMessage(methodName, emptyArgs, argCharLen);
            assertEquals("myMethod()", emptyResult);
        }
    }
}
