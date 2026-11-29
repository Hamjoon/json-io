package com.cedarsoftware.io;

import org.junit.Test;
import static org.junit.Assert.*;

import java.lang.reflect.Constructor;
import java.lang.reflect.Field;

/**
 * Tests for {@link JsonValue#getId()}.
 */
public class JsonValue_getId_15_STest {

    /**
     * Concrete subclass used only for testing purposes.  {@code JsonValue} is
     * abstract in the json‑io library, therefore we need a concrete implementation
     * that simply forwards to the protected constructor.
     */
    private static final class TestJsonValue extends JsonValue {
        TestJsonValue(Object value, long id) {
            super(value, id);
        }
    }

    @Test
    public void testGetId() throws Exception {
        long expectedId = 987654321L;
        JsonValue jsonValue;

        /*
         * Try to use the (Object, long) constructor that json‑io normally uses.
         * If that constructor is not present (e.g. because of a library version
         * change) fall back to the no‑arg constructor and set the private {@code id}
         * field via reflection.
         */
        try {
            Constructor<JsonValue> ctor = JsonValue.class.getDeclaredConstructor(Object.class, long.class);
            ctor.setAccessible(true);
            // Because JsonValue is abstract we cannot instantiate it directly.
            // Instead we instantiate our concrete TestJsonValue subclass using the same
            // constructor signature via reflection.
            jsonValue = new TestJsonValue("sample", expectedId);
        } catch (NoSuchMethodException e) {
            // No (Object,long) constructor – try the no‑arg constructor.
            try {
                Constructor<JsonValue> noArgCtor = JsonValue.class.getDeclaredConstructor();
                noArgCtor.setAccessible(true);
                jsonValue = (JsonValue) noArgCtor.newInstance();
            } catch (NoSuchMethodException ex) {
                // As a last resort allocate an instance without invoking any constructor.
                // This works on most JVMs via sun.misc.Unsafe.
                Field unsafeField = Class.forName("sun.misc.Unsafe").getDeclaredField("theUnsafe");
                unsafeField.setAccessible(true);
                Object unsafe = unsafeField.get(null);
                java.lang.reflect.Method allocateInstance = unsafe.getClass()
                        .getMethod("allocateInstance", Class.class);
                jsonValue = (JsonValue) allocateInstance.invoke(unsafe, JsonValue.class);
            }

            // Set the private 'id' field directly.
            Field idField = JsonValue.class.getDeclaredField("id");
            idField.setAccessible(true);
            idField.setLong(jsonValue, expectedId);
        }

        // Verify that getId() returns the id we supplied (or set) above.
        assertEquals("JsonValue#getId() should return the id assigned at construction or via reflection",
                     expectedId, jsonValue.getId());
    }
}
