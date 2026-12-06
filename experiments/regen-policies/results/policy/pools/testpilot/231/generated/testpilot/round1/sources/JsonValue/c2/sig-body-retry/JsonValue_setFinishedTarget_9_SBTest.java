package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonValue;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;
import java.lang.reflect.Field;

public class JsonValue_setFinishedTarget_9_SBTest {

    @Test
    public void testSetFinishedTarget() throws Exception {
        // Create a mock of the abstract class that calls real methods where possible
        JsonValue jsonValue = Mockito.mock(JsonValue.class, Mockito.CALLS_REAL_METHODS);

        // Stub setTarget to return a known previous value when called with the new target
        Mockito.doReturn("previousTarget").when(jsonValue).setTarget("newTarget");

        // Invoke the method under test
        Object result = jsonValue.setFinishedTarget("newTarget", true);

        // Verify that the returned value is the stubbed previous target
        assertEquals("previousTarget", result);

        // Verify that the internal isFinished flag was set to true
        Field finishedField = JsonValue.class.getDeclaredField("isFinished");
        finishedField.setAccessible(true);
        assertTrue((Boolean) finishedField.get(jsonValue));

        // Verify that setTarget was called exactly once with the supplied new target
        Mockito.verify(jsonValue, Mockito.times(1)).setTarget("newTarget");
    }
}
