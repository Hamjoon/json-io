package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonValue;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;

/**
 * Tests for {@link JsonValue#setTarget(Object)}.
 */
public class JsonValue_setTarget_8_SBTest {

    @Test
    public void testSetTarget() throws Exception {
        // Create a JsonValue instance using an anonymous concrete subclass,
        // because JsonValue is abstract.
        JsonValue jsonValue = new JsonValue() { };

        // -----------------------------------------------------------------
        // First set a non‑null target and verify both the target field and
        // the javaType field are updated.
        // -----------------------------------------------------------------
        String expectedTarget = "hello world";
        jsonValue.setTarget(expectedTarget);

        // Use reflection to read the private fields.
        Field targetField = JsonValue.class.getDeclaredField("target");
        targetField.setAccessible(true);
        Object actualTarget = targetField.get(jsonValue);
        assertEquals("Target field should be set to the supplied object",
                     expectedTarget, actualTarget);

        Field javaTypeField = JsonValue.class.getDeclaredField("javaType");
        javaTypeField.setAccessible(true);
        Class<?> actualJavaType = (Class<?>) javaTypeField.get(jsonValue);
        assertEquals("javaType should be set to the class of the supplied target",
                     String.class, actualJavaType);

        // -----------------------------------------------------------------
        // Now set a null target and verify that the target field becomes null
        // while javaType remains unchanged (the implementation only updates
        // javaType when the target is non‑null).
        // -----------------------------------------------------------------
        jsonValue.setTarget(null);

        Object nullTarget = targetField.get(jsonValue);
        assertNull("Target field should be null after setting a null target", nullTarget);

        Class<?> javaTypeAfterNull = (Class<?>) javaTypeField.get(jsonValue);
        assertEquals("javaType should remain unchanged after setting a null target",
                     String.class, javaTypeAfterNull);
    }
}
