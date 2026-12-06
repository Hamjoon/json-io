package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonValue;
import org.junit.Test;
import static org.junit.Assert.*;

import java.util.ArrayList;
import java.util.List;

/**
 * Tests for {@link JsonValue#getTarget()}.
 */
public class JsonValue_getTarget_10_SBTest {

    @Test
    public void testGetTarget() {
        // ----- non‑null target -------------------------------------------------
        List<String> expected = new ArrayList<>();
        JsonValue jsonValue = new JsonValue(expected);

        // The method should return exactly the object supplied to the constructor.
        assertSame("getTarget() should return the same instance that was passed to the constructor",
                expected, jsonValue.getTarget());

        // ----- null target -----------------------------------------------------
        JsonValue jsonValueWithNull = new JsonValue(null);

        // When the target is null the getter must also return null.
        assertNull("getTarget() should return null when the JsonValue was constructed with null",
                jsonValueWithNull.getTarget());
    }
}
