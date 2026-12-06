package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonValue;
import org.junit.Test;
import static org.junit.Assert.*;

import java.util.ArrayList;
import java.util.HashMap;

/**
 * Tests for {@link JsonValue#getRawTypeName()}.
 */
public class JsonValue_getRawTypeName_14_STest {

    @Test
    public void testGetRawTypeName() {
        // Case 1: raw type name explicitly supplied – it should be returned unchanged.
        JsonValue withRaw = new JsonValue(new ArrayList<>(), ArrayList.class, "custom.RawType");
        assertEquals("custom.RawType", withRaw.getRawTypeName());

        // Case 2: raw type name is null but a concrete Class is supplied – the class name should be used.
        JsonValue withoutRaw = new JsonValue(new HashMap<>(), HashMap.class, null);
        assertEquals(HashMap.class.getName(), withoutRaw.getRawTypeName());

        // Case 3: both raw type name and Class are null – the method should return null.
        JsonValue noInfo = new JsonValue(null, null, null);
        assertNull(noInfo.getRawTypeName());
    }
}
