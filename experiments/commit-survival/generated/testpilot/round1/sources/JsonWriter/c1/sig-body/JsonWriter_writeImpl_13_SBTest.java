package com.cedarsoftware.io;

import com.cedarsoftware.io.reflect.Accessor;
import com.cedarsoftware.io.JsonValue;
import org.junit.Test;
import org.mockito.Mockito;

import java.io.StringWriter;
import java.io.Writer;
import java.lang.reflect.Field;
import java.util.HashMap;
import java.util.Map;

import static org.junit.Assert.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyBoolean;

/**
 * Tests the {@link JsonWriter#writeImpl(Object, boolean)} method.
 * The test verifies the early‑exit behaviour for {@code null} and for
 * security‑restricted types (e.g. {@code ProcessBuilder}) and also checks
 * that the method proceeds to {@code writeObject(...)} for a regular object.
 */
public class JsonWriter_writeImpl_13_SBTest {

    @Test
    public void testWriteImpl() throws Exception {
        // -----------------------------------------------------------------
        // 1. Create a JsonWriter instance via reflection (default constructor)
        // -----------------------------------------------------------------
        JsonWriter realWriter = JsonWriter.class.getDeclaredConstructor().newInstance();

        // -----------------------------------------------------------------
        // 2. Inject a StringWriter into the private 'out' field so we can
        //    capture the JSON that writeImpl writes.
        // -----------------------------------------------------------------
        StringWriter stringWriter = new StringWriter();
        setPrivateField(realWriter, "out", stringWriter);

        // -----------------------------------------------------------------
        // 3. Inject a mock WriteOptions that never forces type hiding.
        //    The concrete class is JsonWriterOptions (package‑private in the
        //    library).  We create a mock and set it on the writer.
        // -----------------------------------------------------------------
        JsonWriterOptions mockOptions = Mockito.mock(JsonWriterOptions.class);
        Mockito.when(mockOptions.isNeverShowingType()).thenReturn(false);
        setPrivateField(realWriter, "writeOptions", mockOptions);

        // -----------------------------------------------------------------
        // 4. Spy the writer so we can stub the helper methods that would
        //    otherwise try to write complex structures.
        // -----------------------------------------------------------------
        JsonWriter writer = Mockito.spy(realWriter);

        // writeUsingCustomWriter and writeOptionalReference must return false
        // to allow the normal flow to continue.
        Mockito.doReturn(false).when(writer).writeUsingCustomWriter(any(), anyBoolean(), any());
        Mockito.doReturn(false).when(writer).writeOptionalReference(any());

        // Stub writeObject to emit a deterministic placeholder.
        Mockito.doAnswer(invocation -> {
            Writer out = (Writer) getPrivateField(writer, "out");
            out.write("\"stubObject\"");
            return null;
        }).when(writer).writeObject(any(), anyBoolean(), anyBoolean());

        // -----------------------------------------------------------------
        // 5. Verify that a null value is written as the literal "null".
        // -----------------------------------------------------------------
        writer.writeImpl(null, true);
        assertEquals("null", stringWriter.toString());

        // -----------------------------------------------------------------
        // 6. Verify that a security‑restricted type (ProcessBuilder) is also
        //    written as "null".
        // -----------------------------------------------------------------
        stringWriter.getBuffer().setLength(0); // clear buffer
        writer.writeImpl(new ProcessBuilder(), true);
        assertEquals("null", stringWriter.toString());

        // -----------------------------------------------------------------
        // 7. Verify that a regular object (a simple Map) reaches the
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
