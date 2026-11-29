package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonValue;
import org.junit.Test;
import static org.junit.Assert.*;

import java.util.List;

public class JsonValue_getRawTypeName_14_SBTest {

    @Test
    public void testGetRawTypeName() {
        // When a non‑null type is supplied, the raw class name should be returned.
        JsonValue withType = new JsonValue("dummy", List.class);
        assertEquals(List.class.getName(), withType.getRawTypeName());

        // When the type is null, the method should return null.
        JsonValue withoutType = new JsonValue(null, null);
        assertNull(withoutType.getRawTypeName());
    }
}
