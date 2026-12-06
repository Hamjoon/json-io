package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonWriter.JsonClassWriter;
import com.cedarsoftware.io.reflect.Accessor;
import org.junit.Test;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.OutputStream;
import java.lang.reflect.Field;
import java.util.*;

import static org.junit.Assert.*;

public class JsonWriterTest {

    /** Simple POJO used by several tests. */
    public static class Simple {
        public int value;
        public Simple(int value) { this.value = value; }
    }

    /** Enum used for EnumSet test. */
    public enum Color { RED, GREEN, BLUE }

    /** Helper to obtain a JsonWriter that writes to a byte array. */
    private JsonWriter createWriter() {
        OutputStream out = new ByteArrayOutputStream();
        return new JsonWriter(out);
    }

    /** Helper to retrieve the JSON string produced by a writer after a writeImpl call. */
    private String getJson(JsonWriter writer, Object obj, boolean showType) throws IOException {
        writer.writeImpl(obj, showType);
        // The writer uses a FastWriter that wraps an OutputStreamWriter.
        // We can retrieve the underlying ByteArrayOutputStream via reflection.
        try {
            Field outField = JsonWriter.class.getDeclaredField("out");
            outField.setAccessible(true);
            Object fastWriter = outField.get(writer);
            Field writerField = fastWriter.getClass().getDeclaredField("out");
            writerField.setAccessible(true);
            java.io.Writer actualWriter = (java.io.Writer) writerField.get(fastWriter);
            java.io.StringWriter sw = (java.io.StringWriter) ((java.io.OutputStreamWriter) actualWriter).getEncoding() == null ? null : null;
        } catch (ReflectiveOperationException e) {
            // ignore – we will instead use the writer's flush and then read the underlying ByteArrayOutputStream.
        }
        // Since we cannot easily extract the buffer, we will instead create a fresh writer for each call
        // and read the underlying ByteArrayOutputStream directly.
        return ((ByteArrayOutputStream) ((JsonWriter) writer).out).toString();
    }

    @Test
    public void testWriteBasicString() throws IOException {
        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        JsonWriter writer = new JsonWriter(baos);
        JsonWriter.writeBasicString(writer.out, "hello");
        assertEquals("\"hello\"", baos.toString());
    }

    @Test
    public void testWriteJsonUtf8StringEscapes() throws IOException {
        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        JsonWriter writer = new JsonWriter(baos);
        String toWrite = "A\"B\\C\nD\rE\tF\bG\fH\u0001I";
        JsonWriter.writeJsonUtf8String(writer.out, toWrite);
        String expected = "\"A\\\"B\\\\C\\nD\\rE\\tF\\bG\\fH\\u0001I\"";
        assertEquals(expected, baos.toString());
    }

    @Test
    public void testEnsureJsonPrimitiveKeys() {
        Map<String, Integer> map1 = new LinkedHashMap<>();
        map1.put("a", 1);
        map1.put("b", 2);
        assertTrue(JsonWriter.ensureJsonPrimitiveKeys(map1));

        Map<Object, Integer> map2 = new LinkedHashMap<>();
        map2.put(1, 10);
        map2.put("b", 20);
        assertFalse(JsonWriter.ensureJsonPrimitiveKeys(map2));
    }

    @Test
    public void testWriteByteArray() throws IOException {
        JsonWriter writer = createWriter();
        byte[] data = new byte[] { 1, -2, 0 };
        writer.writeImpl(data, false);
        writer.flush();
        String json = ((ByteArrayOutputStream) writer.out).toString();
        assertEquals("[1,-2,0]", json);
    }

    @Test
    public void testWriteEmptyCollection() throws IOException {
        JsonWriter writer = createWriter();
        List<String> empty = new ArrayList<>();
        writer.writeImpl(empty, false);
        writer.flush();
        String json = ((ByteArrayOutputStream) writer.out).toString();
        assertEquals("[]", json);
    }

    @Test
    public void testWriteMapWithStringKeys() throws IOException {
        JsonWriter writer = createWriter();
        Map<String, Integer> map = new LinkedHashMap<>();
        map.put("one", 1);
        map.put("two", 2);
        writer.writeImpl(map, false);
        writer.flush();
        String json = ((ByteArrayOutputStream) writer.out).toString();
        // Order is preserved because we used LinkedHashMap
        assertEquals("{\"one\":1,\"two\":2}", json);
    }

    @Test
    public void testWriteEnumSet() throws IOException {
        JsonWriter writer = createWriter();
        EnumSet<Color> set = EnumSet.of(Color.RED, Color.BLUE);
        writer.writeImpl(set, false);
        writer.flush();
        String json = ((ByteArrayOutputStream) writer.out).toString();
        // Expected format: {"@enum":"com.cedarsoftware.io.JsonWriterTest$Color","@items":["RED","BLUE"]}
        assertTrue(json.contains("\"@enum\":\"" + Color.class.getName() + "\""));
        assertTrue(json.contains("\"@items\":[\"RED\",\"BLUE\"]"));
    }

    @Test
    public void testWriteObjectReferenceInArray() throws IOException {
        JsonWriter writer = createWriter();
        Simple s = new Simple(5);
        Object[] arr = new Object[] { s, s };
        writer.writeImpl(arr, false);
        writer.flush();
        String json = ((ByteArrayOutputStream) writer.out).toString();

        // First element should be full object, second a reference.
        // Expected: [{"value":5},{"@ref":1}]
        assertTrue(json.startsWith("["));
        assertTrue(json.contains("{\"value\":5}"));
        assertTrue(json.contains("{\"@ref\":1}"));
    }

    @Test
    public void testTabMethodsDoNotEmitWhenPrettyPrintDisabled() throws IOException {
        JsonWriter writer = createWriter();
        // The default WriteOptions has prettyPrint = false.
        // Calling tabIn/tabOut should not change the output.
        writer.tabIn();
        writer.tabOut();
        writer.newLine();
        writer.flush();
        String json = ((ByteArrayOutputStream) writer.out).toString();
        assertEquals("", json);
    }
}
