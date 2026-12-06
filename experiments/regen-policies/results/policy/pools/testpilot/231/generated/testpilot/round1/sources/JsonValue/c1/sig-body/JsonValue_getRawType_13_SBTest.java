package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonValue;
import org.junit.Test;
import static org.junit.Assert.*;

import java.lang.reflect.Field;
import java.lang.reflect.Type;
import java.util.List;

/**
 * Tests for {@link JsonValue#getRawType()}.
 */
public class JsonValue_getRawType_13_SBTest {

    @Test
    public void testGetRawType() throws Exception {
        // Simple (non‑parameterized) type
        JsonValue simple = new JsonValue("hello", String.class);
        assertEquals("Raw type of a String should be String.class", String.class, simple.getRawType());

        // Parameterized type: List<String>
        class Dummy {
            List<String> list;
        }
        Field listField = Dummy.class.getDeclaredField("list");
        Type genericListType = listField.getGenericType();

        JsonValue generic = new JsonValue(null, genericListType);
        assertEquals("Raw type of List<String> should be List.class", List.class, generic.getRawType());
    }
}
