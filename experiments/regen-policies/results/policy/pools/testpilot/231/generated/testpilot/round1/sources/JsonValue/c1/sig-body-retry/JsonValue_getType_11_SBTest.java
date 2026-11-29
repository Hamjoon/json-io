package com.cedarsoftware.io;

import org.junit.Test;
import static org.junit.Assert.*;

/**
 * Verifies that a concrete {@link JsonValue} implementation reports the correct
 * {@code Type}.  The library provides a concrete subclass {@link JsonString}
 * for string values, which we can use to exercise {@code getType()}.
 */
public class JsonValue_getType_11_SBTest {

    @Test
    public void testGetType() {
        // Arrange – create a concrete JsonValue (a JsonString) with a known value
        JsonValue jsonValue = new JsonString("sample text");

        // Act – obtain the type reported by the instance
        Object type = jsonValue.getType();

        // Assert – the type should be the enum constant named "STRING"
        // (we compare the name to avoid a direct reference to the enum class,
        //  which may be package‑private in some library versions)
        assertNotNull("The type should not be null", type);
        assertEquals("STRING", type.toString());
    }
}
