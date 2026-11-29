package com.cedarsoftware.io;

import org.junit.Test;

import java.io.IOException;
import java.io.StringWriter;
import java.io.Writer;
import java.lang.reflect.Field;
import java.util.HashMap;
import java.util.Map;

import static org.junit.Assert.assertEquals;

/**
 * Tests the {@link JsonWriter#writeImpl(Object, boolean)} method.
 * The test verifies the early‑exit behaviour for {@code null} and for
 * security‑restricted types (e.g. {@code ProcessBuilder}) and also checks
 * that the method proceeds to {@code writeObject(...)} for a regular object.
 */
public class JsonWriter_writeImpl_13_SBTest {

    /**
     * A thin subclass of {@link JsonWriter} that overrides {@code writeObject}
     * so the test can verify that the normal object‑writing path is taken
     * without having to exercise the full JSON‑serialization logic.
     */
    private static class TestJsonWriter extends JsonWriter {
        TestJsonWriter() throws Exception {
            // JsonWriter has a no‑arg constructor; invoke it.
            super();
        }

        @Override
        protected void writeObject(Object obj, boolean isMapKey, boolean isArrayElement) throws IOException {
            // Emit a deterministic placeholder so the test can assert the path.
            Writer out = (Writer) getPrivateField(this, "out");
            out.write("\"stubObject\"");
        }
    }

    @Test
    public void testWriteImpl() throws Exception {
        // -----------------------------------------------------------------
        // 1. Create a JsonWriter instance (our test subclass) and inject a
        //    StringWriter into the private 'out' field so we can capture the
        //    JSON that writeImpl writes.
        // -----------------------------------------------------------------
        TestJsonWriter writer = new TestJsonWriter();
        StringWriter stringWriter = new StringWriter();
        setPrivateField(writer, "out", stringWriter);

        // -----------------------------------------------------------------
        // 2. Verify that a null value is written as the literal "null".
        // -----------------------------------------------------------------
        writer.writeImpl(null, true);
        assertEquals("null", stringWriter.toString());

        // -----------------------------------------------------------------
        // 3. Verify that a security‑restricted type (ProcessBuilder) is also
        //    written as "null".
        // -----------------------------------------------------------------
        stringWriter.getBuffer().setLength(0); // clear buffer
        writer.writeImpl(new ProcessBuilder(), true);
        assertEquals("null", stringWriter.toString());

        // -----------------------------------------------------------------
        // 4. Verify that a regular object (a simple Map) reaches the
        //    writeObject branch and the stubbed placeholder is emitted.
        // -----------------------------------------------------------------
        stringWriter.getBuffer().setLength(0); // clear buffer
        Map<String, Integer> simpleMap = new HashMap<>();
        simpleMap.put("a", 1);
        simpleMap.put("b", 2);
        writer.writeImpl(simpleMap, true);
        assertEquals("\"stubObject\"", stringWriter.toString());
    }

    // -----------------------------------------------------------------
    // Helper: set a private field via reflection.
    // -----------------------------------------------------------------
    private static void setPrivateField(Object target, String fieldName, Object value) throws Exception {
        Field f = getFieldRecursively(target.getClass(), fieldName);
        f.setAccessible(true);
        f.set(target, value);
    }

    // -----------------------------------------------------------------
    // Helper: get a private field via reflection.
    // -----------------------------------------------------------------
    private static Object getPrivateField(Object target, String fieldName) throws Exception {
        Field f = getFieldRecursively(target.getClass(), fieldName);
        f.setAccessible(true);
        return f.get(target);
    }

    // -----------------------------------------------------------------
    // Helper: locate a field in the class hierarchy.
    // -----------------------------------------------------------------
    private static Field getFieldRecursively(Class<?> cls, String fieldName) throws NoSuchFieldException {
        Class<?> cur = cls;
        while (cur != null) {
            try {
                return cur.getDeclaredField(fieldName);
            } catch (NoSuchFieldException e) {
                cur = cur.getSuperclass();
            }
        }
        throw new NoSuchFieldException("Field '" + fieldName + "' not found in class hierarchy of " + cls);
    }
}
