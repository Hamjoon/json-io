package com.cedarsoftware.io;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import java.io.ByteArrayInputStream;
import java.io.InputStream;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.stream.Stream;
import java.util.function.Consumer;
import java.util.Map;
import java.util.List;

class JsonIo_toObjects_2_Test {

    /**
     * Simple POJO used for deserialization tests.
     */
    public static class Person {

        public String name;

        public int age;

        // Default constructor required by json‑io
        public Person() {
        }
    }

    private static class PrimitiveWrapperCase {

        final String json;

        final Class<?> target;

        final Object expected;

        PrimitiveWrapperCase(String json, Class<?> target, Object expected) {
            this.json = json;
            this.target = target;
            this.expected = expected;
        }
    }

    private static class InterfaceTargetCase {

        final String json;

        final Class<?> target;

        final Consumer<Object> validator;

        InterfaceTargetCase(String json, Class<?> target, Consumer<Object> validator) {
            this.json = json;
            this.target = target;
            this.validator = validator;
        }
    }

    /**
     * Create a fresh {@link InputStream} from a JSON string.
     */
    private static InputStream stream(String json) {
        return new ByteArrayInputStream(json.getBytes());
    }

    /**
     * Build a {@link ReadOptions} mock with the desired {@code isCloseStream} flag.
     */
//     private static ReadOptions mockReadOptions(boolean closeStream) {
//         // Create a real ReadOptions object (the default constructor initialises
//         // the internal ConverterOptions, etc.).
//         ReadOptions ro = new ReadOptions();
//         // The {@code closeStream} field is private; set it via reflection.
//         try {
//             java.lang.reflect.Field f = ReadOptions.class.getDeclaredField("closeStream");
//             f.setAccessible(true);
//             f.setBoolean(ro, closeStream);
//         } catch (Exception e) {
//             // If reflection fails we re‑throw as a runtime exception – this would
//             // indicate a change in the library internals.
//             throw new RuntimeException("Unable to set closeStream on ReadOptions", e);
//         }
//         return ro;
//     }

    private static Stream<PrimitiveWrapperCase> primitiveWrapperProvider() {
        return Stream.of(new PrimitiveWrapperCase("123", Integer.class, 123), new PrimitiveWrapperCase("true", Boolean.class, true), new PrimitiveWrapperCase("\"hello\"", String.class, "hello"));
    }

    private static Stream<InterfaceTargetCase> interfaceTargetProvider() {
        return Stream.of(new InterfaceTargetCase("{\"key1\":\"value1\",\"key2\":42}", Map.class, obj -> {
            @SuppressWarnings("unchecked")
            Map<String, Object> map = (Map<String, Object>) obj;
            assertEquals(2, map.size());
            assertEquals("value1", map.get("key1"));
            // json‑io uses Long for numbers by default
            assertEquals(42L, map.get("key2"));
        }), new InterfaceTargetCase("[\"a\",\"b\",\"c\"]", List.class, obj -> {
            @SuppressWarnings("unchecked")
            List<String> list = (List<String>) obj;
            assertEquals(3, list.size());
            assertEquals("a", list.get(0));
            assertEquals("b", list.get(1));
            assertEquals("c", list.get(2));
        }));
    }

    @Test
    void toObjects_readsJsonAndCreatesCorrectObject() {
        // GIVEN
        String json = "{\"name\":\"Alice\",\"age\":30}";
        InputStream in = new ByteArrayInputStream(json.getBytes());
        // WHEN
        Person result = JsonIo.toObjects(in, null, Person.class);
        // THEN
        assertNotNull(result, "Resulting object should not be null");
        assertEquals("Alice", result.name, "Name should be deserialized correctly");
        assertEquals(30, result.age, "Age should be deserialized correctly");
    }

    @Test
    void toObjects_nullInputStreamThrowsException() {
        // GIVEN
        InputStream in = null;
        // WHEN / THEN
        IllegalArgumentException thrown = assertThrows(IllegalArgumentException.class, () -> JsonIo.toObjects(in, null, Person.class), "Calling toObjects with a null InputStream should throw IllegalArgumentException");
        assertTrue(thrown.getMessage().contains("InputStream cannot be null"));
    }

    @Test
    void toObjects_normalDeserialization_withCloseStream() {
        // GIVEN
        String json = "{\"name\":\"Alice\",\"age\":30}";
        InputStream in = stream(json);
        ReadOptions readOptions = mockReadOptions(true);
        // WHEN
        Person result = JsonIo.toObjects(in, readOptions, Person.class);
        // THEN
        assertNotNull(result, "Result should not be null");
        assertEquals("Alice", result.name);
        assertEquals(30, result.age);
    }

    @Test
    void toObjects_nullReadOptionsUsesDefaults() {
        // GIVEN
        String json = "{\"name\":\"Bob\",\"age\":25}";
        InputStream in = stream(json);
        // WHEN – pass null for ReadOptions
        Person result = JsonIo.toObjects(in, null, Person.class);
        // THEN
        assertNotNull(result);
        assertEquals("Bob", result.name);
        assertEquals(25, result.age);
    }

    @Test
    void toObjects_nullRootTypeWrappedInJsonIoException() {
        // GIVEN
        String json = "{\"name\":\"Carol\",\"age\":40}";
        InputStream in = stream(json);
        ReadOptions readOptions = mockReadOptions(true);
        // WHEN / THEN
        JsonIoException ex = assertThrows(JsonIoException.class, () -> JsonIo.toObjects(in, readOptions, null), "A null root type must result in a JsonIoException");
        // The cause should be a NullPointerException (or IllegalArgumentException)
        assertNotNull(ex.getCause(), "Exception should have a cause");
        assertTrue(ex.getCause() instanceof NullPointerException || ex.getCause() instanceof IllegalArgumentException, "Cause should be NPE or IAE");
    }

    @Test
    void toObjects_malformedJsonThrowsJsonIoException() {
        // GIVEN – missing closing brace
        String json = "{\"name\":\"Dave\",\"age\":30";
        InputStream in = stream(json);
        ReadOptions readOptions = mockReadOptions(true);
        // WHEN / THEN
        JsonIoException ex = assertThrows(JsonIoException.class, () -> JsonIo.toObjects(in, readOptions, Person.class));
        assertNotNull(ex.getMessage());
    }

    @Test
    void toObjects_emptyInputStreamThrowsJsonIoException() {
        // GIVEN
        InputStream in = stream("");
        ReadOptions readOptions = mockReadOptions(true);
        // WHEN / THEN
        JsonIoException ex = assertThrows(JsonIoException.class, () -> JsonIo.toObjects(in, readOptions, Object.class));
        assertNotNull(ex.getMessage());
    }

    @ParameterizedTest
    @MethodSource("primitiveWrapperProvider")
    void toObjects_primitiveWrapperDeserialization(PrimitiveWrapperCase tc) {
        // GIVEN
        InputStream in = stream(tc.json);
        ReadOptions readOptions = mockReadOptions(true);
        // WHEN
        Object result = JsonIo.toObjects(in, readOptions, tc.target);
        // THEN
        assertEquals(tc.expected, result);
    }

    @ParameterizedTest
    @MethodSource("interfaceTargetProvider")
    void toObjects_interfaceTargetDeserialization(InterfaceTargetCase tc) {
        // GIVEN
        InputStream in = stream(tc.json);
        ReadOptions readOptions = mockReadOptions(true);
        // WHEN
        Object result = JsonIo.toObjects(in, readOptions, tc.target);
        // THEN – validate concrete type and contents
        assertTrue(tc.target.isInstance(result), "Result should be an instance of " + tc.target.getSimpleName());
        tc.validator.accept(result);
    }

    @Test
    void toObjects_closeStreamFalse_StreamRemainsOpen() throws Exception {
        // GIVEN
        String json = "{\"name\":\"Eve\",\"age\":22}";
        ByteArrayInputStream in = new ByteArrayInputStream(json.getBytes());
        ReadOptions readOptions = mockReadOptions(false);
        // WHEN
        Person result = JsonIo.toObjects(in, readOptions, Person.class);
        // THEN – object is correct
        assertNotNull(result);
        assertEquals("Eve", result.name);
        assertEquals(22, result.age);
        // AND – the underlying stream has NOT been closed (available() > 0)
        assertTrue(in.available() > 0, "InputStream should remain open when isCloseStream=false");
    }

    @Test
    void toObjects_invalidRootPrimitiveThrowsJsonIoException() {
        // GIVEN
        String json = "123";
        InputStream in = stream(json);
        ReadOptions readOptions = mockReadOptions(true);
        // WHEN / THEN
        JsonIoException ex = assertThrows(JsonIoException.class, () -> JsonIo.toObjects(in, readOptions, int.class));
        // The cause must be an IllegalArgumentException indicating that a primitive cannot be instantiated
        assertNotNull(ex.getCause());
        assertTrue(ex.getCause() instanceof IllegalArgumentException, "Cause should be IllegalArgumentException for primitive target type");
    }
}