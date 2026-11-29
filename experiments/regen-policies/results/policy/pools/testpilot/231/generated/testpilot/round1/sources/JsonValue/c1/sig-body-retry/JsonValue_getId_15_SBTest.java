package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonValue;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;

/**
 * Fixed test for {@link JsonValue#getId()}.
 * <p>
 * The original test attempted to instantiate {@code JsonValue} directly, but
 * {@code JsonValue} is declared {@code abstract}, which caused a compilation error.
 * To resolve this we create a simple concrete subclass used only for testing the
 * {@code getId()} method. No abstract methods need to be overridden because
 * {@code JsonValue} does not declare any; the subclass merely makes the class
 * instantiable.
 */
public class JsonValue_getId_15_SBTest {

    /** Concrete subclass used solely for testing the protected/ private state of JsonValue. */
    private static class TestJsonValue extends JsonValue {
        // No additional behaviour required for this test.
    }

    @Test
    public void testGetId() throws Exception {
        // Arrange: create a JsonValue instance via the concrete test subclass
        JsonValue jsonValue = new TestJsonValue();

        // Use reflection to set the private 'id' field to a known value
        Field idField = JsonValue.class.getDeclaredField("id");
        idField.setAccessible(true);
        long expectedId = 123456789L;
        idField.setLong(jsonValue, expectedId);

        // Act: retrieve the id via the public getter
        long actualId = jsonValue.getId();

        // Assert: the getter should return the value we set
        assertEquals("JsonValue#getId() should return the value of the private id field",
                     expectedId, actualId);
    }
}
