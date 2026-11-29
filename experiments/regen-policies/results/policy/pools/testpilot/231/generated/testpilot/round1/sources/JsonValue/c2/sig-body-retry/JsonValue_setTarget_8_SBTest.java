package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonValue;
import com.cedarsoftware.io.JsonValueObject;   // concrete implementation of JsonValue
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;

/**
 * Fixed test for {@link JsonValue#setTarget(Object)}.
 * <p>
 * The original test attempted to instantiate {@code JsonValue} directly, but the class is abstract.
 * This version uses the concrete {@code JsonValueObject} implementation, which inherits the
 * {@code target} and {@code type} fields that the test validates.
 * </p>
 */
public class JsonValue_setTarget_8_SBTest {

    @Test
    public void testSetTarget() throws Exception {
        // Arrange – use a concrete subclass of the abstract JsonValue
        JsonValue jsonValue = new JsonValueObject();

        // Access private fields via reflection
        Field targetField = JsonValue.class.getDeclaredField("target");
        targetField.setAccessible(true);
        Field typeField = JsonValue.class.getDeclaredField("type");
        typeField.setAccessible(true);

        // Pre‑condition: fields should be null
        assertNull("Initial target should be null", targetField.get(jsonValue));
        assertNull("Initial type should be null", typeField.get(jsonValue));

        // Act – set a non‑null target
        String newTarget = "hello world";
        Object returned = jsonValue.setTarget(newTarget);

        // Assert – return value, target field and type field
        assertSame("setTarget should return the supplied object", newTarget, returned);
        assertSame("Internal target should be updated", newTarget, targetField.get(jsonValue));
        assertEquals("Internal type should be set to the class of the target",
                String.class, typeField.get(jsonValue));

        // Act – set a null target
        Object returnedNull = jsonValue.setTarget(null);

        // Assert – return value and target field
        assertNull("setTarget(null) should return null", returnedNull);
        assertNull("Internal target should become null", targetField.get(jsonValue));
        // Type should remain unchanged because setType is not called for null
        assertEquals("Internal type should stay as String.class after null assignment",
                String.class, typeField.get(jsonValue));
    }
}
