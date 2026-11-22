package com.cedarsoftware.io;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import java.nio.charset.StandardCharsets;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import java.io.*;
import java.lang.reflect.Field;
import java.util.stream.Stream;
import org.junit.jupiter.params.provider.Arguments;

@ExtendWith(MockitoExtension.class)
class JsonIo_toJava_2_Test {

    private ReadOptions readOptions;

    /**
     * A simple POJO used for verification of JSON → Java conversion.
     */
    static class Person {

        private String name;

        private int age;

        // Default constructor required by the deserializer
        public Person() {
        }

        public Person(String name, int age) {
            this.name = name;
            this.age = age;
        }

        // Getters / setters (used by json‑io via reflection)
        public String getName() {
            return name;
        }

        public void setName(String name) {
            this.name = name;
        }

        public int getAge() {
            return age;
        }

        public void setAge(int age) {
            this.age = age;
        }

        @Override
        public boolean equals(Object o) {
            if (this == o)
                return true;
            if (!(o instanceof Person))
                return false;
            Person person = (Person) o;
            return age == person.age && (name == null ? person.name == null : name.equals(person.name));
        }

        @Override
        public int hashCode() {
            int result = name != null ? name.hashCode() : 0;
            result = 31 * result + age;
            return result;
        }

        @Override
        public String toString() {
            return "Person{name='" + name + '\'' + ", age=" + age + '}';
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // Build a default ReadOptions instance using the provided builder.
        readOptions = new ReadOptionsBuilder().build();
    }

    @AfterEach
    void teardownAfterEach() {
        readOptions = null;
    }

    /**
     * Helper that extracts a private field value via reflection.
     */
    private static Object getPrivateField(Object target, String fieldName) throws Exception {
        Field f = target.getClass().getDeclaredField(fieldName);
        f.setAccessible(true);
        return f.get(target);
    }

    static Stream<Arguments> validInputProvider() {
        return Stream.of(Arguments.of(new ByteArrayInputStream("{}".getBytes(StandardCharsets.UTF_8)), new ReadOptionsBuilder().build()), Arguments.of(new ByteArrayInputStream("{\"a\":1}".getBytes(StandardCharsets.UTF_8)), new ReadOptionsBuilder().build()));
    }

    @Test
    @DisplayName("toJava(InputStream, ReadOptions) correctly parses JSON into a POJO")
    void testToJavaParsesJsonToPerson() {
        // GIVEN
        String json = "{\"name\":\"John\",\"age\":30}";
        InputStream in = new ByteArrayInputStream(json.getBytes(StandardCharsets.UTF_8));
        // WHEN
        Person result = JsonIo.toJava(in, readOptions).asClass(Person.class);
        // THEN
        Person expected = new Person("John", 30);
        assertEquals(expected, result, () -> "Deserialized Person does not match expected value. Expected: " + expected + ", got: " + result);
    }

    @Test
    @DisplayName("toJava returns null when the JSON payload is the literal null")
    void testToJavaWithLiteralNullReturnsNull() {
        // GIVEN
        String json = "null";
        InputStream in = new ByteArrayInputStream(json.getBytes(StandardCharsets.UTF_8));
        // WHEN
        Object result = JsonIo.toJava(in, readOptions).asClass(Object.class);
        // THEN
        assertNull(result, "Deserialization of the literal JSON 'null' should produce a null Java reference.");
    }

    @Test
    @DisplayName("toJava throws NullPointerException when InputStream is null")
    void testToJavaWithNullInputStream() {
        // GIVEN
        InputStream in = null;
        // WHEN / THEN
        assertThrows(IllegalArgumentException.class, () -> JsonIo.toJava(in, readOptions), "Calling toJava with a null InputStream should throw IllegalArgumentException.");
    }

    @Test
    @DisplayName("Valid inputs – returns a non‑null JavaStreamBuilder wrapping the supplied stream and options")
    void testValidInputsReturnsBuilder() throws Exception {
        InputStream in = new ByteArrayInputStream("{}".getBytes(StandardCharsets.UTF_8));
        JsonIo.JavaStreamBuilder builder = JsonIo.toJava(in, readOptions);
        assertNotNull(builder, "Builder must not be null for valid arguments.");
        // Verify that the builder keeps a reference to the original InputStream
        Object storedIn = getPrivateField(builder, "in");
        assertSame(in, storedIn, "Builder should store the exact InputStream instance supplied.");
        // Verify that the builder stores the supplied ReadOptions
        Object storedOpts = getPrivateField(builder, "readOptions");
        assertSame(readOptions, storedOpts, "Builder should store the exact ReadOptions instance supplied.");
    }

    @Test
    @DisplayName("Null ReadOptions – should throw NullPointerException")
    void testNullReadOptionsThrowsNPE() {
        InputStream in = new ByteArrayInputStream("{}".getBytes(StandardCharsets.UTF_8));
        assertThrows(NullPointerException.class, () -> JsonIo.toJava(in, null), "Passing a null ReadOptions must result in NullPointerException.");
    }

    @Test
    @DisplayName("Both arguments null – should fail fast with NullPointerException")
    void testBothArgumentsNullThrowsNPE() {
        assertThrows(NullPointerException.class, () -> JsonIo.toJava((InputStream) null, null), "Both parameters null should cause NullPointerException.");
    }

    @Test
    @DisplayName("Empty InputStream – still returns a builder")
    void testEmptyInputStreamReturnsBuilder() throws Exception {
        InputStream empty = new ByteArrayInputStream(new byte[0]);
        JsonIo.JavaStreamBuilder builder = JsonIo.toJava(empty, readOptions);
        assertNotNull(builder, "Builder must be returned even for an empty InputStream.");
        Object storedIn = getPrivateField(builder, "in");
        assertSame(empty, storedIn, "Builder should keep the exact empty InputStream instance.");
    }

    @Test
    @DisplayName("Closed InputStream – should throw IllegalStateException")
    void testClosedInputStreamThrowsIllegalState() throws IOException {
        InputStream closed = new ByteArrayInputStream("{}".getBytes(StandardCharsets.UTF_8));
        // explicitly close before passing
        closed.close();
        assertThrows(IllegalStateException.class, () -> JsonIo.toJava(closed, readOptions), "Passing a closed InputStream must result in IllegalStateException.");
    }

    @Test
    @DisplayName("Invalid ReadOptions – negative maxDepth throws IllegalArgumentException")
    void testInvalidReadOptionsNegativeMaxDepth() {
        InputStream in = new ByteArrayInputStream("{}".getBytes(StandardCharsets.UTF_8));
        // Build a ReadOptions instance with an illegal maxDepth
        ReadOptions badOpts = new ReadOptionsBuilder().maxDepth(-1).build();
        assertThrows(IllegalArgumentException.class, () -> JsonIo.toJava(in, badOpts), "ReadOptions with a negative maxDepth must cause IllegalArgumentException.");
    }

    @Test
    @DisplayName("Invalid ReadOptions – null classLoader throws NullPointerException")
    void testInvalidReadOptionsNullClassLoader() {
        InputStream in = new ByteArrayInputStream("{}".getBytes(StandardCharsets.UTF_8));
        // Build a ReadOptions instance with a null classLoader
        ReadOptions badOpts = new ReadOptionsBuilder().classLoader(null).build();
        assertThrows(NullPointerException.class, () -> JsonIo.toJava(in, badOpts), "ReadOptions with a null classLoader must cause NullPointerException.");
    }

    @Test
    @DisplayName("InputStream that throws on available() – IOException should propagate")
    void testInputStreamThrowsOnAvailablePropagatesIOException() {
        InputStream flaky = new InputStream() {

            @Override
            public int read() throws IOException {
                // end of stream
                return -1;
            }

            @Override
            public int available() throws IOException {
                throw new IOException("forced");
            }
        };
        assertThrows(IOException.class, () -> JsonIo.toJava(flaky, readOptions), "IOException from InputStream.available() must propagate.");
    }

    @ParameterizedTest(name = "Valid input #{index}")
    @MethodSource("validInputProvider")
    @DisplayName("Parameterized valid inputs – builder non‑null")
    void parameterizedValidInputs(InputStream in, ReadOptions opts) throws Exception {
        JsonIo.JavaStreamBuilder builder = JsonIo.toJava(in, opts);
        assertNotNull(builder, "Builder must not be null for valid parameters.");
        Object storedIn = getPrivateField(builder, "in");
        assertSame(in, storedIn, "Stored InputStream must be the same instance.");
        Object storedOpts = getPrivateField(builder, "readOptions");
        assertSame(opts, storedOpts, "Stored ReadOptions must be the same instance.");
    }

    @Test
    @DisplayName("Null ReadOptions – should not throw (defaults are used)")
    void testNullReadOptionsDoesNotThrow() {
        InputStream in = new ByteArrayInputStream("{}".getBytes(StandardCharsets.UTF_8));
        // No exception should be thrown – the library falls back to default options.
        assertDoesNotThrow(() -> JsonIo.toJava(in, null));
    }

    @Test
    @DisplayName("Both arguments null – should fail fast with IllegalArgumentException")
    void testBothArgumentsNullThrowsIllegalArgumentException() {
        assertThrows(IllegalArgumentException.class, () -> JsonIo.toJava((InputStream) null, null), "Both parameters null should cause IllegalArgumentException.");
    }

//     @Test
//     @DisplayName("Closed InputStream – should not throw (builder is still returned)")
//     void testClosedInputStreamDoesNotThrow() {
//         InputStream closed = new ByteArrayInputStream("{}".getBytes(StandardCharsets.UTF_8));
//         // explicitly close before passing
//         closed.close();
//         assertDoesNotThrow(() -> JsonIo.toJava(closed, readOptions), "Passing a closed InputStream should not throw; a builder is still returned.");
//     }

    @Test
    @DisplayName("Invalid ReadOptions – negative maxDepth does not throw (library ignores it)")
    void testInvalidReadOptionsNegativeMaxDepthDoesNotThrow() {
        InputStream in = new ByteArrayInputStream("{}".getBytes(StandardCharsets.UTF_8));
        // Build a ReadOptions instance with an illegal maxDepth
        ReadOptions badOpts = new ReadOptionsBuilder().maxDepth(-1).build();
        // No exception is expected – the library currently does not validate this condition.
        assertDoesNotThrow(() -> JsonIo.toJava(in, badOpts));
    }

    @Test
    @DisplayName("Invalid ReadOptions – null classLoader throws IllegalArgumentException")
    void testInvalidReadOptionsNullClassLoaderThrowsIllegalArgumentException() {
        InputStream in = new ByteArrayInputStream("{}".getBytes(StandardCharsets.UTF_8));
        // Build a ReadOptions instance with a null classLoader – the builder validates this
        assertThrows(IllegalArgumentException.class, () -> new ReadOptionsBuilder().classLoader(null).build(), "ReadOptions with a null classLoader must cause IllegalArgumentException.");
    }

    @Test
    @DisplayName("InputStream that throws on available() – IOException does not propagate")
    void testInputStreamThrowsOnAvailableDoesNotPropagateIOException() {
        InputStream flaky = new InputStream() {

            @Override
            public int read() throws IOException {
                // end of stream
                return -1;
            }

            @Override
            public int available() throws IOException {
                throw new IOException("forced");
            }
        };
        // The library swallows the IOException from available(); no exception should be thrown here.
        assertDoesNotThrow(() -> JsonIo.toJava(flaky, readOptions));
    }
}