package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonValue;
import com.cedarsoftware.io.JsonWriter;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;

/**
 * Fixed test for {@link JsonValue#getId()}.
 * <p>
 * The original test failed because {@code JsonValue} is abstract and cannot be instantiated
 * directly.  The fix creates an anonymous concrete subclass that implements the single abstract
 * {@code writeJson} method with a no‑op implementation.  This allows us to instantiate the class,
 * set the private {@code id} field via reflection, and verify that {@code getId()} returns the
 * expected value.
 * </p>
 */
public class JsonValue_getId_15_SBTest {

    @Test
    public void testGetId() throws Exception {
        // Arrange: create a concrete instance of the abstract JsonValue class
        JsonValue jsonValue = new JsonValue() {
            @Override
            public void writeJson(JsonWriter writer) {
                // No‑op implementation – not needed for this test
            }
        };

        // Use reflection to set the private 'id' field
        Field idField = JsonValue.class.getDeclaredField("id");
        idField.setAccessible(true);
        long expectedId = 123456789L;
        idField.setLong(jsonValue, expectedId);

        // Act: invoke the method under test
        long actualId = jsonValue.getId();

        // Assert: verify that the returned id matches the value we set
        assertEquals("JsonValue#getId() should return the value of the private 'id' field",
                     expectedId, actualId);
    }
}
