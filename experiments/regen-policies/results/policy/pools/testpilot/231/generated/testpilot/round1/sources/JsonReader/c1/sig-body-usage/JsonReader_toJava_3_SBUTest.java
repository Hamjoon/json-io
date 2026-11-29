package com.cedarsoftware.io;

import org.junit.Test;
import static org.junit.Assert.*;

import java.lang.reflect.Type;

/**
 * Tests the {@link JsonReader#toJava(Type, Object)} method.
 * The test covers:
 * <ul>
 *   <li>Returning {@code null} when the root object is {@code null}.</li>
 *   <li>Converting a JSON primitive (String) to the requested Java type (Integer).</li>
 * </ul>
 */
public class JsonReader_toJava_3_SBUTest {

    @Test
    public void testToJava() {
        // Build default read options (returning Java objects)
        ReadOptions options = new ReadOptionsBuilder().build();
        JsonReader reader = new JsonReader(options);

        // 1) Null root should return null
        Object nullResult = reader.toJava(Object.class, null);
        assertNull("toJava should return null when root is null", nullResult);

        // 2) Primitive conversion: a JSON string "123" should be converted to Integer 123
        Type targetType = Integer.class;
        Object primitiveResult = reader.toJava(targetType, "123");
        assertTrue("Result should be an Integer", primitiveResult instanceof Integer);
        assertEquals("Converted value should equal 123", 123, ((Integer) primitiveResult).intValue());

        // 3) Primitive conversion: a JSON boolean should be converted to Boolean
        Object boolResult = reader.toJava(Boolean.class, "true");
        assertTrue("Result should be a Boolean", boolResult instanceof Boolean);
        assertEquals("Converted value should be true", true, boolResult);
    }
}
