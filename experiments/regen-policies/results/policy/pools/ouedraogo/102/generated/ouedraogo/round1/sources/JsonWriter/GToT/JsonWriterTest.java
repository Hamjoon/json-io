package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonWriter;
import com.cedarsoftware.io.JsonWriter.JsonClassWriter;
import com.cedarsoftware.io.reflect.Accessor;
import org.junit.Test;

import java.io.*;
import java.math.BigDecimal;
import java.util.*;

import static org.junit.Assert.*;

public class JsonWriterTest {

    /** Helper to obtain the JSON string written by a JsonWriter that writes to a ByteArrayOutputStream. */
    private static String writeToString(JsonWriter writer, Object o) throws IOException {
        ByteArrayOutputStream baos = (ByteArrayOutputStream) getUnderlyingOutputStream(writer);
        writer.write(o);
        writer.flush();
        writer.close();
        return baos.toString("UTF-8");
    }

    /** JsonWriter hides the underlying OutputStream; use reflection to retrieve it for the tests. */
    private static OutputStream getUnderlyingOutputStream(JsonWriter writer) {
        try {
            java.lang.reflect.Field outField = JsonWriter.class.getDeclaredField("out");
            outField.setAccessible(true);
            Object fastWriter = outField.get(writer);
            java.lang.reflect.Field writerField = fastWriter.getClass().getDeclaredField("out");
            writerField.setAccessible(true);
            return (OutputStream) writerField.get(fastWriter);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    @Test
    public void testWriteNullProducesNullLiteral() throws IOException {
        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        JsonWriter writer = new JsonWriter(baos);
        writer.write(null);
        writer.flush();
        writer.close();
        assertEquals("null", baos.toString("UTF-8"));
    }

    @Test
    public void testWriteSimpleStringArray() throws IOException {
        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        JsonWriter writer = new JsonWriter(baos);
        String[] arr = new String[] {"alpha", "beta"};
        writer.write(arr);
        writer.flush();
        writer.close();
        assertEquals("[\"alpha\",\"beta\"]", baos.toString("UTF-8"));
    }

    @Test
    public void testWriteEmptyIntArray() throws IOException {
        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        JsonWriter writer = new JsonWriter(baos);
        int[] empty = new int[0];
        writer.write(empty);
        writer.flush();
        writer.close();
        assertEquals("[]", baos.toString("UTF-8"));
    }

    @Test
    public void testWriteByteArray() throws IOException {
        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        JsonWriter writer = new JsonWriter(baos);
        byte[] data = new byte[] {1, -2, 127};
        writer.write(data);
        writer.flush();
        writer.close();
        assertEquals("[1,-2,127]", baos.toString("UTF-8"));
    }

    @Test
    public void testWriteNaNAndInfinityWhenNotAllowed() throws IOException {
        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        JsonWriter writer = new JsonWriter(baos);
        writer.write(Double.NaN);
        writer.flush();
        writer.close();
        assertEquals("null", baos.toString("UTF-8"));
    }

    @Test
    public void testWriteInfinityWhenNotAllowed() throws IOException {
        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        JsonWriter writer = new JsonWriter(baos);
        writer.write(Double.POSITIVE_INFINITY);
        writer.flush();
        writer.close();
        assertEquals("null", baos.toString("UTF-8"));
    }

    @Test
    public void testWriteProcessBuilderProducesNullLiteral() throws IOException {
        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        JsonWriter writer = new JsonWriter(baos);
        writer.write(new ProcessBuilder());
        writer.flush();
        writer.close();
        assertEquals("null", baos.toString("UTF-8"));
    }

    @Test
    public void testEnsureJsonPrimitiveKeys() {
        Map<String, Integer> stringKeyMap = new HashMap<>();
        stringKeyMap.put("one", 1);
        assertTrue(JsonWriter.ensureJsonPrimitiveKeys(stringKeyMap));

        Map<Object, Integer> mixedKeyMap = new HashMap<>();
        mixedKeyMap.put(1, 1);
        mixedKeyMap.put("two", 2);
        assertFalse(JsonWriter.ensureJsonPrimitiveKeys(mixedKeyMap));
    }

    @Test
    public void testWriteBasicStringWritesExactly() throws IOException {
        StringWriter sw = new StringWriter();
        JsonWriter.writeBasicString(sw, "simple");
        assertEquals("\"simple\"", sw.toString());
    }

    @Test
    public void testWriteJsonUtf8StringEscapesSpecialCharacters() throws IOException {
        StringWriter sw = new StringWriter();
        String input = "Quote:\" Backslash:\\ NewLine:\n Tab:\t Slash:/ Control\u0001";
        JsonWriter.writeJsonUtf8String(sw, input);
        // Expected JSON string with proper escapes
        String expected = "\"Quote:\\\" Backslash:\\\\ NewLine:\\n Tab:\\t Slash:/ Control\\u0001\"";
        assertEquals(expected, sw.toString());
    }

    /** Simple POJO used for cyclic‑reference testing. */
    public static class Node {
        public String name;
        public Node next;
        public Node(String name) { this.name = name; }
    }

    @Test
    public void testCyclicReferenceProducesIdAndRef() throws IOException {
        Node a = new Node("A");
        Node b = new Node("B");
        a.next = b;
        b.next = a;                // creates a cycle

        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        JsonWriter writer = new JsonWriter(baos);
        writer.write(a);
        writer.flush();
        writer.close();

        String json = baos.toString("UTF-8");
        // Verify that an @id appears for the first object and an @ref for the second occurrence
        assertTrue(json.contains("\"@id\":"));
        assertTrue(json.contains("\"@ref\":"));
        // Basic sanity: both node names should appear
        assertTrue(json.contains("\"A\""));
        assertTrue(json.contains("\"B\""));
    }

    @Test
    public void testWriteObjectWithSkipNullFieldsOption() throws IOException {
        // Build a WriteOptions instance with skip‑null‑fields = true via the builder
        WriteOptions options = WriteOptionsBuilder.builder()
                .skipNullFields(true)
                .build();

        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        JsonWriter writer = new JsonWriter(baos, options);

        // Object with a null field
        class Sample {
            public String present = "yes";
            public String absent = null;
        }

        writer.write(new Sample());
        writer.flush();
        writer.close();

        String json = baos.toString("UTF-8");
        // The null field must be omitted
        assertTrue(json.contains("\"present\":\"yes\""));
        assertFalse(json.contains("absent"));
    }

    @Test
    public void testWriteUsingCustomWriter() throws IOException {
        // Create a custom writer that always emits a fixed JSON fragment for class Foo
        class Foo {
            public int x = 42;
        }

        JsonClassWriter customWriter = new JsonClassWriter() {
            @Override
            public void write(Object o, boolean showType, Writer output, WriterContext context) throws IOException {
                output.write("{\"custom\":true}");
            }
        };

        // Build WriteOptions with the custom writer registered for Foo
        WriteOptions options = WriteOptionsBuilder.builder()
                .addCustomWriter(Foo.class, customWriter)
                .build();

        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        JsonWriter writer = new JsonWriter(baos, options);
        writer.write(new Foo());
        writer.flush();
        writer.close();

        String json = baos.toString("UTF-8");
        assertEquals("{\"custom\":true}", json);
    }

    @Test
    public void testTabInNewLineTabOutDoNotAffectOutputWhenPrettyPrintDisabled() throws IOException {
        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        JsonWriter writer = new JsonWriter(baos);
        // Call the formatting methods directly; they should be no‑ops when pretty‑print is false
        writer.tabIn();
        writer.newLine();
        writer.tabOut();

        // Write a simple object afterwards and verify the output is compact
        writer.write(new int[] {1, 2});
        writer.flush();
        writer.close();

        assertEquals("[1,2]", baos.toString("UTF-8"));
    }

    @Test
    public void testWriteObjectMethodDirectly() throws IOException {
        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        JsonWriter writer = new JsonWriter(baos);
        // Use the public writeObject method to emit a simple POJO without @type
        class Simple {
            public int a = 5;
        }
        writer.writeObject(new Simple(), false, false);
        writer.flush();
        writer.close();

        String json = baos.toString("UTF-8");
        // Expected: {"a":5} (no @type, no @id)
        assertEquals("{\"a\":5}", json);
    }
}
