package com.cedarsoftware.io;

import org.junit.Test;
import static org.junit.Assert.*;

/**
 * Test for {@link JsonValue#getRawType()}.
 */
public class JsonValue_getRawType_13_STest {

    @Test
    public void testGetRawType() {
        // Arrange: create a JsonValue instance with a known raw type.
        // The constructor is package‑private, but this test class is in the same package,
        // so we can invoke it directly without reflection.
        JsonValue jsonValue = new JsonValue("sample string", String.class, null);

        // Act: obtain the raw type from the JsonValue.
        Class<?> raw = jsonValue.getRawType();

        // Assert: the raw type should be exactly the class we supplied.
        assertEquals(String.class, raw);
    }
}
