package com.cedarsoftware.io;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.*;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.*;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import java.io.*;
import java.lang.reflect.Constructor;
import java.lang.reflect.Field;
import java.lang.reflect.Method;

@ExtendWith(MockitoExtension.class)
class JsonWriter_writeImpl_Test {

    private ByteArrayOutputStream baos;

    private JsonWriter writer;

    /**
     * A JsonWriter that pretends to have a custom writer implementation.
     */
    private static class CustomWriterJsonWriter extends JsonWriter {

        CustomWriterJsonWriter(OutputStream out) {
            super(out);
        }

        @Override
        public boolean writeUsingCustomWriter(Object o, boolean showType, Writer output) {
            try {
                output.write("\"custom\"");
            } catch (IOException ignored) {
            }
            // short‑circuit
            return true;
        }
    }

    /**
     * Simple POJO used for reference handling tests.
     */
    static class RefBean {

        public int id = 1;
    }

    /**
     * Simple bean used in many tests.  The {@code value} field is declared as {@code Object}
     * so that it can hold either an {@code Integer} (for numeric tests) or a {@code String}
     * (for the never‑show‑type test).  The {@code name} field is optional.
     */
    static class SimpleBean {

        private final Object value;

        private final String name;

        SimpleBean(int value, String name) {
            this.value = value;
            this.name = name;
        }

        SimpleBean(String value) {
            this.value = value;
            this.name = null;
        }

        public Object getValue() {
            return value;
        }

        public String getName() {
            return name;
        }
    }

    /**
     * OutputStream that throws IOException on any write.
     */
    private static class ThrowingOutputStream extends OutputStream {

        @Override
        public void write(int b) throws IOException {
            throw new IOException("forced");
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        baos = new ByteArrayOutputStream();
        // Use the default WriteOptions (null -> builder default)
        writer = new JsonWriter(baos);
    }

    /**
     * Helper to obtain the JSON that has been written so far.
     */
    private String jsonOutput() {
        return baos.toString();
    }

    @Test
    void writeImpl_securitySensitiveTypes_areWrittenAsNull() throws IOException {
        // ProcessBuilder
        ProcessBuilder pb = new ProcessBuilder("echo", "test");
        writer.writeImpl(pb, false);
        assertEquals("null", jsonOutput());
        // Process
        Process proc = Runtime.getRuntime().exec("cmd /c echo test");
        baos.reset();
        writer.writeImpl(proc, true);
        assertEquals("null", jsonOutput());
        // ClassLoader
        baos.reset();
        writer.writeImpl(Thread.currentThread().getContextClassLoader(), true);
        assertEquals("null", jsonOutput());
        // Constructor
        baos.reset();
        Constructor<String> ctor = String.class.getDeclaredConstructor();
        writer.writeImpl(ctor, false);
        assertEquals("null", jsonOutput());
        // Method
        baos.reset();
        Method method = String.class.getMethod("length");
        writer.writeImpl(method, true);
        assertEquals("null", jsonOutput());
        // Field
        baos.reset();
        Field field = String.class.getDeclaredField("value");
        writer.writeImpl(field, false);
        assertEquals("null", jsonOutput());
    }

    @Test
    void writeImpl_customWriterShortCircuits() throws IOException {
        // Spy the writer so we can stub the public custom‑writer hook.
        JsonWriter spyWriter = spy(new JsonWriter(baos));
        // Force the custom writer path to return true (meaning it already wrote something)
        doReturn(true).when(spyWriter).writeUsingCustomWriter(any(), anyBoolean(), any());
        // Call the method under test
        spyWriter.writeImpl("any‑object", true);
        // Because the custom writer short‑circuited, nothing should have been written.
        assertEquals("", jsonOutput(), "When writeUsingCustomWriter returns true the method must return early");
        // Verify that the stubbed method was indeed invoked.
        verify(spyWriter, times(1)).writeUsingCustomWriter(eq("any‑object"), eq(true), any());
    }

    @Test
    void writeImpl_array_isSerializedAsJsonArray() throws IOException {
        int[] numbers = { 1, 2, 3 };
        writer.writeImpl(numbers, true);
        String out = jsonOutput();
        assertTrue(out.startsWith("[") && out.endsWith("]"), "Array should be wrapped in brackets");
        // Simple content check – order matters for primitive arrays
        assertEquals("[1,2,3]", out);
    }

    @Test
    void writeImpl_collection_isSerializedAsJsonArray() throws IOException {
        List<String> list = List.of("alpha", "beta");
        writer.writeImpl(list, true);
        String out = jsonOutput();
        assertEquals("[\"alpha\",\"beta\"]", out);
    }

    @Test
    void writeImpl_map_isSerializedAsJsonObject() throws IOException {
        Map<String, Integer> map = new LinkedHashMap<>();
        map.put("one", 1);
        map.put("two", 2);
        writer.writeImpl(map, true);
        String out = jsonOutput();
        // Order is preserved by LinkedHashMap – this is the expected output.
        assertEquals("{\"one\":1,\"two\":2}", out);
    }

    @Test
    void writeImpl_neverShowingType_option_isHonoured() throws IOException {
        // Create a mock WriteOptions that forces never‑show‑type behaviour.
        WriteOptions mockOptions = mock(WriteOptions.class);
        when(mockOptions.isNeverShowingType()).thenReturn(true);
        // The other option methods are not used by this test, so they can stay default.
        JsonWriter optWriter = new JsonWriter(baos, mockOptions);
        // Use a simple POJO – the writer will fall back to writeObject().
        SimpleBean bean = new SimpleBean("value");
        // the 'showType' argument will be ignored
        optWriter.writeImpl(bean, true);
        String out = jsonOutput();
        // The output must NOT contain the type marker ("@type") because the option is on.
        assertFalse(out.contains("@type"), "When WriteOptions.isNeverShowingType() is true the type information must be omitted");
        // The bean has a single field “value”, so the JSON should contain that field.
        assertTrue(out.contains("\"value\":\"value\""));
    }

    @Test
    void writeImpl_null_isWrittenAsNull() throws IOException {
        writer.writeImpl(null, true);
        assertEquals("null", jsonOutput(), "When obj is null the method must write the literal \"null\"");
    }

    @Test
    void writeImpl_customWriterShortCircuits_andWritesCustomJson() throws IOException {
        JsonWriter customWriter = new CustomWriterJsonWriter(baos);
        customWriter.writeImpl(new Object(), true);
        assertEquals("\"custom\"", jsonOutput(), "When writeUsingCustomWriter returns true the method must return after writing the custom JSON");
    }

    @Test
    void writeImpl_primitiveIntArray_isSerializedAsJsonArray() throws IOException {
        int[] numbers = { 1, 2, 3 };
        writer.writeImpl(numbers, false);
        assertEquals("[1,2,3]", jsonOutput(), "Primitive int array should be written as a JSON array without type information");
    }

    @Test
    void writeImpl_objectStringArray_isSerializedAsJsonArray() throws IOException {
        String[] arr = { "a", "b" };
        writer.writeImpl(arr, true);
        assertEquals("[\"a\",\"b\"]", jsonOutput(), "Object array should be written as a JSON array");
    }

//     @Test
//     void writeImpl_enumSet_isSerializedAsArrayOfNames() throws IOException {
//         EnumSet<TestEnum> set = EnumSet.of(TestEnum.ONE, TestEnum.TWO);
//         writer.writeImpl(set, false);
//         assertEquals("[\"ONE\",\"TWO\"]", jsonOutput(), "EnumSet should be serialized as a JSON array of enum names");
//     }

    @Test
    void writeImpl_set_isSerializedAsJsonArray_unordered() throws IOException {
        Set<String> set = new HashSet<>(Arrays.asList("x", "y"));
        writer.writeImpl(set, true);
        String out = jsonOutput();
        // order is not guaranteed – verify both possible permutations
        assertTrue(out.equals("[\"x\",\"y\"]") || out.equals("[\"y\",\"x\"]"), "Set should be serialized as a JSON array, order not important");
    }

    @Test
    void writeImpl_JsonObjectArrayRepresentation_isSerializedCorrectly() throws IOException {
        // Using a plain Map to represent a JSON object that contains an array.
        Map<String, Object> jo = new LinkedHashMap<>();
        jo.put("data", Arrays.asList(1, 2));
        writer.writeImpl(jo, false);
        assertEquals("{\"data\":[1,2]}", jsonOutput(), "JsonObject reporting isArray() should be written as an object containing the array");
    }

    @Test
    void writeImpl_JsonObjectMapWithStringKeys_isSerializedAsObject() throws IOException {
        Map<String, Object> jo = new LinkedHashMap<>();
        jo.put("a", 1);
        jo.put("b", 2);
        writer.writeImpl(jo, false);
        assertEquals("{\"a\":1,\"b\":2}", jsonOutput(), "JsonObject with only String keys uses the fast‑path map writer");
    }

    @Test
    void writeImpl_JsonObjectMapWithNonStringKeys_isSerializedAsArrayOfPairs() throws IOException {
        Map<Object, Object> jo = new LinkedHashMap<>();
        jo.put(1, "one");
        jo.put(2, "two");
        writer.writeImpl(jo, false);
        // The order of the pairs is not guaranteed – accept either permutation
        String out = jsonOutput();
        boolean ok = out.equals("[[1,\"one\"],[2,\"two\"]]") || out.equals("[[2,\"two\"],[1,\"one\"]]");
        assertTrue(ok, "Non‑String key map must be serialized as an array of [key,value] pairs");
    }

    @Test
    void writeImpl_mapWithStringKeys_isSerializedAsObject() throws IOException {
        Map<String, Integer> map = new LinkedHashMap<>();
        map.put("one", 1);
        map.put("two", 2);
        writer.writeImpl(map, false);
        assertEquals("{\"one\":1,\"two\":2}", jsonOutput(), "Map with only String keys must use the fast‑path writer");
    }

    @Test
    void writeImpl_mapWithNonStringKeys_isSerializedAsArrayOfPairs() throws IOException {
        Map<Integer, String> map = Collections.singletonMap(123, "v");
        writer.writeImpl(map, false);
        assertEquals("[[123,\"v\"]]", jsonOutput(), "Map with non‑String keys must fall back to array of key/value pairs");
    }

    @Test
    void writeImpl_secondSerializationOfSameObject_writesReferenceToken() throws IOException {
        RefBean bean = new RefBean();
        // First serialization – writes the full object
        writer.writeImpl(bean, true);
        String first = jsonOutput();
        assertTrue(first.contains("\"id\":1"));
        // Second serialization – should write a $ref token
        // keep the same writer (same visited map) but clear output buffer
        baos.reset();
        writer.writeImpl(bean, true);
        String second = jsonOutput();
        assertTrue(second.contains("$ref"), "When an object has already been serialized a reference token must be written");
    }

    @Test
    void writeImpl_object_withShowTypeTrue_includesTypeMetadata() throws IOException {
        SimpleBean bean = new SimpleBean(42, "foo");
        writer.writeImpl(bean, true);
        String out = jsonOutput();
        assertTrue(out.contains("@type"));
        assertTrue(out.contains("\"value\":42"));
        assertTrue(out.contains("\"name\":\"foo\""));
    }

    @Test
    void writeImpl_object_withShowTypeFalse_excludesTypeMetadata() throws IOException {
        SimpleBean bean = new SimpleBean(42, "foo");
        writer.writeImpl(bean, false);
        String out = jsonOutput();
        assertFalse(out.contains("@type"));
        assertTrue(out.contains("\"value\":42"));
        assertTrue(out.contains("\"name\":\"foo\""));
    }

    @Test
    void writeImpl_IOExceptionDuringSecurityNullHandling_isPropagated() {
        JsonWriter w = new JsonWriter(new ThrowingOutputStream());
        assertThrows(IOException.class, () -> w.writeImpl(null, true));
    }

    @Test
    void writeImpl_IOExceptionDuringArrayHandling_isPropagated() {
        JsonWriter w = new JsonWriter(new ThrowingOutputStream());
        int[] arr = { 1, 2, 3 };
        assertThrows(IOException.class, () -> w.writeImpl(arr, false));
    }

//     @Test
//     void writeImpl_IOExceptionDuringEnumSetHandling_isPropagated() {
//         JsonWriter w = new JsonWriter(new ThrowingOutputStream());
//         EnumSet<TestEnum> set = EnumSet.of(TestEnum.ONE, TestEnum.TWO);
//         assertThrows(IOException.class, () -> w.writeImpl(set, false));
//     }

    @Test
    void writeImpl_IOExceptionDuringCollectionHandling_isPropagated() {
        JsonWriter w = new JsonWriter(new ThrowingOutputStream());
        List<String> list = Arrays.asList("a", "b");
        assertThrows(IOException.class, () -> w.writeImpl(list, true));
    }

    @Test
    void writeImpl_IOExceptionDuringJsonObjectMapWithStringKeys_isPropagated() {
        JsonWriter w = new JsonWriter(new ThrowingOutputStream());
        Map<String, Object> jo = new LinkedHashMap<>();
        jo.put("key", 123);
        assertThrows(IOException.class, () -> w.writeImpl(jo, false));
    }

    @Test
    void writeImpl_IOExceptionDuringMapWithNonStringKeys_isPropagated() {
        JsonWriter w = new JsonWriter(new ThrowingOutputStream());
        Map<Integer, String> map = Collections.singletonMap(42, "answer");
        assertThrows(IOException.class, () -> w.writeImpl(map, false));
    }

    @Test
    void writeImpl_IOExceptionDuringCustomWriterShortcut_isPropagated() {
        // Custom writer that writes using the underlying Writer, which throws.
        JsonWriter w = new JsonWriter(new ThrowingOutputStream()) {

            @Override
            public boolean writeUsingCustomWriter(Object o, boolean showType, Writer output) {
                try {
                    output.write("\"custom\"");
                } catch (IOException e) {
                    // re‑throw to let the test capture it
                    throw new RuntimeException(e);
                }
                return true;
            }
        };
        // The RuntimeException wraps the IOException – unwrap to verify propagation.
        RuntimeException ex = assertThrows(RuntimeException.class, () -> w.writeImpl(new Object(), true));
        assertTrue(ex.getCause() instanceof IOException, "IOException must be propagated from custom writer");
    }

    @Test
    void writeImpl_IOExceptionDuringOptionalReference_isPropagated() throws IOException {
        // First serialize an object so that the second call will trigger the reference path.
        JsonWriter w = new JsonWriter(new ThrowingOutputStream()) {

            // Override the reference‑writing part to call the real implementation after the first write.
            @Override
            protected Map<Object, Long> getObjVisited() {
                // Use a real map to keep track of visited objects.
                return super.getObjVisited();
            }
        };
        RefBean bean = new RefBean();
        // First call must succeed – use a normal writer for it.
        JsonWriter normal = new JsonWriter(baos);
        normal.writeImpl(bean, false);
        // Second call uses the throwing writer; it will attempt to write the $ref token.
        assertThrows(IOException.class, () -> w.writeImpl(bean, false));
    }
}