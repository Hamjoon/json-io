package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonValue;
import org.junit.Test;
import static org.junit.Assert.*;

public class JsonValue_getRawTypeName_14_STest {

    @Test
    public void testGetRawTypeName() {
        // JsonValue constructed with an explicit raw type name
        JsonValue withType = new JsonValue("sample", "java.lang.String");
        assertEquals("java.lang.String", withType.getRawTypeName());

        // JsonValue constructed without a raw type name (null)
        JsonValue withoutType = new JsonValue(42, null);
        assertNull(withoutType.getRawTypeName());
    }
}
