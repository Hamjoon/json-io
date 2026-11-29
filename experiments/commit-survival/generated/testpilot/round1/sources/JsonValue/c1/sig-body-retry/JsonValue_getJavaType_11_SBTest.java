package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonValue;
import org.junit.Test;
import static org.junit.Assert.*;

import java.util.List;

/**
 * Tests for {@link JsonValue#getJavaType()}.
 *
 * The method should return {@code javaType} when it is non‑null,
 * otherwise it should fall back to {@code hintType}.
 */
public class JsonValue_getJavaType_11_SBTest {

    @Test
    public void testGetJavaType() {
        // Case 1: javaType is set – it should be returned even if hintType is also set.
        JsonValue withJavaType = new JsonValue("sample", String.class, Integer.class) { };
        assertEquals("When javaType is non‑null, getJavaType() must return it",
                String.class, withJavaType.getJavaType());

        // Case 2: javaType is null – the method must return hintType.
        JsonValue withHintOnly = new JsonValue(42, null, List.class) { };
        assertEquals("When javaType is null, getJavaType() must return hintType",
                List.class, withHintOnly.getJavaType());

        // Case 3: both javaType and hintType are null – the method should return null.
        JsonValue bothNull = new JsonValue(null, null, null) { };
        assertNull("When both javaType and hintType are null, getJavaType() must return null",
                bothNull.getJavaType());
    }
}
