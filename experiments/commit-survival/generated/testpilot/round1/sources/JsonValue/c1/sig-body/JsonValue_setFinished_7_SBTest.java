package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonValue;
import org.junit.Test;
import static org.junit.Assert.*;

public class JsonValue_setFinished_7_SBTest {

    @Test
    public void testSetFinished() throws Exception {
        // Arrange: create a JsonValue instance
        JsonValue jsonValue = new JsonValue();

        // Use reflection to access the private 'isFinished' field
        java.lang.reflect.Field finishedField = JsonValue.class.getDeclaredField("isFinished");
        finishedField.setAccessible(true);

        // Assert the initial state is false (or default)
        assertFalse("isFinished should be false before setFinished()", (Boolean) finishedField.get(jsonValue));

        // Act: invoke the method under test
        jsonValue.setFinished();

        // Assert the state has changed to true
        assertTrue("isFinished should be true after setFinished()", (Boolean) finishedField.get(jsonValue));
    }
}
