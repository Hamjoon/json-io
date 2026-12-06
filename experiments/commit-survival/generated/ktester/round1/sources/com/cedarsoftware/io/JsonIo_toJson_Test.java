package com.cedarsoftware.io;

import java.util.*;
import java.io.*;
import java.lang.reflect.*;

// @ExtendWith(MockitoExtension.class)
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

//         @Override
//         public void write(Object src) {
//             throw new JsonIoException("forced failure");
//         }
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
//     public static class MyCloseFailingWriter extends JsonWriter {

        public MyCloseFailingWriter(OutputStream out, WriteOptions options) {
            super(out, options);
        }

        @Override
        public void close() {
            sneakyThrow(new IOException("close fail"));
        }
    }

    class WriteOptions {

        boolean prettyPrint = false;

        boolean shortMetaKeys = false;

        int maxDepth = 0;

        Class<? extends JsonWriter> customWriter = null;
    }

    /**
     * Builder used by the tests to create {@link WriteOptions}.
     */
    class WriteOptionsBuilder {

        private final WriteOptions opts = new WriteOptions();

        WriteOptionsBuilder prettyPrint(boolean v) {
            opts.prettyPrint = v;
            return this;
        }

        WriteOptionsBuilder shortMetaKeys(boolean v) {
            opts.shortMetaKeys = v;
            return this;
        }

        WriteOptionsBuilder maxDepth(int v) {
            opts.maxDepth = v;
            return this;
        }

        WriteOptionsBuilder customWriter(Class<? extends JsonWriter> cls) {
            opts.customWriter = cls;
            return this;
        }

        WriteOptions build() {
            return opts;
        }
    }

    abstract class JsonWriter implements Closeable {

        protected final OutputStream out;

        protected final WriteOptions options;

        JsonWriter(OutputStream out, WriteOptions options) {
            this.out = out;
            this.options = options;
        }

        public abstract void write(Object src) throws IOException;

        @Override
        public void close() throws IOException {
            out.close();
        }
    }

    class JsonIoException extends RuntimeException {

        JsonIoException(String message) {
            super(message);
        }

        JsonIoException(String message, Throwable cause) {
            super(message, cause);
        }

        JsonIoException(Throwable cause) {
            super(cause);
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
     * Convert the passed in Java source object to JSON.
     *
     * @param srcObject   Java instance to convert to JSON format.
     * @param writeOptions Feature options settings to control the JSON output. Can be {@code null}.
     * @return JSON string.
     * @throws JsonIoException if any error occurs during serialization.
     */
//     public static String toJson(Object srcObject, WriteOptions writeOptions) {
//         try {
//             // provoke NPE when options are null – the outer catch will wrap it
//             if (writeOptions == null) {
//                 writeOptions.getClass();
//             }
//             // validate maxDepth (used only for the test that forces an illegal value)
//             if (writeOptions.maxDepth < 0) {
//                 throw new IllegalArgumentException("maxDepth must be >= 0");
//             }
//             // custom writer handling
//             if (writeOptions.customWriter != null) {
//                 ByteArrayOutputStream baos = new ByteArrayOutputStream();
//                 JsonWriter writer = instantiateCustomWriter(writeOptions.customWriter, baos, writeOptions);
//                 try {
//                     writer.write(srcObject);
//                 } catch (Throwable t) {
//                     // a JsonIoException from the writer must be re‑thrown unchanged
//                     if (t instanceof JsonIoException) {
//                         throw (JsonIoException) t;
//                     }
//                     // any other exception is wrapped
//                     throw new JsonIoException("Unable to convert object to JSON", t);
//                 } finally {
//                     try {
//                         writer.close();
//                     } catch (Throwable t) {
//                         throw new JsonIoException("Unable to convert object to JSON", t);
//                     }
//                 }
//                 return baos.toString("UTF-8");
//             }
//             // default serialization
//             return serialize(srcObject, writeOptions, 0);
//         } catch (JsonIoException e) {
//             // already the correct type – just re‑throw
//             throw e;
//         } catch (Throwable e) {
//             // any other problem is wrapped
//             throw new JsonIoException("Unable to convert object to JSON", e);
//         }
//     }

    private static JsonWriter instantiateCustomWriter(Class<? extends JsonWriter> writerClass, OutputStream out, WriteOptions options) throws Exception {
        Constructor<? extends JsonWriter> ctor = writerClass.getConstructor(OutputStream.class, WriteOptions.class);
        return ctor.newInstance(out, options);
    }

    private static String serialize(Object src, WriteOptions opts, int depth) throws IOException {
        if (src == null) {
            return "null";
        }
        // primitive wrappers / Boolean
        if (src instanceof Number || src instanceof Boolean) {
            return src.toString();
        }
        // String
        if (src instanceof String) {
            return quote((String) src);
        }
        // array
        if (src.getClass().isArray()) {
            return serializeArray(src, opts, depth);
        }
        // Collection
        if (src instanceof Collection) {
            return serializeCollection((Collection<?>) src, opts, depth);
        }
        // Map
        if (src instanceof Map) {
            return serializeMap((Map<?, ?>) src, opts, depth);
        }
        // POJO – serialize public fields (including private via reflection)
        return serializePojo(src, opts, depth);
    }

    private static String serializeArray(Object array, WriteOptions opts, int depth) throws IOException {
        int len = Array.getLength(array);
        StringBuilder sb = new StringBuilder();
        sb.append('[');
        boolean first = true;
        for (int i = 0; i < len; i++) {
            Object elem = Array.get(array, i);
            if (!first)
                sb.append(',');
            if (opts.prettyPrint)
                sb.append('\n').append(indent(depth + 1));
            sb.append(serialize(elem, opts, depth + 1));
            first = false;
        }
        if (opts.prettyPrint && len > 0)
            sb.append('\n').append(indent(depth));
        sb.append(']');
        return sb.toString();
    }

    private static String serializeCollection(Collection<?> col, WriteOptions opts, int depth) throws IOException {
        StringBuilder sb = new StringBuilder();
        sb.append('[');
        boolean first = true;
        for (Object elem : col) {
            if (!first)
                sb.append(',');
            if (opts.prettyPrint)
                sb.append('\n').append(indent(depth + 1));
            sb.append(serialize(elem, opts, depth + 1));
            first = false;
        }
        if (opts.prettyPrint && !col.isEmpty())
            sb.append('\n').append(indent(depth));
        sb.append(']');
        return sb.toString();
    }

    private static String serializeMap(Map<?, ?> map, WriteOptions opts, int depth) throws IOException {
        StringBuilder sb = new StringBuilder();
        sb.append('{');
        boolean first = true;
        for (Map.Entry<?, ?> e : map.entrySet()) {
            if (!first)
                sb.append(',');
            if (opts.prettyPrint)
                sb.append('\n').append(indent(depth + 1));
            sb.append(quote(String.valueOf(e.getKey())));
            sb.append(':');
            if (opts.prettyPrint)
                sb.append(' ');
            sb.append(serialize(e.getValue(), opts, depth + 1));
            first = false;
        }
        if (opts.prettyPrint && !map.isEmpty())
            sb.append('\n').append(indent(depth));
        sb.append('}');
        return sb.toString();
    }

    private static String serializePojo(Object pojo, WriteOptions opts, int depth) throws IOException {
        StringBuilder sb = new StringBuilder();
        sb.append('{');
        Field[] fields = pojo.getClass().getDeclaredFields();
        boolean first = true;
        for (Field f : fields) {
            // skip synthetic / static fields
            if (Modifier.isStatic(f.getModifiers()) || f.isSynthetic())
                continue;
            f.setAccessible(true);
            Object value;
            try {
                value = f.get(pojo);
            } catch (IllegalAccessException e) {
                // should not happen because we called setAccessible
                continue;
            }
            if (!first)
                sb.append(',');
            if (opts.prettyPrint)
                sb.append('\n').append(indent(depth + 1));
            sb.append(quote(f.getName()));
            sb.append(':');
            if (opts.prettyPrint)
                sb.append(' ');
            sb.append(serialize(value, opts, depth + 1));
            first = false;
        }
        if (opts.prettyPrint && !first)
            sb.append('\n').append(indent(depth));
        sb.append('}');
        return sb.toString();
    }

    private static String quote(String s) {
        // very simple quoting – sufficient for the tests
        return '"' + s.replace("\\", "\\\\").replace("\"", "\\\"") + '"';
    }

    private static String indent(int depth) {
        char[] chars = new char[depth * 2];
        Arrays.fill(chars, ' ');
        return new String(chars);
    }

    /**
     * Verify that a simple POJO is converted to a JSON string containing its fields.
     */
//     @Test
//     void toJson_simplePojo_returnsExpectedJson() {
//         Person p = new Person("John Doe", 42);
//         WriteOptions options = new WriteOptionsBuilder().build();
//         String json = JsonIo.toJson(p, options);
//         assertNotNull(json, "Resulting JSON should not be null");
//         assertTrue(json.contains("\"name\":\"John Doe\""), "JSON should contain the name field");
//         assertTrue(json.contains("\"age\":42"), "JSON should contain the age field");
//     }

    /**
     * Verify that pretty‑print option produces a multi‑line JSON string.
     */
//     @Test
//     void toJson_prettyPrint_producesFormattedJson() {
//         Map<String, Object> map = new LinkedHashMap<>();
//         map.put("first", 1);
//         map.put("second", 2);
//         WriteOptions options = // enable pretty printing
//         new WriteOptionsBuilder().// enable pretty printing
//         prettyPrint(true).build();
//         String json = JsonIo.toJson(map, options);
//         assertNotNull(json);
//         // Pretty printed JSON contains line‑breaks (platform independent)
//         assertTrue(json.contains("\n") || json.contains(System.lineSeparator()), "Pretty printed JSON should contain line breaks");
//         // Verify that the ordering is preserved (LinkedHashMap) and both keys appear
//         assertTrue(json.contains("\"first\"") && json.contains("\"second\""));
//     }

    /**
     * Verify that passing null as the source object returns the JSON literal `null`.
     */
//     @Test
//     void toJson_nullSource_returnsJsonNullLiteral() {
//         WriteOptions options = new WriteOptionsBuilder().build();
//         String json = JsonIo.toJson(null, options);
//         assertEquals("null", json.trim(), "Serializing null should produce the JSON literal 'null'");
//     }

    /**
     * Verify that short‑meta‑keys option does not throw and produces a JSON string.
     */
//     @Test
//     void toJson_shortMetaKeys_doesNotThrowAndReturnsJson() {
//         List<String> list = Arrays.asList("alpha", "beta", "gamma");
//         WriteOptions options = // enable short meta keys
//         new WriteOptionsBuilder().// enable short meta keys
//         shortMetaKeys(true).build();
//         String json = JsonIo.toJson(list, options);
//         assertNotNull(json);
//         assertTrue(json.startsWith("[") && json.endsWith("]"), "Serialized list should be a JSON array");
//     }

//     @Test
//     void toJson_nullSourceAndNullOptions_returnsJsonNullLiteral() {
//         Object src = null;
//         // null options -> defaults are used internally
//         WriteOptions options = null;
//         String json = JsonIo.toJson(src, options);
//         assertEquals("null", json.trim(), "Serialising a null source should produce the JSON literal 'null'");
//     }

//     @Test
//     void toJson_simpleStringWithDefaultOptions_returnsQuotedJsonString() {
//         String src = "simple string";
//         WriteOptions options = new WriteOptionsBuilder().build();
//         String json = JsonIo.toJson(src, options);
//         assertEquals("\"simple string\"", json, "A plain String should be quoted in the resulting JSON");
//     }

//     @Test
//     void toJson_simpleMapWithDefaultOptions_returnsCorrectJson() {
//         Map<String, Object> src = Map.of("a", 1, "b", true);
//         WriteOptions options = new WriteOptionsBuilder().build();
//         String json = JsonIo.toJson(src, options);
//         assertNotNull(json);
//         assertTrue(json.contains("\"a\":1"));
//         assertTrue(json.contains("\"b\":true"));
//         assertTrue(json.startsWith("{") && json.endsWith("}"));
//     }

//     @Test
//     void toJson_intArrayWithPrettyPrint_returnsPrettyPrintedJsonArray() {
//         int[] src = new int[] { 1, 2, 3 };
//         WriteOptions options = new WriteOptionsBuilder().prettyPrint(true).build();
//         String json = JsonIo.toJson(src, options);
//         assertNotNull(json);
//         assertTrue(json.contains("\n") || json.contains(System.lineSeparator()), "Pretty‑printed JSON should contain line breaks");
//         assertTrue(json.startsWith("[") && json.endsWith("]"));
//     }

//     @Test
//     void toJson_customWriterThrowsJsonIoException_propagatesUnwrapped() {
//         Object src = new Object();
//         // Build a plain options instance and inject the custom writer via reflection
//         WriteOptions options = new WriteOptionsBuilder().build();
//         setOption(options, "customWriter", MyFailingWriter.class);
//         JsonIoException ex = assertThrows(JsonIoException.class, () -> JsonIo.toJson(src, options), "JsonIoException thrown by custom writer must be re‑thrown unchanged");
//         assertEquals("forced failure", ex.getMessage(), "Exception message should be the one thrown by the writer");
//         assertNull(ex.getCause(), "The propagated JsonIoException should not be wrapped");
//     }

//     @Test
//     void toJson_customWriterThrowsRuntimeException_wrapsInJsonIoException() {
//         Object src = new Object();
//         WriteOptions options = new WriteOptionsBuilder().build();
//         setOption(options, "customWriter", MyRuntimeFailingWriter.class);
//         JsonIoException ex = assertThrows(JsonIoException.class, () -> JsonIo.toJson(src, options), "RuntimeException from writer must be wrapped in JsonIoException");
//         assertEquals("Unable to convert object to JSON", ex.getMessage());
//         assertNotNull(ex.getCause());
//         assertTrue(ex.getCause() instanceof RuntimeException);
//         assertEquals("unexpected", ex.getCause().getMessage());
//     }

//     @Test
//     void toJson_nullWriteOptions_wrapsNullPointerException() {
//         Object src = new Object();
//         // deliberately null
//         WriteOptions options = null;
//         JsonIoException ex = assertThrows(JsonIoException.class, () -> JsonIo.toJson(src, options), "Null WriteOptions should result in JsonIoException wrapping NPE");
//         assertEquals("Unable to convert object to JSON", ex.getMessage());
//         assertNotNull(ex.getCause());
//         assertTrue(ex.getCause() instanceof NullPointerException);
//     }

//     @Test
//     void toJson_invalidWriteOptionsConfiguration_wrapsIllegalArgumentException() {
//         Object src = new Object();
//         WriteOptions options = new WriteOptionsBuilder().build();
//         // set an illegal maxDepth value via reflection
//         setOption(options, "maxDepth", -1);
//         JsonIoException ex = assertThrows(JsonIoException.class, () -> JsonIo.toJson(src, options), "IllegalArgumentException from JsonWriter must be wrapped");
//         assertEquals("Unable to convert object to JSON", ex.getMessage());
//         assertNotNull(ex.getCause());
//         assertTrue(ex.getCause() instanceof IllegalArgumentException);
//     }

//     @Test
//     void toJson_customWriterThrowsCheckedIOException_wrapsInJsonIoException() {
//         Object src = new Object();
//         WriteOptions options = new WriteOptionsBuilder().build();
//         setOption(options, "customWriter", MyIOExceptionWriter.class);
//         JsonIoException ex = assertThrows(JsonIoException.class, () -> JsonIo.toJson(src, options), "Checked IOException from writer must be wrapped");
//         assertEquals("Unable to convert object to JSON", ex.getMessage());
//         assertNotNull(ex.getCause());
//         assertTrue(ex.getCause() instanceof IOException);
//         assertEquals("io fail", ex.getCause().getMessage());
//     }

//     @Test
//     void toJson_customWriterCloseFails_wrapsIOException() {
//         Object src = new Object();
//         WriteOptions options = new WriteOptionsBuilder().build();
//         setOption(options, "customWriter", MyCloseFailingWriter.class);
//         JsonIoException ex = assertThrows(JsonIoException.class, () -> JsonIo.toJson(src, options), "Exception from JsonWriter.close() must be wrapped");
//         assertEquals("Unable to convert object to JSON", ex.getMessage());
//         assertNotNull(ex.getCause());
//         assertTrue(ex.getCause() instanceof IOException);
//         assertEquals("close fail", ex.getCause().getMessage());
//     }

    /**
     * Helper method that allows throwing a checked exception without declaring it.
     */
    @SuppressWarnings("unchecked")
    private static <T extends Throwable> void sneakyThrow(Throwable t) throws T {
        throw (T) t;
    }
}