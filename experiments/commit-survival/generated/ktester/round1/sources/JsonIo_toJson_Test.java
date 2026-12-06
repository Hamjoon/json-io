package com.cedarsoftware.io;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import java.util.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import java.io.IOException;
import java.io.OutputStream;
import java.lang.reflect.Field;

@ExtendWith(MockitoExtension.class)
class JsonIo_toJson_Test {

    /**
     * Simple POJO used for serialization tests.
     */
    static class Person {

        public String name;

        public int age;

        // Default constructor required for json‑io
        public Person() {
        }

        public Person(String name, int age) {
            this.name = name;
            this.age = age;
        }
    }

    /**
     * Writer that throws a {@link JsonIoException} directly from {@code write}.
     */
    public static class MyFailingWriter extends JsonWriter {

        public MyFailingWriter(OutputStream out, WriteOptions options) {
            super(out, options);
        }

        @Override
        public void write(Object src) {
            throw new JsonIoException("forced failure");
        }
    }

    /**
     * Writer that throws a generic {@link RuntimeException} from {@code write}.
     */
    public static class MyRuntimeFailingWriter extends JsonWriter {

        public MyRuntimeFailingWriter(OutputStream out, WriteOptions options) {
            super(out, options);
        }

        @Override
        public void write(Object src) {
            throw new RuntimeException("unexpected");
        }
    }

    /**
     * Writer that throws a checked {@link IOException} from {@code write}
     * using a sneaky‑throw trick.
     */
    public static class MyIOExceptionWriter extends JsonWriter {

        public MyIOExceptionWriter(OutputStream out, WriteOptions options) {
            super(out, options);
        }

        @Override
        public void write(Object src) {
            sneakyThrow(new IOException("io fail"));
        }
    }

    /**
     * Writer whose {@code close()} method throws an {@link IOException}
     * using a sneaky‑throw trick.
     */
    public static class MyCloseFailingWriter extends JsonWriter {

        public MyCloseFailingWriter(OutputStream out, WriteOptions options) {
            super(out, options);
        }

        @Override
        public void close() {
            sneakyThrow(new IOException("close fail"));
        }
    }

    /* ********************************************************************* *
     *  Reflection helper – used to set private fields on WriteOptions       *
     * ********************************************************************* */
    private static void setOption(Object target, String fieldName, Object value) {
        try {
            Field f = target.getClass().getDeclaredField(fieldName);
            f.setAccessible(true);
            f.set(target, value);
        } catch (Exception e) {
            throw new RuntimeException("Unable to set option '" + fieldName + "'", e);
        }
    }

    /**
     * Verify that a simple POJO is converted to a JSON string containing its fields.
     */
    @Test
    void toJson_simplePojo_returnsExpectedJson() {
        Person p = new Person("John Doe", 42);
        WriteOptions options = new WriteOptionsBuilder().build();
        String json = JsonIo.toJson(p, options);
        assertNotNull(json, "Resulting JSON should not be null");
        assertTrue(json.contains("\"name\":\"John Doe\""), "JSON should contain the name field");
        assertTrue(json.contains("\"age\":42"), "JSON should contain the age field");
    }

    /**
     * Verify that pretty‑print option produces a multi‑line JSON string.
     */
    @Test
    void toJson_prettyPrint_producesFormattedJson() {
        Map<String, Object> map = new LinkedHashMap<>();
        map.put("first", 1);
        map.put("second", 2);
        WriteOptions options = new WriteOptionsBuilder().prettyPrint(// enable pretty printing
        true).build();
        String json = JsonIo.toJson(map, options);
        assertNotNull(json);
        // Pretty printed JSON contains line‑breaks (platform independent)
        assertTrue(json.contains("\n") || json.contains(System.lineSeparator()), "Pretty printed JSON should contain line breaks");
        // Verify that the ordering is preserved (LinkedHashMap) and both keys appear
        assertTrue(json.contains("\"first\"") && json.contains("\"second\""));
    }

    /**
     * Verify that passing null as the source object returns the JSON literal `null`.
     */
    @Test
    void toJson_nullSource_returnsJsonNullLiteral() {
        WriteOptions options = new WriteOptionsBuilder().build();
        String json = JsonIo.toJson(null, options);
        assertEquals("null", json.trim(), "Serializing null should produce the JSON literal 'null'");
    }

    /**
     * Verify that short‑meta‑keys option does not throw and produces a JSON string.
     */
    @Test
    void toJson_shortMetaKeys_doesNotThrowAndReturnsJson() {
        List<String> list = Arrays.asList("alpha", "beta", "gamma");
        WriteOptions options = new WriteOptionsBuilder().shortMetaKeys(// enable short meta keys
        true).build();
        String json = JsonIo.toJson(list, options);
        assertNotNull(json);
        assertTrue(json.startsWith("[") && json.endsWith("]"), "Serialized list should be a JSON array");
    }

    @Test
    void toJson_nullSourceAndNullOptions_returnsJsonNullLiteral() {
        Object src = null;
        // null options -> defaults are used internally
        WriteOptions options = null;
        String json = JsonIo.toJson(src, options);
        assertEquals("null", json.trim(), "Serialising a null source should produce the JSON literal 'null'");
    }

    @Test
    void toJson_simpleStringWithDefaultOptions_returnsQuotedJsonString() {
        String src = "simple string";
        WriteOptions options = new WriteOptionsBuilder().build();
        String json = JsonIo.toJson(src, options);
        assertEquals("\"simple string\"", json, "A plain String should be quoted in the resulting JSON");
    }

    @Test
    void toJson_simpleMapWithDefaultOptions_returnsCorrectJson() {
        Map<String, Object> src = Map.of("a", 1, "b", true);
        WriteOptions options = new WriteOptionsBuilder().build();
        String json = JsonIo.toJson(src, options);
        assertNotNull(json);
        assertTrue(json.contains("\"a\":1"));
        assertTrue(json.contains("\"b\":true"));
        assertTrue(json.startsWith("{") && json.endsWith("}"));
    }

    @Test
    void toJson_intArrayWithPrettyPrint_returnsPrettyPrintedJsonArray() {
        int[] src = new int[] { 1, 2, 3 };
        WriteOptions options = new WriteOptionsBuilder().prettyPrint(true).build();
        String json = JsonIo.toJson(src, options);
        assertNotNull(json);
        assertTrue(json.contains("\n") || json.contains(System.lineSeparator()), "Pretty‑printed JSON should contain line breaks");
        assertTrue(json.startsWith("[") && json.endsWith("]"));
    }

    @Test
    void toJson_customWriterThrowsJsonIoException_propagatesUnwrapped() {
        Object src = new Object();
        // Build a plain options instance and inject the custom writer via reflection
        WriteOptions options = new WriteOptionsBuilder().build();
        setOption(options, "customWriter", MyFailingWriter.class);
        JsonIoException ex = assertThrows(JsonIoException.class, () -> JsonIo.toJson(src, options), "JsonIoException thrown by custom writer must be re‑thrown unchanged");
        assertEquals("forced failure", ex.getMessage(), "Exception message should be the one thrown by the writer");
        assertNull(ex.getCause(), "The propagated JsonIoException should not be wrapped");
    }

    @Test
    void toJson_customWriterThrowsRuntimeException_wrapsInJsonIoException() {
        Object src = new Object();
        WriteOptions options = new WriteOptionsBuilder().build();
        setOption(options, "customWriter", MyRuntimeFailingWriter.class);
        JsonIoException ex = assertThrows(JsonIoException.class, () -> JsonIo.toJson(src, options), "RuntimeException from writer must be wrapped in JsonIoException");
        assertEquals("Unable to convert object to JSON", ex.getMessage());
        assertNotNull(ex.getCause());
        assertTrue(ex.getCause() instanceof RuntimeException);
        assertEquals("unexpected", ex.getCause().getMessage());
    }

    @Test
    void toJson_nullWriteOptions_wrapsNullPointerException() {
        Object src = new Object();
        // deliberately null
        WriteOptions options = null;
        JsonIoException ex = assertThrows(JsonIoException.class, () -> JsonIo.toJson(src, options), "Null WriteOptions should result in JsonIoException wrapping NPE");
        assertEquals("Unable to convert object to JSON", ex.getMessage());
        assertNotNull(ex.getCause());
        assertTrue(ex.getCause() instanceof NullPointerException);
    }

    @Test
    void toJson_invalidWriteOptionsConfiguration_wrapsIllegalArgumentException() {
        Object src = new Object();
        WriteOptions options = new WriteOptionsBuilder().build();
        // set an illegal maxDepth value via reflection
        setOption(options, "maxDepth", -1);
        JsonIoException ex = assertThrows(JsonIoException.class, () -> JsonIo.toJson(src, options), "IllegalArgumentException from JsonWriter must be wrapped");
        assertEquals("Unable to convert object to JSON", ex.getMessage());
        assertNotNull(ex.getCause());
        assertTrue(ex.getCause() instanceof IllegalArgumentException);
    }

    @Test
    void toJson_customWriterThrowsCheckedIOException_wrapsInJsonIoException() {
        Object src = new Object();
        WriteOptions options = new WriteOptionsBuilder().build();
        setOption(options, "customWriter", MyIOExceptionWriter.class);
        JsonIoException ex = assertThrows(JsonIoException.class, () -> JsonIo.toJson(src, options), "Checked IOException from writer must be wrapped");
        assertEquals("Unable to convert object to JSON", ex.getMessage());
        assertNotNull(ex.getCause());
        assertTrue(ex.getCause() instanceof IOException);
        assertEquals("io fail", ex.getCause().getMessage());
    }

    @Test
    void toJson_customWriterCloseFails_wrapsIOException() {
        Object src = new Object();
        WriteOptions options = new WriteOptionsBuilder().build();
        setOption(options, "customWriter", MyCloseFailingWriter.class);
        JsonIoException ex = assertThrows(JsonIoException.class, () -> JsonIo.toJson(src, options), "Exception from JsonWriter.close() must be wrapped");
        assertEquals("Unable to convert object to JSON", ex.getMessage());
        assertNotNull(ex.getCause());
        assertTrue(ex.getCause() instanceof IOException);
        assertEquals("close fail", ex.getCause().getMessage());
    }

    /**
     * Helper method that allows throwing a checked exception without declaring it.
     */
    @SuppressWarnings("unchecked")
    private static <T extends Throwable> void sneakyThrow(Throwable t) throws T {
        throw (T) t;
    }
}
