package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonValue;
import com.cedarsoftware.util.TypeReference;
import org.junit.Test;

import java.lang.reflect.Type;
import java.util.Collections;
import java.util.List;

import static org.junit.Assert.*;

public class JsonValue_getType_11_STest {

    @Test
    public void testGetType() {
        // 1. Simple non‑null value – type should be the runtime class
        JsonValue stringValue = new JsonValue("hello");
        assertEquals(String.class, stringValue.getType());

        // 2. Explicit generic type different from the runtime class
        Type listStringType = new TypeReference<List<String>>() {}.getType();
        JsonValue listValue = new JsonValue(Collections.emptyList(), listStringType);
        assertEquals(listStringType, listValue.getType());

        // 3. Null value with an explicitly supplied type
        JsonValue nullWithType = new JsonValue(null, Integer.class);
        assertEquals(Integer.class, nullWithType.getType());

        // 4. Null value with no supplied type – should return null
        JsonValue nullWithoutType = new JsonValue(null);
        assertNull(nullWithoutType.getType());
    }
}
