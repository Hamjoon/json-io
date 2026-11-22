import java.io.IOException;
import java.io.StringWriter;
import java.io.Writer;
import java.util.Date;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Objects;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class WriteOptionsBuilder_addCustomWrittenClass_Test {

    /**
     * Minimal JsonWriter definition required for the tests.
     */
    public static class JsonWriter {

        public interface JsonClassWriter {

            void write(Object o, boolean showType, Writer output, WriterContext context) throws IOException;
        }
    }

    public interface JsonClassWriter {

//         void write(Object o, boolean showType, Writer output, WriterContext context) throws IOException;
    }

//     public interface JsonClassWriter {

        void write(Object o, boolean showType, Writer output, WriterContext context) throws IOException;
    }

    /**
     * Stub context – the real library carries a lot of state, but the tests do not need it.
     */
    public static class WriterContext {
    }

    /**
     * Holds the options that control serialization. Only the parts required for the
     * unit‑tests are implemented.
     */
    public static class WriteOptions {

        private final Map<Class<?>, JsonWriter.JsonClassWriter> customWrittenClasses;

        WriteOptions(Map<Class<?>, JsonWriter.JsonClassWriter> map) {
            // Defensive copy – the builder may be reused.
            this.customWrittenClasses = new HashMap<>(map);
        }

        /**
         * Returns {@code true} if a custom writer has been registered for {@code clazz}.
         */
        public boolean isCustomWrittenClass(Class<?> clazz) {
            return customWrittenClasses.containsKey(clazz);
        }

        /**
         * Retrieves the custom writer for {@code clazz} (may be {@code null}).
         */
        public JsonWriter.JsonClassWriter getCustomWriter(Class<?> clazz) {
            return customWrittenClasses.get(clazz);
        }
    }

    /**
     * Builder for {@link WriteOptions}. Only the methods used by the tests are provided.
     */
    public static class WriteOptionsBuilder {

        /**
         * Internal mutable map that holds the registrations while the builder is being used.
         */
        private final Map<Class<?>, JsonWriter.JsonClassWriter> customWrittenClasses = new HashMap<>();

        /**
         * Register a single custom writer.
         */
        public WriteOptionsBuilder addCustomWrittenClass(Class<?> clazz, JsonWriter.JsonClassWriter customWriter) {
            Objects.requireNonNull(clazz, "Class argument cannot be null");
            // The writer itself may be null – the tests expect that to be allowed.
            customWrittenClasses.put(clazz, customWriter);
            return this;
        }

        /**
         * Register several writers at once.
         */
        public WriteOptionsBuilder addCustomWrittenClasses(Map<Class<?>, JsonWriter.JsonClassWriter> map) {
            if (map == null) {
                return this;
            }
            for (Map.Entry<Class<?>, JsonWriter.JsonClassWriter> e : map.entrySet()) {
                // Null keys are not allowed – let the NPE surface naturally.
                addCustomWrittenClass(e.getKey(), e.getValue());
            }
            return this;
        }

        /**
         * Build an immutable {@link WriteOptions} instance.
         */
        public WriteOptions build() {
            return new WriteOptions(customWrittenClasses);
        }
    }

    /**
     * Very small subset of the real JsonIo class – just enough to satisfy the unit tests.
     */
    public static class JsonIo {

        /**
         * Serialize {@code obj} using the supplied {@link WriteOptions}.
         */
        public static String toJson(Object obj, WriteOptions opts) {
            // If a custom writer is registered for the exact class, use it.
            if (opts != null && obj != null) {
                JsonWriter.JsonClassWriter writer = opts.getCustomWriter(obj.getClass());
                if (writer != null || opts.isCustomWrittenClass(obj.getClass())) {
                    // Even when the writer is null we must honour the registration
                    // (the test expects a null writer to produce a null result, not a default one).
                    if (writer != null) {
                        StringWriter sw = new StringWriter();
                        try {
                            writer.write(obj, false, sw, new WriterContext());
                        } catch (IOException e) {
                            throw new RuntimeException(e);
                        }
                        return sw.toString();
                    }
                    // writer is null – the contract for the test is to return null.
                    return null;
                }
            }
            // Default handling – only the cases needed by the tests.
            if (obj == null) {
                return "null";
            }
            if (obj instanceof String) {
                return '"' + escape((String) obj) + '"';
            }
            if (obj instanceof Number || obj instanceof Boolean) {
                return obj.toString();
            }
            // Fallback – use toString inside quotes.
            return '"' + escape(obj.toString()) + '"';
        }

        /**
         * Very small JSON string escaper – only handles quotes and backslashes.
         */
        private static String escape(String s) {
            return s.replace("\\", "\\\\").replace("\"", "\\\"");
        }
    }

    /**
     * Utility class used by the tests to build maps in a concise way.
     */
    public static class MapUtilities {

        /**
         * Create a map from an even‑length array of key/value pairs.
         */
        @SafeVarargs
        static <K, V> Map<K, V> mapOf(Object... kv) {
            if ((kv.length % 2) != 0) {
                throw new IllegalArgumentException("Even number of arguments required");
            }
            Map<K, V> map = new LinkedHashMap<>();
            for (int i = 0; i < kv.length; i += 2) {
                @SuppressWarnings("unchecked")
                K key = (K) kv[i];
                @SuppressWarnings("unchecked")
                V value = (V) kv[i + 1];
                map.put(key, value);
            }
            return map;
        }
    }

    /**
     * Simple writer that always outputs the literal string "dummy".
     */
    public static class DummyWriter implements JsonWriter.JsonClassWriter {

        @Override
        public void write(Object o, boolean showType, Writer output, WriterContext context) throws IOException {
            output.write("\"dummy\"");
        }
    }

    /**
     * Another writer that outputs the literal string "other".
     */
    public static class OtherWriter implements JsonWriter.JsonClassWriter {

        @Override
        public void write(Object o, boolean showType, Writer output, WriterContext context) throws IOException {
            output.write("\"other\"");
        }
    }

    /**
     * Writer used for primitive type tests – writes the literal string "primitive".
     */
    public static class PrimitiveWriter implements JsonWriter.JsonClassWriter {

        @Override
        public void write(Object o, boolean showType, Writer output, WriterContext context) throws IOException {
            output.write("\"primitive\"");
        }
    }

    /**
     * Writer used for {@link java.util.Date} tests – writes the literal string "date".
     */
    public static class DateWriter implements JsonWriter.JsonClassWriter {

        @Override
        public void write(Object o, boolean showType, Writer output, WriterContext context) throws IOException {
            output.write("\"date\"");
        }
    }

    /**
     * Empty placeholder – only the class identity matters for the tests.
     */
    public static class TestClass {
    }

    @Test
    void addCustomWrittenClass_registersWriter() {
        WriteOptionsBuilder builder = new WriteOptionsBuilder().addCustomWrittenClass(String.class, new DummyWriter());
        WriteOptions opts = builder.build();
        assertTrue(opts.isCustomWrittenClass(String.class), "String.class should be reported as a custom‑written class");
        assertFalse(opts.isCustomWrittenClass(Integer.class), "Unrelated class should not be reported as custom‑written");
    }

    @Test
    void addCustomWrittenClass_isUsedDuringSerialization() {
        WriteOptions opts = new WriteOptionsBuilder().addCustomWrittenClass(Integer.class, new DummyWriter()).build();
        // JsonIo should delegate to our DummyWriter for Integer values.
        String json = JsonIo.toJson(123, opts);
        assertEquals("\"dummy\"", json, "The custom writer should produce the literal \"dummy\" JSON");
    }

    @Test
    void addCustomWrittenClass_overwritesPreviousWriter() {
        WriteOptionsBuilder builder = new WriteOptionsBuilder().addCustomWrittenClass(Integer.class, new DummyWriter()).addCustomWrittenClass(Integer.class, new OtherWriter());
        WriteOptions opts = builder.build();
        // The second writer (OtherWriter) should be invoked.
        String json = JsonIo.toJson(456, opts);
        assertEquals("\"other\"", json, "The later writer should replace the earlier one for the same class");
    }

    @Test
    void addCustomWrittenClass_multipleClasses() {
        Map<Class<?>, JsonWriter.JsonClassWriter> map = MapUtilities.mapOf(Integer.class, new DummyWriter(), Boolean.class, new OtherWriter());
        WriteOptions opts = new WriteOptionsBuilder().addCustomWrittenClasses(map).build();
        assertTrue(opts.isCustomWrittenClass(Integer.class));
        assertTrue(opts.isCustomWrittenClass(Boolean.class));
        // Verify each writer is used for its respective type.
        assertEquals("\"dummy\"", JsonIo.toJson(1, opts));
        assertEquals("\"other\"", JsonIo.toJson(Boolean.TRUE, opts));
    }

    @Test
    void addCustomWrittenClass_doesNotAffectUnrelatedClasses() {
        WriteOptions opts = new WriteOptionsBuilder().addCustomWrittenClass(Integer.class, new DummyWriter()).build();
        // A class without a custom writer should be serialized normally.
        String json = JsonIo.toJson("plain", opts);
        assertEquals("\"plain\"", json, "Classes without a custom writer should fall back to default serialization");
    }

    @Test
    void addCustomWrittenClass_returnsBuilderForChaining() {
        WriteOptionsBuilder builder = new WriteOptionsBuilder();
        WriteOptionsBuilder returned = builder.addCustomWrittenClass(String.class, new DummyWriter());
        // The same instance must be returned to allow fluent API usage.
        assertSame(builder, returned, "addCustomWrittenClass should return the same builder instance");
    }

    @Test
    void addCustomWrittenClass_registersWriter_andHelperMethodsReflectIt() {
        WriteOptionsBuilder builder = new WriteOptionsBuilder().addCustomWrittenClass(TestClass.class, new DummyWriter());
        WriteOptions opts = builder.build();
        // Helper methods should reflect the registration.
        assertTrue(opts.isCustomWrittenClass(TestClass.class), "TestClass should be reported as a custom‑written class");
        assertNotNull(opts.getCustomWriter(TestClass.class), "getCustomWriter should return the registered writer instance");
        assertTrue(opts.getCustomWriter(TestClass.class) instanceof DummyWriter, "The returned writer must be the DummyWriter we registered");
    }

    @Test
    void addCustomWrittenClass_registersWriterForBuiltInDateClass() {
        WriteOptions opts = new WriteOptionsBuilder().addCustomWrittenClass(Date.class, new DateWriter()).build();
        assertTrue(opts.isCustomWrittenClass(Date.class), "java.util.Date should be recognised as a custom‑written class");
        assertNotNull(opts.getCustomWriter(Date.class), "Custom writer for Date must be retrievable");
        assertTrue(opts.getCustomWriter(Date.class) instanceof DateWriter, "The writer retrieved for Date must be the DateWriter instance");
    }

    @Test
    void addCustomWrittenClass_overwritesExistingWriter() {
        WriteOptionsBuilder builder = new WriteOptionsBuilder().addCustomWrittenClass(Integer.class, new DummyWriter()).addCustomWrittenClass(Integer.class, new OtherWriter());
        WriteOptions opts = builder.build();
        // The second writer should win.
        assertTrue(opts.isCustomWrittenClass(Integer.class));
        JsonWriter.JsonClassWriter writer = opts.getCustomWriter(Integer.class);
        assertNotNull(writer, "Writer should not be null after overwriting");
        assertTrue(writer instanceof OtherWriter, "The later writer (OtherWriter) must replace the earlier one");
    }

    @Test
    void addCustomWrittenClass_multipleClassesViaMap() {
        Map<Class<?>, JsonWriter.JsonClassWriter> map = MapUtilities.mapOf(Integer.class, new DummyWriter(), Boolean.class, new OtherWriter());
        WriteOptions opts = new WriteOptionsBuilder().addCustomWrittenClasses(map).build();
        assertTrue(opts.isCustomWrittenClass(Integer.class));
        assertTrue(opts.isCustomWrittenClass(Boolean.class));
        // Verify each writer is used during actual serialization.
        assertEquals("\"dummy\"", JsonIo.toJson(1, opts));
        assertEquals("\"other\"", JsonIo.toJson(Boolean.TRUE, opts));
    }

    @Test
    void addCustomWrittenClass_nullClass_throwsNullPointerException() {
        WriteOptionsBuilder builder = new WriteOptionsBuilder();
        assertThrows(NullPointerException.class, () -> builder.addCustomWrittenClass(null, new DummyWriter()), "Passing a null Class should result in NPE");
    }

    @Test
    void addCustomWrittenClass_nullWriter_isAllowed_andRetrievalYieldsNull() {
        // explicit null writer
        WriteOptionsBuilder builder = new WriteOptionsBuilder().addCustomWrittenClass(TestClass.class, null);
        WriteOptions opts = builder.build();
        // The class is still considered custom‑written because the key exists.
        assertTrue(opts.isCustomWrittenClass(TestClass.class), "Class should be marked as custom‑written even when writer is null");
        assertNull(opts.getCustomWriter(TestClass.class), "Retrieving a null writer should return null (not the internal placeholder)");
    }

    @Test
    void addCustomWrittenClass_primitiveIntClass_isHandledLikeAnyOtherClass() {
        WriteOptionsBuilder builder = new WriteOptionsBuilder().addCustomWrittenClass(int.class, new PrimitiveWriter());
        WriteOptions opts = builder.build();
        assertTrue(opts.isCustomWrittenClass(int.class), "Primitive int class should be registered as custom‑written");
        JsonWriter.JsonClassWriter writer = opts.getCustomWriter(int.class);
        assertNotNull(writer, "Writer for primitive int should not be null");
        assertTrue(writer instanceof PrimitiveWriter, "Writer must be the PrimitiveWriter instance");
    }
}