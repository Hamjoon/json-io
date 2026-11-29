// Use this package and copy the imports your test needs.
package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonValue;
import org.junit.Test;
import static org.junit.Assert.*;

import java.lang.reflect.Constructor;

/**
 * Test for {@link JsonValue#getRawType()}.
 */
public class JsonValue_getRawType_13_STest {

    @Test
    public void testGetRawType() throws Exception {
        // Arrange: create a JsonValue instance with a known raw type.
        // JsonValue has a non‑public constructor (Object value, Class<?> rawType, java.lang.reflect.Type genericType).
        Constructor<JsonValue> ctor = JsonValue.class.getDeclaredConstructor(Object.class, Class.class, java.lang.reflect.Type.class);
        ctor.setAccessible(true);
        JsonValue jsonValue = ctor.newInstance("sample string", String.class, null);

        // Act: obtain the raw type from the JsonValue.
        Class<?> raw = jsonValue.getRawType();

        // Assert: the raw type should be exactly the class we supplied.
        assertEquals(String.class, raw);
    }
}
