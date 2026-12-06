package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonValue;
import org.junit.Test;
import static org.junit.Assert.*;

import java.lang.reflect.Field;
import java.lang.reflect.Type;
import java.util.ArrayList;
import java.util.List;

/**
 * Tests for {@link JsonValue#getRawType()}.
 */
public class JsonValue_getRawType_13_STest {

    @Test
    public void testGetRawType() throws Exception {
        // ----- Simple (non‑parameterized) type -----
        JsonValue simple = new JsonValue("plain string", String.class);
        assertEquals("Raw type for a plain String should be String.class",
                     String.class, simple.getRawType());

        // ----- Parameterized type (e.g., List<String>) -----
        // Helper class to expose a generic field
        class Dummy {
            List<String> list;
        }
        Field listField = Dummy.class.getDeclaredField("list");
        Type genericListType = listField.getGenericType(); // should be java.util.List<java.lang.String>

        JsonValue param = new JsonValue(new ArrayList<>(), genericListType);
        assertEquals("Raw type for a parameterized List should be List.class",
                     List.class, param.getRawType());
    }
}
