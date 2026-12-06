package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonValue;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;

public class JsonValue_isReference_3_STest {

    @Test
    public void testIsReference() throws Exception {
        // ----- reference case -----
        JsonValue refValue = new JsonValue();
        // JsonValue uses internal fields 'ref' and 'isReference' to indicate a reference.
        // Set them via reflection to avoid visibility issues.
        setField(refValue, "ref", "123");
        setField(refValue, "isReference", true);
        assertTrue("JsonValue should report true when it is a reference", refValue.isReference());

        // ----- non‑reference case -----
        JsonValue nonRefValue = new JsonValue();
        setField(nonRefValue, "ref", null);
        setField(nonRefValue, "isReference", false);
        assertFalse("JsonValue should report false when it is not a reference", nonRefValue.isReference());
    }

    /**
     * Helper that sets a (possibly private) field on an object via reflection.
     */
    private static void setField(Object target, String fieldName, Object value) throws Exception {
        Field f = target.getClass().getDeclaredField(fieldName);
        f.setAccessible(true);
        f.set(target, value);
    }
}
