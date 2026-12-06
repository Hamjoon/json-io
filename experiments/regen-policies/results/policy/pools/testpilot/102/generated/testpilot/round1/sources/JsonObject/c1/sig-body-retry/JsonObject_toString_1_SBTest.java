package com.cedarsoftware.io;

import org.junit.Test;

import java.lang.reflect.Field;

import static org.junit.Assert.assertEquals;

/**
 * Fixed version of the original test. The original test failed because the
 * {@code JsonObject} class does not declare the fields {@code id},
 * {@code type}, {@code target}, {@code line} and {@code col} directly – they are
 * declared in a superclass.  The helper method {@code setField} walks the
 * class hierarchy to locate the field, makes it accessible and assigns the
 * requested value.
 */
public class JsonObject_toString_1_SBTest {

    @Test
    public void testToString() throws Exception {
        // ---------- first scenario: all fields set ----------
        JsonObject obj = new JsonObject();

        // set private (or package‑private) fields via reflection
        setField(obj, "id", "123");
        setField(obj, "type", String.class);
        setField(obj, "target", new Object());   // non‑null, value does not matter
        setField(obj, "line", 10);
        setField(obj, "col", 20);

        // add two entries so size() returns 2
        obj.put("a", 1);
        obj.put("b", 2);

        String expected = "JsonObject(id:123, type:java.lang.String, target:java.lang.String, line:10, col:20, size:2)";
        assertEquals(expected, obj.toString());

        // ---------- second scenario: null type and null target ----------
        JsonObject obj2 = new JsonObject();

        // id set, type null, target null, line/col zero (default)
        setField(obj2, "id", "xyz");
        // type left null (default)
        // target left null (default)

        // no entries, size() = 0
        String expected2 = "JsonObject(id:xyz, type:not set, target:null, line:0, col:0, size:0)";
        assertEquals(expected2, obj2.toString());
    }

    /**
     * Sets a field (even if it is private or declared in a superclass) on the
     * given object.
     *
     * @param target    the object whose field should be modified
     * @param fieldName the name of the field
     * @param value     the value to assign (for primitive fields, the wrapper type is accepted)
     * @throws Exception if the field cannot be found or made accessible
     */
    private static void setField(Object target, String fieldName, Object value) throws Exception {
        Class<?> cls = target.getClass();
        Field field = null;

        // Walk the class hierarchy until the field is found
        while (cls != null) {
            try {
                field = cls.getDeclaredField(fieldName);
                break;
            } catch (NoSuchFieldException e) {
                cls = cls.getSuperclass();
            }
        }

        if (field == null) {
            throw new NoSuchFieldException("Field '" + fieldName + "' not found in class hierarchy of " + target.getClass());
        }

        field.setAccessible(true);

        // Handle primitive int specially (the test only uses int fields)
        if (field.getType() == int.class && value instanceof Number) {
            field.setInt(target, ((Number) value).intValue());
        } else {
            field.set(target, value);
        }
    }
}
