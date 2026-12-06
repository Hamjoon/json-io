package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonValue;
import org.junit.Test;

import java.lang.reflect.Field;
import java.lang.reflect.Modifier;

import static org.junit.Assert.*;

public class JsonValue_clear_18_STest {

    @Test
    public void testClear() throws Exception {
        // Create a concrete JsonValue instance via an anonymous subclass
        JsonValue jsonValue = new JsonValue() {
            @Override public JsonValue get(int index) { throw new UnsupportedOperationException(); }
            @Override public JsonValue get(String key) { throw new UnsupportedOperationException(); }
            @Override public void add(JsonValue value) { throw new UnsupportedOperationException(); }
            @Override public void set(String key, JsonValue value) { throw new UnsupportedOperationException(); }
            @Override public int size() { throw new UnsupportedOperationException(); }
        };

        // Force some internal state to non‑default values using reflection
        // (pick the first non‑static field we can find)
        Field[] fields = JsonValue.class.getDeclaredFields();
        boolean stateChanged = false;
        for (Field f : fields) {
            if (Modifier.isStatic(f.getModifiers())) {
                continue;
            }
            f.setAccessible(true);
            Class<?> type = f.getType();
            if (type == boolean.class) {
                f.setBoolean(jsonValue, true);
                stateChanged = true;
            } else if (type == byte.class) {
                f.setByte(jsonValue, (byte) 1);
                stateChanged = true;
            } else if (type == short.class) {
                f.setShort(jsonValue, (short) 1);
                stateChanged = true;
            } else if (type == int.class) {
                f.setInt(jsonValue, 1);
                stateChanged = true;
            } else if (type == long.class) {
                f.setLong(jsonValue, 1L);
                stateChanged = true;
            } else if (type == float.class) {
                f.setFloat(jsonValue, 1.0f);
                stateChanged = true;
            } else if (type == double.class) {
                f.setDouble(jsonValue, 1.0);
                stateChanged = true;
            } else if (type == char.class) {
                f.setChar(jsonValue, 'x');
                stateChanged = true;
            } else {
                // reference type – set a dummy object
                f.set(jsonValue, new Object());
                stateChanged = true;
            }
            // we only need to modify one field to be sure clear does something
            if (stateChanged) break;
        }

        // Ensure we actually changed something; if the class has no fields the test is moot
        assertTrue("JsonValue should have at least one mutable field to test clear()", stateChanged);

        // Invoke clear()
        jsonValue.clear();

        // After clear, every non‑static field must be at its default value
        for (Field f : fields) {
            if (Modifier.isStatic(f.getModifiers())) {
                continue;
            }
            f.setAccessible(true);
            Class<?> type = f.getType();
            if (type == boolean.class) {
                assertFalse("Field " + f.getName() + " should be false after clear()", f.getBoolean(jsonValue));
            } else if (type == byte.class) {
                assertEquals("Field " + f.getName() + " should be 0 after clear()", (byte) 0, f.getByte(jsonValue));
            } else if (type == short.class) {
                assertEquals("Field " + f.getName() + " should be 0 after clear()", (short) 0, f.getShort(jsonValue));
            } else if (type == int.class) {
                assertEquals("Field " + f.getName() + " should be 0 after clear()", 0, f.getInt(jsonValue));
            } else if (type == long.class) {
                assertEquals("Field " + f.getName() + " should be 0L after clear()", 0L, f.getLong(jsonValue));
            } else if (type == float.class) {
                assertEquals("Field " + f.getName() + " should be 0.0f after clear()", 0.0f, f.getFloat(jsonValue), 0.0f);
            } else if (type == double.class) {
                assertEquals("Field " + f.getName() + " should be 0.0 after clear()", 0.0, f.getDouble(jsonValue), 0.0);
            } else if (type == char.class) {
                assertEquals("Field " + f.getName() + " should be '\\u0000' after clear()", '\u0000', f.getChar(jsonValue));
            } else {
                assertNull("Field " + f.getName() + " should be null after clear()", f.get(jsonValue));
            }
        }
    }
}
