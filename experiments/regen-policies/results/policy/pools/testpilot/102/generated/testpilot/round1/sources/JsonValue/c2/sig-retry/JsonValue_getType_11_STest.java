package com.cedarsoftware.io;

import org.junit.Test;

import java.lang.reflect.Field;
import java.lang.reflect.Type;
import java.util.Collections;
import java.util.List;

import static org.junit.Assert.*;

public class JsonValue_getType_11_STest {

    /**
     * Helper to obtain a {@link Type} that represents {@code List<String>}.
     */
    private static Type getListStringType() throws NoSuchFieldException {
        class Dummy {
            // The generic type of this field is List<String>
            List<String> list;
        }
        Field f = Dummy.class.getDeclaredField("list");
        return f.getGenericType();
    }

    @Test
    public void testGetType() throws Exception {
        // 1. Simple non‑null value – type should be the runtime class
        JsonValue stringValue = new JsonValueImpl("hello");
        assertEquals(String.class, stringValue.getType());

        // 2. Explicit generic type different from the runtime class
        Type listStringType = getListStringType();
        JsonValue listValue = new JsonValueImpl(Collections.emptyList(), listStringType);
        assertEquals(listStringType, listValue.getType());

        // 3. Null value with an explicitly supplied type
        JsonValue nullWithType = new JsonValueImpl(null, Integer.class);
        assertEquals(Integer.class, nullWithType.getType());

        // 4. Null value with no supplied type – should return null
        JsonValue nullWithoutType = new JsonValueImpl(null);
        assertNull(nullWithoutType.getType());
    }
}
