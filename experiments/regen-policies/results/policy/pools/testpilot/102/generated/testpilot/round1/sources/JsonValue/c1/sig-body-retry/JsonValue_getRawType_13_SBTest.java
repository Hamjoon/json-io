package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonValue;
import com.cedarsoftware.io.JsonValueImpl;   // concrete implementation of JsonValue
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
        // ----- Simple (non‑parameterized) type -----
        JsonValue intValue = new JsonValueImpl(42, Integer.class);
        assertEquals("Raw type of Integer.class should be Integer.class",
                     Integer.class, intValue.getRawType());

        // ----- Parameterized (generic) type -----
        // Helper class whose field has a generic type we can reflect on.
        class Sample {
            List<String> list;
        }

        Field listField = Sample.class.getDeclaredField("list");
        Type genericListType = listField.getGenericType(); // should be java.util.List<java.lang.String>

        JsonValue genericValue = new JsonValueImpl(null, genericListType);
        assertEquals("Raw type of a List<String> should be List.class",
                     List.class, genericValue.getRawType());
    }
}
