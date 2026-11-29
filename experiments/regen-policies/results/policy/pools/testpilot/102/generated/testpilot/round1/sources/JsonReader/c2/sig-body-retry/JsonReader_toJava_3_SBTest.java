package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonReader;
import com.cedarsoftware.io.ReadOptions;
import org.junit.Test;

import static org.junit.Assert.*;

public class JsonReader_toJava_3_SBTest {

    @Test
    public void testToJava() {
        // JsonReader can be instantiated with default ReadOptions – the toJava method works on the
        // supplied root object, not on the JSON that was parsed during construction.
        JsonReader reader = new JsonReader(new ReadOptions());

        // 1) null root → null result
        assertNull("A null root must produce a null result", reader.toJava(Object.class, null));

        // 2) primitive conversion – a Long should be converted to Integer when the target type is Integer
        Object intResult = reader.toJava(Integer.class, 42L);
        assertTrue("Result should be an Integer", intResult instanceof Integer);
        assertEquals("Converted value should be 42", Integer.valueOf(42), intResult);

        // 3) String is returned unchanged
        String original = "hello world";
        Object strResult = reader.toJava(String.class, original);
        assertSame("String values should be returned unchanged (same instance)", original, strResult);

        // 4) Boolean is returned unchanged
        Boolean boolOriginal = Boolean.TRUE;
        Object boolResult = reader.toJava(Boolean.class, boolOriginal);
        assertSame("Boolean values should be returned unchanged (same instance)", boolOriginal, boolResult);
    }
}
