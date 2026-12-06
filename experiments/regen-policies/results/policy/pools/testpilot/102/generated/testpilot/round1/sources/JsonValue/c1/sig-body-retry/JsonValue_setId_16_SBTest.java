package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonValue;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;

/**
 * Fixed test for JsonValue#setId(long). The original test failed because JsonValue is
 * declared as an abstract class and therefore cannot be instantiated directly.
 * <p>
 * The fix introduces a simple concrete subclass (TestJsonValue) that extends the
 * abstract JsonValue class without adding any additional behavior. This allows us
 * to create an instance, invoke setId, and verify that the private {@code id}
 * field is correctly updated using reflection.
 */
public class JsonValue_setId_16_SBTest {

    /** Simple concrete subclass used only for testing purposes. */
    private static class TestJsonValue extends JsonValue {
        // No additional implementation required; inherits all behavior from JsonValue.
    }

    @Test
    public void testSetId() throws Exception {
        // Arrange
        JsonValue jsonValue = new TestJsonValue();
        long expectedId = 123456789L;

        // Act
        jsonValue.setId(expectedId);

        // Assert – use reflection to read the private 'id' field
        Field idField = JsonValue.class.getDeclaredField("id");
        idField.setAccessible(true);
        long actualId = idField.getLong(jsonValue);

        assertEquals("The id field should be set to the value passed to setId()", expectedId, actualId);
    }
}
