package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonValue;
import org.junit.Test;
import static org.junit.Assert.*;

public class JsonValue_getRawTypeName_14_STest {

    @Test
    public void testGetRawTypeName() {
        // Case 1: type contains generic parameters – raw type should be stripped.
        JsonValue generic = new JsonValue();
        generic.type = "java.util.ArrayList<java.lang.String>";
        assertEquals("java.util.ArrayList", generic.getRawTypeName());

        // Case 2: type without generics – raw type should be returned unchanged.
        JsonValue simple = new JsonValue();
        simple.type = "java.lang.Integer";
        assertEquals("java.lang.Integer", simple.getRawTypeName());

        // Case 3: null type – method should return null rather than throwing.
        JsonValue nullType = new JsonValue();
        nullType.type = null;
        assertNull(nullType.getRawTypeName());
    }
}
