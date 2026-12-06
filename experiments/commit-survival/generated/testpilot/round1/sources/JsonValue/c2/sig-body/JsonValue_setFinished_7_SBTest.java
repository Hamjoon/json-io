package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonValue;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;

/**
 * Test for {@link JsonValue#setFinished()}.
 */
public class JsonValue_setFinished_7_SBTest {

    @Test
    public void testSetFinished() throws Exception {
        // Arrange: create a JsonValue instance (using the default constructor)
        JsonValue jsonValue = new JsonValue();

        // Act: invoke the method under test
        jsonValue.setFinished();

        // Assert: the private field 'isFinished' should now be true
        Field finishedField = JsonValue.class.getDeclaredField("isFinished");
        finishedField.setAccessible(true);
        Object value = finishedField.get(jsonValue);
        assertTrue("JsonValue should be marked as finished after setFinished()", 
                   value instanceof Boolean && (Boolean) value);
    }
}
