package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonValue;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;
import java.lang.reflect.Field;

/**
 * Tests for {@link JsonValue#setFinishedTarget(Object, boolean)}.
 */
public class JsonValue_setFinishedTarget_9_SBTest {

    @Test
    public void testSetFinishedTarget() throws Exception {
        // Arrange: create a mock JsonValue that calls real methods for concrete logic
        JsonValue spy = Mockito.mock(JsonValue.class, Mockito.CALLS_REAL_METHODS);

        // Stub the (possibly abstract) setTarget method to return a known sentinel value
        final Object sentinel = new Object();
        Mockito.doReturn(sentinel).when(spy).setTarget(Mockito.any());

        // Act: invoke the method under test
        Object returned = spy.setFinishedTarget("myPayload", true);

        // Assert: the returned value is the sentinel from setTarget
        assertSame("setFinishedTarget should return the value from setTarget", sentinel, returned);

        // Verify that setTarget was called exactly once with the supplied payload
        Mockito.verify(spy, Mockito.times(1)).setTarget("myPayload");

        // Use reflection to read the private 'isFinished' field and verify it was set
        Field isFinishedField = JsonValue.class.getDeclaredField("isFinished");
        isFinishedField.setAccessible(true);
        boolean isFinished = (boolean) isFinishedField.get(spy);
        assertTrue("isFinished flag should be true after setFinishedTarget(true)", isFinished);
    }
}
