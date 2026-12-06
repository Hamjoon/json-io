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
        // Simple non‑generic type – the raw type should be the class itself.
        JsonValue simple = new JsonValue("hello", String.class);
        assertEquals("Raw type of a plain Class should be the class itself",
                String.class, simple.getRawType());

        // Generic type – we obtain a ParameterizedType via reflection.
        class GenericHolder {
            List<String> list;
        }
        Field listField = GenericHolder.class.getDeclaredField("list");
        Type genericListType = listField.getGenericType();   // java.lang.reflect.ParameterizedType

        JsonValue generic = new JsonValue(null, genericListType);
        assertEquals("Raw type of a ParameterizedType should be its raw class",
                List.class, generic.getRawType());
    }
}
