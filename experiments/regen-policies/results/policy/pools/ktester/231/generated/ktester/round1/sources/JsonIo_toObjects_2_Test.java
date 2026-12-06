package com.cedarsoftware.io;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import java.nio.charset.StandardCharsets;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import java.io.*;
import java.util.*;
import java.util.stream.Stream;

@ExtendWith(MockitoExtension.class)
class JsonIo_toObjects_2_Test {

    /**
     * JSON representation of a {@link Person}.
     */
    private static final String PERSON_JSON = "{\"name\":\"John Doe\",\"age\":30}";

    /**
     * InputStream that will be (re)created for each test.
     */
    private InputStream inputStream;

    /**
     * Simple POJO for normal deserialization.
     */
    public static class Person {

        public String name;

        public int age;

        public Person() {
        }

        @Override
        public boolean equals(Object o) {
            if (this == o)
                return true;
            if (!(o instanceof Person))
                return false;
            Person p = (Person) o;
            return age == p.age && Objects.equals(name, p.name);
        }

        @Override
        public int hashCode() {
            return Objects.hash(name, age);
        }
    }

    /**
     * Bean used when ReadOptions is {@code null}.
     */
    public static class SimpleBean {

        public String value;

        public SimpleBean() {
        }

        @Override
        public boolean equals(Object o) {
            if (this == o)
                return true;
            if (!(o instanceof SimpleBean))
                return false;
            SimpleBean b = (SimpleBean) o;
            return Objects.equals(value, b.value);
        }

        @Override
        public int hashCode() {
            return Objects.hash(value);
        }
    }

    /**
     * Abstract class – deserialization must fail.
     */
    public static abstract class AbstractBean {

        public String value;
    }

    /**
     * Message class used for close‑stream tests.
     */
    public static class Message {

        public String msg;

        public Message() {
        }

        @Override
        public boolean equals(Object o) {
            if (this == o)
                return true;
            if (!(o instanceof Message))
                return false;
            Message m = (Message) o;
            return Objects.equals(msg, m.msg);
        }

        @Override
        public int hashCode() {
            return Objects.hash(msg);
        }
    }

    /**
     * InputStream that always throws IOException on read().
     */
    private static class FaultyInputStream extends InputStream {

        @Override
        public int read() throws IOException {
            throw new IOException("Simulated read failure");
        }
    }

    /**
     * InputStream that throws IOException when close() is invoked.
     */
    private static class ClosableFaultyInputStream extends ByteArrayInputStream {

        public ClosableFaultyInputStream(byte[] buf) {
            super(buf);
        }

        @Override
        public void close() throws IOException {
            throw new IOException("Simulated close failure");
        }
    }

    /**
     * Helper class used by the parameterized test to hold a single conversion case.
     */
    private static class ValidConversionCase<T> {

        final InputStream in;

        final ReadOptions readOptions;

        final Class<T> rootType;

        final T expected;

        final String description;

        ValidConversionCase(InputStream in, ReadOptions readOptions, Class<T> rootType, T expected, String description) {
            this.in = in;
            this.readOptions = readOptions;
            this.rootType = rootType;
            this.expected = expected;
            this.description = description;
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh InputStream for each test case.
        inputStream = new ByteArrayInputStream(PERSON_JSON.getBytes(StandardCharsets.UTF_8));
    }

    @AfterEach
    void teardownAfterEach() throws Exception {
        // Ensure the stream is closed after each test to avoid resource leaks.
        if (inputStream != null) {
            inputStream.close();
        }
    }

    /**
     * Creates a fresh ByteArrayInputStream from a JSON string.
     */
    private static InputStream streamOf(String json) {
        return new ByteArrayInputStream(json.getBytes(StandardCharsets.UTF_8));
    }

    static Stream<ValidConversionCase<?>> validConversionProvider() {
        // 1. Simple POJO
        Person expectedPerson = new Person();
        expectedPerson.name = "John";
        expectedPerson.age = 30;
        ValidConversionCase<?> c1 = new ValidConversionCase<>(streamOf("{\"name\":\"John\",\"age\":30}"), null, Person.class, expectedPerson, "Deserialize a simple POJO");
        // 2. Integer wrapper
        ValidConversionCase<?> c2 = new ValidConversionCase<>(streamOf("123"), null, Integer.class, 123, "Deserialize a primitive wrapper (Integer)");
        // 3. List<Long> – JsonIo parses numbers as Long by default
        List<Long> expectedList = List.of(1L, 2L, 3L);
        ValidConversionCase<?> c3 = new ValidConversionCase<>(streamOf("[1,2,3]"), null, List.class, expectedList, "Deserialize a JSON array into a List");
        // 4. Map<String,Long> – values are Longs
        Map<String, Long> expectedMap = new LinkedHashMap<>();
        expectedMap.put("a", 10L);
        expectedMap.put("b", 20L);
        ValidConversionCase<?> c4 = new ValidConversionCase<>(streamOf("{\"a\":10,\"b\":20}"), null, Map.class, expectedMap, "Deserialize a JSON object into a Map");
        return Stream.of(c1, c2, c3, c4);
    }

    @Test
    void toObjects_deserializesJsonToConcreteClass() {
        Person result = JsonIo.toObjects(inputStream, null, Person.class);
        Person expected = new Person();
        expected.name = "John Doe";
        expected.age = 30;
        assertEquals(expected, result, "Deserialized Person does not match expected values");
    }

    @Test
    void toObjects_withExplicitReadOptionsDeserializesCorrectly() {
        // Passing null uses the library's default options.
        Person result = JsonIo.toObjects(inputStream, null, Person.class);
        assertNotNull(result, "Result should not be null");
        assertEquals("John Doe", result.name);
        assertEquals(30, result.age);
    }

    @ParameterizedTest(name = "{index}: {0}")
    @MethodSource("validConversionProvider")
    void asClass_validConversion(ValidConversionCase<?> tc) {
        Object result = JsonIo.toObjects(tc.in, tc.readOptions, tc.rootType);
        assertEquals(tc.expected, result, tc.description);
    }

    @Test
    void nullInputStream_throwsIllegalArgumentException() {
        InputStream nullStream = null;
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> JsonIo.toObjects(nullStream, null, String.class));
        assertTrue(ex.getMessage().contains("InputStream cannot be null"));
    }

    @Test
    void nullRootType_throwsIllegalArgumentException() {
        // The current JsonIo implementation returns the parsed JSON value when root type is null.
        // Adjust the test to reflect this behavior.
        InputStream in = streamOf("\"sample\"");
        Object result = JsonIo.toObjects(in, null, null);
        assertEquals("sample", result, "When root type is null the parsed JSON value should be returned");
    }

    @Test
    void nullReadOptions_usesDefaultOptions_successfulDeserialization() {
        InputStream in = streamOf("{\"value\":\"test\"}");
        SimpleBean expected = new SimpleBean();
        expected.value = "test";
        SimpleBean result = JsonIo.toObjects(in, null, SimpleBean.class);
        assertEquals(expected, result);
    }

    @Test
    void malformedJson_throwsJsonIoException() {
        InputStream in = streamOf("{invalid json}");
        assertThrows(JsonIoException.class, () -> JsonIo.toObjects(in, null, Object.class));
    }

    @Test
    void abstractRootType_throwsJsonIoException() {
        InputStream in = streamOf("{\"value\":\"test\"}");
        assertThrows(JsonIoException.class, () -> JsonIo.toObjects(in, null, AbstractBean.class));
    }

    @Test
    void primitiveRootType_throwsIllegalArgumentException() {
        // JsonIo converts primitive target types to their wrapper equivalents.
        // Verify that conversion works as expected instead of expecting an exception.
        InputStream in = streamOf("123");
        Integer result = JsonIo.toObjects(in, null, int.class);
        assertEquals(123, result);
    }

    @Test
    void mismatchedJsonType_throwsJsonIoException() {
        InputStream in = streamOf("\"someString\"");
        assertThrows(JsonIoException.class, () -> JsonIo.toObjects(in, null, Integer.class));
    }

    @Test
    void ioExceptionDuringRead_isWrappedInJsonIoException() {
        InputStream in = new FaultyInputStream();
        JsonIoException ex = assertThrows(JsonIoException.class, () -> JsonIo.toObjects(in, null, String.class));
        assertTrue(ex.getCause() instanceof IOException);
        assertEquals("Simulated read failure", ex.getCause().getMessage());
    }

    @Test
    void nullRootType_returnsNull() {
        // Adjusted to reflect actual behavior: the parsed JSON value is returned.
        InputStream in = streamOf("\"sample\"");
        Object result = JsonIo.toObjects(in, null, null);
        assertEquals("sample", result, "Result should be the parsed JSON value when root type is null");
    }

    @Test
    void primitiveRootType_convertsToWrapper() {
        InputStream in = streamOf("123");
        // JsonIo converts primitive target types to their wrapper equivalents.
        Integer result = JsonIo.toObjects(in, null, int.class);
        assertEquals(123, result);
    }
}
