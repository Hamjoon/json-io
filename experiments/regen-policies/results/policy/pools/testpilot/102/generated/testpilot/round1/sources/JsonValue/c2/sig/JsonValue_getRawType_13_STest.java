package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonValue;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Constructor;
import java.lang.reflect.Field;

/**
 * Tests for {@link JsonValue#getRawType()}.
 */
public class JsonValue_getRawType_13_STest {

    @Test
    public void testGetRawType() throws Exception {
        // Arrange – create a JsonValue instance via reflection and inject a known raw type.
        Constructor<JsonValue> ctor = JsonValue.class.getDeclaredConstructor();
        ctor.setAccessible(true);
        JsonValue jsonValue = ctor.newInstance();

        Class<?> expectedRawType = String.class;               // any concrete class works
        Field rawTypeField = JsonValue.class.getDeclaredField("rawType");
        rawTypeField.setAccessible(true);
        rawTypeField.set(jsonValue, expectedRawType);

        // Act – retrieve the raw type.
        Class<?> actualRawType = jsonValue.getRawType();

        // Assert – the returned type matches the one we injected.
        assertEquals("The raw type returned by getRawType() should match the injected value",
                     expectedRawType, actualRawType);
    }
}
