package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonReader;
import org.junit.Test;
import static org.junit.Assert.*;

public class JsonReader_toJava_3_SBTest {

    @Test
    public void testToJava() {
        // Obtain a JsonReader instance with default options using an empty JSON document.
        // The actual JSON content is irrelevant for the toJava() calls that operate on
        // already‑materialised root objects.
        JsonReader reader = JsonReader.jsonReader("{}");

        // 1) Null root should return null regardless of the requested type
        assertNull("Null root must produce null", reader.toJava(String.class, null));

        // 2) Primitive conversion: a String that can be converted to an Integer
        Object intResult = reader.toJava(Integer.class, "42");
        assertTrue("Result should be an Integer", intResult instanceof Integer);
        assertEquals("Converted value should be 42", 42, ((Integer) intResult).intValue());

        // 3) Primitive conversion: a String that can be converted to a Boolean
        Object boolResult = reader.toJava(Boolean.class, "true");
        assertTrue("Result should be a Boolean", boolResult instanceof Boolean);
        assertTrue("Converted value should be true", (Boolean) boolResult);
    }
}
