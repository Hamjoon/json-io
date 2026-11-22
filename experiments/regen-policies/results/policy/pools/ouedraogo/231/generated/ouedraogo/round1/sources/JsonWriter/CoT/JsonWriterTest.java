package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonWriter.JsonClassWriter;
import com.cedarsoftware.io.reflect.Accessor;
import org.junit.Test;

import java.io.ByteArrayOutputStream;
import java.io.OutputStream;
import java.io.StringWriter;
import java.io.Writer;
import java.util.*;

import static org.hamcrest.CoreMatchers.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.junit.Assert.*;
import static org.mockito.Mockito.*;

/**
 * Comprehensive JUnit‑4 test suite for {@link JsonWriter}.
 *
 * The tests are grouped by the public API of {@code JsonWriter}:
 * <ul>
 *   <li>construction and simple getters</li>
 *   <li>basic {@code write(...)} overloads</li>
 *   <li>pretty‑print/tab helpers</li>
 *   <li>custom‑writer handling (including error paths)</li>
 *   <li>static utility methods</li>
 *   <li>edge‑case handling for maps, arrays and special objects</li>
 * </ul>
 *
 * All tests use only the classes, constructors and methods that appear in the
 * supplied source code (or the minimal public interfaces listed in the prompt).
 * Real objects are created – no mocking of library classes except for
 * {@link WriteOptions} (which is an interface) is performed.
 */
public class JsonWriterTest {

    /** Helper that creates a JsonWriter that writes into a {@link ByteArrayOutputStream}. */
    private static JsonWriter newWriter(OutputStream out, WriteOptions opts) {
        return opts == null ? new JsonWriter(out) : new JsonWriter(out, opts);
    }

    /** Returns the JSON that has been written to the supplied writer. */
    private static String getJson(OutputStream out) {
        return out.toString();
    }

    /** --------------------------------------------------------------------- *
     *  1. Construction & simple getters
     *  --------------------------------------------------------------------- */
    @Test
    public void constructorCreatesWriterAndProvidesWriteOptions() throws Exception {
        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        JsonWriter writer = new JsonWriter(baos);
        assertNotNull("WriteOptions must be non‑null", writer.getWriteOptions());
        // The writer must be closeable without throwing.
        writer.close();
    }

    /** --------------------------------------------------------------------- *
     *  2. Basic write(Object) – null and simple values
     *  --------------------------------------------------------------------- */
    @Test
    public void writeNullProducesLiteralNull() throws Exception {
        ByteArrayOutputStream out = new ByteArrayOutputStream();
        JsonWriter writer = new JsonWriter(out);
        writer.write(null);
        assertEquals("null", getJson(out));
    }

    @Test
    public void writeSimpleStringIsQuoted() throws Exception {
        ByteArrayOutputStream out = new ByteArrayOutputStream();
        JsonWriter writer = new JsonWriter(out);
        writer.write("hello");
        assertEquals("\"hello\"", getJson(out));
    }

    @Test
    public void writePrimitiveArrayProducesCompactJson() throws Exception {
        ByteArrayOutputStream out = new ByteArrayOutputStream();
        JsonWriter writer = new JsonWriter(out);
        int[] numbers = {1, 2, 3};
        writer.write(numbers);
        assertEquals("[1,2,3]", getJson(out));
    }

    @Test
    public void writeObjectArrayWithNullsHandlesNullElements() throws Exception {
        ByteArrayOutputStream out = new ByteArrayOutputStream();
        JsonWriter writer = new JsonWriter(out);
        Object[] arr = {"a", null, "b"};
        writer.write(arr);
        assertEquals("[\"a\",null,\"b\"]", getJson(out));
    }

    @Test
    public void writeEmptyCollectionProducesEmptyArray() throws Exception {
        ByteArrayOutputStream out = new ByteArrayOutputStream();
        JsonWriter writer = new JsonWriter(out);
        List<String> empty = new ArrayList<>();
        writer.write(empty);
        assertEquals("[]", getJson(out));
    }

    @Test
    public void writeMapWithStringKeysProducesObjectNotation() throws Exception {
        ByteArrayOutputStream out = new ByteArrayOutputStream();
        JsonWriter writer = new JsonWriter(out);
        Map<String, Integer> map = new LinkedHashMap<>();
        map.put("x", 1);
        map.put("y", 2);
        writer.write(map);
        // Order is guaranteed by LinkedHashMap
        assertEquals("{\"x\":1,\"y\":2}", getJson(out));
    }

    @Test
    public void writeMapWithNonStringKeyFallsBackToTwoArrayForm() throws Exception {
        ByteArrayOutputStream out = new ByteArrayOutputStream();
        JsonWriter writer = new JsonWriter(out);
        Map<Object, Integer> map = new LinkedHashMap<>();
        map.put(5, 10);               // non‑String key
        map.put("s", 20);             // mixture – still forces two‑array form
        writer.write(map);
        String json = getJson(out);
        // The output must contain the meta‑key for keys (“@k” or “@keys”)
        assertThat(json, containsString("\"@k\""));
        // And the values meta‑key (“@e” or “@items”)
        assertThat(json, containsString("\"@e\""));
    }

    @Test
    public void writeProcessBuilderIsSerializedAsNull() throws Exception {
        ByteArrayOutputStream out = new ByteArrayOutputStream();
        JsonWriter writer = new JsonWriter(out);
        ProcessBuilder pb = new ProcessBuilder("echo", "test");
        writer.write(pb);
        assertEquals("null", getJson(out));
    }

    /** --------------------------------------------------------------------- *
     *  3. Pretty‑print/tab helpers
     *  --------------------------------------------------------------------- */
    @Test
    public void tabMethodsRespectPrettyPrintFlag() throws Exception {
        // Create a WriteOptions mock that enables pretty‑print.
        WriteOptions opts = mock(WriteOptions.class);
        when(opts.isPrettyPrint()).thenReturn(true);
        when(opts.isShortMetaKeys()).thenReturn(true);
        when(opts.isNeverShowingType()).thenReturn(false);
        when(opts.isAlwaysShowingType()).thenReturn(false);
        when(opts.isCustomWrittenClass(any())).thenReturn(false);
        when(opts.isNotCustomWrittenClass(any())).thenReturn(false);
        when(opts.isNonReferenceableClass(any())).thenReturn(false);
        when(opts.getCustomWriter(any())).thenReturn(null);
        when(opts.getAccessorsForClass(any())).thenReturn(Collections.emptyList());

        ByteArrayOutputStream out = new ByteArrayOutputStream();
        JsonWriter writer = new JsonWriter(out, opts);

        // The writer starts with depth = 0. A call to tabIn() should increase depth.
        writer.tabIn();      // depth = 1
        writer.newLine();   // writes a newline + 2 spaces
        writer.tabOut();    // depth back to 0

        String json = getJson(out);
        // Expect at least one line‑separator (system dependent) followed by two spaces.
        assertThat(json, containsString(System.lineSeparator() + "  "));
    }

    /** --------------------------------------------------------------------- *
     *  4. Custom writer handling (positive & negative paths)
     *  --------------------------------------------------------------------- */
    @Test
    public void writeUsingCustomWriterReturnsFalseWhenNoWriterDefined() throws Exception {
        // Mock WriteOptions to signal “no custom writer”.
        WriteOptions opts = mock(WriteOptions.class);
        when(opts.isNotCustomWrittenClass(any())).thenReturn(false);
        when(opts.getCustomWriter(any())).thenReturn(null);
        when(opts.isNeverShowingType()).thenReturn(false);
        when(opts.isShortMetaKeys()).thenReturn(true);
        when(opts.isNonReferenceableClass(any())).thenReturn(false);
        when(opts.getAccessorsForClass(any())).thenReturn(Collections.emptyList());

        JsonWriter writer = new JsonWriter(new ByteArrayOutputStream(), opts);
        StringWriter sw = new StringWriter();

        boolean result = writer.writeUsingCustomWriter("plain", true, sw);
        assertFalse("No custom writer should cause false result", result);
        assertEquals("", sw.toString());   // nothing written
    }

    @Test(expected = JsonIoException.class)
    public void writeUsingCustomWriterWrapsExceptionsFromCustomWriter() throws Exception {
        // Custom writer that deliberately throws IOException.
        JsonClassWriter badWriter = new JsonClassWriter() {
            @Override
            public void write(Object o, boolean showType, Writer output, WriterContext context) throws IOException {
                throw new IOException("forced failure");
            }
        };

        WriteOptions opts = mock(WriteOptions.class);
        when(opts.isNotCustomWrittenClass(any())).thenReturn(false);
        when(opts.getCustomWriter(any())).thenReturn(badWriter);
        when(opts.isNeverShowingType()).thenReturn(false);
        when(opts.isShortMetaKeys()).thenReturn(true);
        when(opts.isNonReferenceableClass(any())).thenReturn(false);
        when(opts.getAccessorsForClass(any())).thenReturn(Collections.emptyList());

        JsonWriter writer = new JsonWriter(new ByteArrayOutputStream(), opts);
        writer.writeUsingCustomWriter(new Object(), true, new StringWriter());
        // Expect JsonIoException (the test annotation handles it)
    }

    /** --------------------------------------------------------------------- *
     *  5. Static utility methods
     *  --------------------------------------------------------------------- */
    @Test
    public void writeBasicStringWritesQuotedStringWithoutEscaping() throws Exception {
        StringWriter sw = new StringWriter();
        JsonWriter.writeBasicString(sw, "plain");
        assertEquals("\"plain\"", sw.toString());
    }

    @Test
    public void writeJsonUtf8StringEscapesControlCharacters() throws Exception {
        StringWriter sw = new StringWriter();
        JsonWriter.writeJsonUtf8String(sw, "line1\nline2\t\b\f\r\"\\/");
        // Expected JSON string (control chars escaped, quote and backslash escaped)
        String expected = "\"line1\\nline2\\t\\b\\f\\r\\\"\\\\/\"";
        assertEquals(expected, sw.toString());
    }

    @Test
    public void ensureJsonPrimitiveKeysDetectsStringOnlyKeys() {
        Map<String, Integer> stringMap = new HashMap<>();
        stringMap.put("a", 1);
        assertTrue(JsonWriter.ensureJsonPrimitiveKeys(stringMap));

        Map<Object, Integer> mixedMap = new HashMap<>();
        mixedMap.put("a", 1);
        mixedMap.put(2, 3);
        assertFalse(JsonWriter.ensureJsonPrimitiveKeys(mixedMap));
    }

    /** --------------------------------------------------------------------- *
     *  6. writeObject – simple POJO serialization
     *  --------------------------------------------------------------------- */
    public static class SimplePojo {
        public int id;
        public String name;

        public SimplePojo(int id, String name) {
            this.id = id;
            this.name = name;
        }
    }

    @Test
    public void writeObjectSerializesFieldsAndTypeWhenEnabled() throws Exception {
        // Use the default WriteOptions (type is shown by default)
        ByteArrayOutputStream out = new ByteArrayOutputStream();
        JsonWriter writer = new JsonWriter(out);
        SimplePojo pojo = new SimplePojo(7, "bob");
        writer.writeObject(pojo, true, false);
        String json = getJson(out);

        // Expected format: {"@type":"...SimplePojo","id":7,"name":"bob"}
        assertThat(json, containsString("\"@type\""));
        assertThat(json, containsString("\"id\":7"));
        assertThat(json, containsString("\"name\":\"bob\""));
    }

    @Test
    public void writeObjectCanEmitBodyOnlyWhenRequested() throws Exception {
        ByteArrayOutputStream out = new ByteArrayOutputStream();
        JsonWriter writer = new JsonWriter(out);
        SimplePojo pojo = new SimplePojo(5, "alice");
        writer.writeObject(pojo, true, true);   // bodyOnly = true
        String json = getJson(out);
        // No surrounding braces – only the fields
        assertThat(json, not(startsWith("{")));
        assertThat(json, containsString("\"id\":5"));
        assertThat(json, containsString("\"name\":\"alice\""));
    }
}
