package com.cedarsoftware.io;

import org.junit.Test;
import java.lang.reflect.Field;
import java.lang.reflect.Type;
import static org.junit.Assert.*;

/**
 * Tests for {@link JsonValue#getRawType()}.
 */
public class JsonValue_getRawType_13_STest {

    /**
     * Concrete subclass of {@link JsonValue} used only for testing.
     * The constructor mirrors the protected constructor of {@code JsonValue}
     * (Object value, Class<?> rawType, Type genericType).  All arguments are
     * passed as {@code null} because the test only cares about the {@code rawType}
     * field which will be injected via reflection.
     */
    private static final class TestJsonValue extends JsonValue {
        TestJsonValue() {
            super(null, null, (Type) null);
        }
    }

    @Test
    public void testGetRawType() throws Exception {
        // Arrange – create a concrete JsonValue instance and inject a known raw type.
        JsonValue jsonValue = new TestJsonValue();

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
