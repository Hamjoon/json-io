package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonValue;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;
import java.lang.reflect.Type;
import java.util.List;

public class JsonValue_getRawType_13_SBTest {

    // Helper class to expose a generic field for reflection
    private static class Dummy {
        List<String> list;
    }

    @Test
    public void testGetRawType() throws Exception {
        // Simple non‑generic type
        JsonValue simple = new JsonValue(null, String.class);
        assertEquals("Raw type of String.class should be String.class",
                     String.class, simple.getRawType());

        // Generic type: List<String>
        Field field = Dummy.class.getDeclaredField("list");
        Type genericType = field.getGenericType(); // should be java.util.List<java.lang.String>
        JsonValue generic = new JsonValue(null, genericType);
        assertEquals("Raw type of List<String> should be List.class",
                     List.class, generic.getRawType());
    }
}
