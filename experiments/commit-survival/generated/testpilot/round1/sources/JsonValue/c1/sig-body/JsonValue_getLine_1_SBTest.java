package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonValue;
import org.junit.Test;

import java.lang.reflect.Constructor;

import static org.junit.Assert.assertEquals;

/**
 * Tests the {@link JsonValue#getLine()} method.
 */
public class JsonValue_getLine_1_SBTest {

    @Test
    public void testGetLine() throws Exception {
        // Arrange: create a JsonValue instance with a known line number.
        Constructor<JsonValue> ctor = JsonValue.class.getDeclaredConstructor(Object.class, int.class, int.class);
        ctor.setAccessible(true);
        int expectedLine = 123;
        JsonValue jsonValue = ctor.newInstance("sample value", expectedLine, 0);

        // Act: retrieve the line number via the getter.
        int actualLine = jsonValue.getLine();

        // Assert: the getter returns the line number supplied to the constructor.
        assertEquals("JsonValue#getLine() should return the line number set in the constructor",
                     expectedLine, actualLine);
    }
}
