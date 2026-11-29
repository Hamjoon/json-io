package com.cedarsoftware.io;

import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;

/**
 * Tests the {@link JsonValue#isReference()} method.
 *
 * <p>The {@code JsonValue} class is abstract, so we use a concrete subclass
 * ({@link JsonObject}) for the test instances.  The internal fields {@code ref}
 * and {@code isReference} are package‑private in the library, therefore we
 * manipulate them via reflection.</p>
 */
public class JsonValue_isReference_3_STest {

    @Test
    public void testIsReference() throws Exception {
        // ----- reference case -----
        JsonValue refValue = new JsonObject();               // concrete subclass
        setField(refValue, "ref", "123");
        setField(refValue, "isReference", true);
        assertTrue("JsonValue should report true when it is a reference", refValue.isReference());

        // ----- non‑reference case -----
        JsonValue nonRefValue = new JsonObject();            // concrete subclass
        setField(nonRefValue, "ref", null);
        setField(nonRefValue, "isReference", false);
        assertFalse("JsonValue should report false when it is not a reference", nonRefValue.isReference());
    }

    /**
     * Helper that sets a (possibly private) field on an object via reflection.
     */
    private static void setField(Object target, String fieldName, Object value) throws Exception {
        Field f = target.getClass().getSuperclass().getDeclaredField(fieldName);
        f.setAccessible(true);
        f.set(target, value);
    }
}
