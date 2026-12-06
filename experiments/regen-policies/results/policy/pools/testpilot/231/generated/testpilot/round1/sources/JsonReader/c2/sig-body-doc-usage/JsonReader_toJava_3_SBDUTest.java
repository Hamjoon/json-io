package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonReader;
import com.cedarsoftware.io.ReadOptions;
import com.cedarsoftware.io.ReadOptionsBuilder;
import org.junit.Test;

import java.lang.reflect.Field;
import java.lang.reflect.Type;

import static org.junit.Assert.*;

public class JsonReader_toJava_3_SBDUTest {

    @Test
    public void testToJava() throws Exception {
        // Build default read options (returning Java objects is the default)
        ReadOptions options = new ReadOptionsBuilder().build();

        // JsonReader has a public constructor that accepts ReadOptions
        JsonReader reader = new JsonReader(options);

        /* -------------------------------------------------
         * 1) Null root should return null regardless of type
         * ------------------------------------------------- */
        assertNull("toJava should return null for a null root", reader.toJava(Object.class, null));

        /* -------------------------------------------------
         * 2) Primitive conversion – a String that can be
         *    converted to the requested numeric type.
         * ------------------------------------------------- */
        Object intResult = reader.toJava(Integer.class, "123");
        assertTrue("Result should be an Integer", intResult instanceof Integer);
        assertEquals("Converted value should match expected integer", Integer.valueOf(123), intResult);

        /* -------------------------------------------------
         * 3) JsonObject root handling when returning Java
         *    objects.  JsonObject wraps a target object; the
         *    method should dig out the target when the
         *    resolver is configured to return Java objects.
         * ------------------------------------------------- */
        // Create a JsonObject and inject a target value via reflection
        JsonObject jsonObj = new JsonObject();
        Field targetField = JsonObject.class.getDeclaredField("target");
        targetField.setAccessible(true);
        targetField.set(jsonObj, "wrappedString");

        // The JsonReader should return the wrapped target, not the JsonObject itself
        Object wrapped = reader.toJava(String.class, jsonObj);
        assertEquals("The target inside JsonObject should be returned", "wrappedString", wrapped);
    }
}
