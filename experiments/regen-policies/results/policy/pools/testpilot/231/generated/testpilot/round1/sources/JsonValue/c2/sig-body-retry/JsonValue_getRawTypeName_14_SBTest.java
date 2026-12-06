package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonValue;
import org.junit.Test;
import java.lang.reflect.Field;
import java.util.HashMap;
import static org.junit.Assert.*;

public class JsonValue_getRawTypeName_14_SBTest {

    @Test
    public void testGetRawTypeName() throws Exception {
        // Create an instance of JsonValue using an anonymous concrete subclass
        JsonValue jsonValue = new JsonValue() {};

        // Access the private 'type' field via reflection
        Field typeField = JsonValue.class.getDeclaredField("type");
        typeField.setAccessible(true);

        // 1️⃣ When the type is a concrete class, getRawTypeName() should return its fully‑qualified name
        typeField.set(jsonValue, HashMap.class);
        assertEquals("java.util.HashMap", jsonValue.getRawTypeName());

        // 2️⃣ When the type is null, getRawTypeName() should return null
        typeField.set(jsonValue, null);
        assertNull(jsonValue.getRawTypeName());
    }
}
