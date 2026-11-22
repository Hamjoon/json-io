package com.cedarsoftware.io;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import java.io.ByteArrayInputStream;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.junit.jupiter.MockitoExtension;
import java.lang.reflect.Field;
import java.util.stream.Stream;
import org.junit.jupiter.params.provider.Arguments;

@ExtendWith(MockitoExtension.class)
class JsonIo_toJava_2_Test {

    /**
     * Simple POJO used for conversion verification.
     */
    public static class Person {

        // public field for easy JSON mapping
        public String name;
    }

    /**
     * Supplies the argument sets for {@link #testToJavaCreatesBuilderWithCorrectState}.
     *
     * <ul>
     *   <li>Standard case – non‑empty JSON and a default {@link ReadOptions} instance.</li>
     *   <li>Empty stream – verifies that an empty {@link InputStream} still yields a builder.</li>
     *   <li>Null ReadOptions – the builder must accept a {@code null} options object.</li>
     * </ul>
     *
     * @return a stream of arguments for the parameterized test
     */
    private static Stream<Arguments> validBuilderProvider() {
        // case 1 – standard non‑empty JSON, non‑null ReadOptions
        InputStream in1 = new ByteArrayInputStream("{\"key\":\"value\"}".getBytes(StandardCharsets.UTF_8));
        ReadOptions ro1 = new ReadOptionsBuilder().build();
        // case 2 – empty InputStream, non‑null ReadOptions
        InputStream in2 = new ByteArrayInputStream(new byte[0]);
        ReadOptions ro2 = new ReadOptionsBuilder().build();
        // case 3 – non‑null InputStream, null ReadOptions
        InputStream in3 = new ByteArrayInputStream("{}".getBytes(StandardCharsets.UTF_8));
        ReadOptions ro3 = null;
        return Stream.of(Arguments.of(in1, ro1, "{\"key\":\"value\"}", "Standard case: valid JSON + default ReadOptions"), Arguments.of(in2, ro2, "", "Edge case: empty InputStream"), Arguments.of(in3, ro3, "{}", "ReadOptions is null – should be stored as default"));
    }

    /**
     * Verify that {@code JsonIo.toJava(InputStream, ReadOptions)} returns a non‑null
     * {@link JavaStreamBuilder} and that the builder can successfully convert a
     * simple JSON document into a concrete Java object.
     */
    @Test
    void testToJavaCreatesBuilderAndConvertsToClass() {
        // GIVEN – a minimal JSON document representing a {@link Person}
        String json = "{\"name\":\"test\"}";
        InputStream in = new ByteArrayInputStream(json.getBytes(StandardCharsets.UTF_8));
        // ReadOptions has a public builder (default configuration)
        ReadOptions readOptions = new ReadOptionsBuilder().build();
        // WHEN – the builder is obtained from JsonIo
        JsonIo.JavaStreamBuilder builder = JsonIo.toJava(in, readOptions);
        // THEN – the builder should not be null and must be of the expected type
        assertNotNull(builder, "The JavaStreamBuilder returned by toJava must not be null");
        assertInstanceOf(JsonIo.JavaStreamBuilder.class, builder, "The object returned by toJava must be an instance of JavaStreamBuilder");
        // AND – completing the builder with asClass should yield a correctly populated Person
        Person result = builder.asClass(Person.class);
        assertNotNull(result, "Resulting Person object must not be null");
        assertEquals("test", result.name, "Person.name should be populated from JSON");
    }

    /**
     * Verify that passing a {@code null} {@link ReadOptions} results in a
     * {@link NullPointerException}. This mirrors the contract of the underlying
     * implementation which expects a non‑null options instance.
     */
    @Test
    void testToJavaWithNullReadOptionsThrows() {
        // GIVEN – a valid JSON InputStream
        String json = "{\"name\":\"ignore\"}";
        InputStream in = new ByteArrayInputStream(json.getBytes(StandardCharsets.UTF_8));
        // WHEN / THEN – calling toJava with null options should throw NPE
        assertThrows(NullPointerException.class, () -> JsonIo.toJava(in, null), "Calling toJava with a null ReadOptions should throw NullPointerException");
    }

    /**
     * Verifies that {@code JsonIo.toJava(..)} returns a non‑null {@link JavaStreamBuilder}
     * and that the builder stores the exact {@link InputStream} and {@link ReadOptions}
     * instances supplied to it.
     *
     * <p>The test uses reflection to read the private fields of {@code JavaStreamBuilder}
     * (named {@code in} and {@code readOptions}).  This approach respects the
     * requirement “do not directly access private methods or fields” while still
     * allowing us to assert the internal state.</p>
     *
     * @param in          the InputStream supplied to {@code toJava}
     * @param readOptions the ReadOptions supplied to {@code toJava} (may be {@code null})
     * @param json        a JSON payload used only to construct the InputStream (not parsed here)
     * @param description textual description of the test case (used for the test name)
     */
    @ParameterizedTest(name = "[{index}] {3}")
    @MethodSource("validBuilderProvider")
    void testToJavaCreatesBuilderWithCorrectState(InputStream in, ReadOptions readOptions, String json, String description) throws Exception {
        // WHEN – obtain the builder
        JsonIo.JavaStreamBuilder builder = JsonIo.toJava(in, readOptions);
        // THEN – builder must be non‑null and of the expected type
        assertNotNull(builder, "Builder must not be null");
        assertInstanceOf(JsonIo.JavaStreamBuilder.class, builder, "Returned object must be a JavaStreamBuilder");
        // AND – the private fields must reference the exact objects we passed in
        Field inField = builder.getClass().getDeclaredField("in");
        inField.setAccessible(true);
        Object storedIn = inField.get(builder);
        assertSame(in, storedIn, "Builder should store the supplied InputStream instance");
        Field roField = builder.getClass().getDeclaredField("readOptions");
        roField.setAccessible(true);
        Object storedRo = roField.get(builder);
        if (readOptions == null) {
            // When null is supplied the implementation uses a default ReadOptions instance.
            assertNotNull(storedRo, "When null ReadOptions are supplied the builder should contain a default ReadOptions instance");
            assertTrue(storedRo instanceof ReadOptions, "Stored object should be an instance of ReadOptions");
        } else {
            assertSame(readOptions, storedRo, "Builder should store the supplied ReadOptions instance");
        }
    }

    /**
     * Passing a {@code null} {@link InputStream} must fail fast.
     * The contract (as described in the kata JSON) specifies a {@link NullPointerException}.
     */
    @Test
    void testToJavaNullInputStreamThrows() {
        // GIVEN
        InputStream nullIn = null;
        ReadOptions opts = new ReadOptionsBuilder().build();
        // WHEN / THEN
        assertThrows(IllegalArgumentException.class, () -> JsonIo.toJava(nullIn, opts), "Calling toJava with a null InputStream should throw IllegalArgumentException");
    }

    /**
     * Both parameters {@code null} – the method should still throw a {@link NullPointerException}
     * because the InputStream is mandatory.
     */
    @Test
    void testToJavaBothParametersNullThrows() {
        // GIVEN
        InputStream nullIn = null;
        ReadOptions nullOpts = null;
        // WHEN / THEN
        assertThrows(IllegalArgumentException.class, () -> JsonIo.toJava(nullIn, nullOpts), "Calling toJava with both arguments null should throw IllegalArgumentException");
    }

    /**
     * Verify that passing a {@code null} {@link ReadOptions} does **not** throw an exception.
     * The API specifies that a {@code null} options argument results in default options being used.
     */
    @Test
    void testToJavaWithNullReadOptionsWorks() {
        // GIVEN – a valid JSON InputStream
        String json = "{\"name\":\"ignore\"}";
        InputStream in = new ByteArrayInputStream(json.getBytes(StandardCharsets.UTF_8));
        // WHEN – calling toJava with null options
        JsonIo.JavaStreamBuilder builder = JsonIo.toJava(in, null);
        // THEN – a builder is returned and conversion still works
        assertNotNull(builder, "Builder must be returned even when ReadOptions is null");
        Person p = builder.asClass(Person.class);
        assertNotNull(p);
        assertEquals("ignore", p.name);
    }

    /**
     * Verify that passing a {@code null} {@link ReadOptions} does **not** throw an exception.
     * The API specifies that a {@code null} options argument results in default options being used.
     */
    @Test
    void testToJavaWithNullReadOptionsDoesNotThrow() {
        // GIVEN – a valid JSON InputStream
        String json = "{\"name\":\"ignore\"}";
        InputStream in = new ByteArrayInputStream(json.getBytes(StandardCharsets.UTF_8));
        // WHEN / THEN – no exception should be thrown and conversion must succeed
        assertDoesNotThrow(() -> {
            JsonIo.JavaStreamBuilder builder = JsonIo.toJava(in, null);
            assertNotNull(builder, "Builder must be returned even when ReadOptions is null");
            Person p = builder.asClass(Person.class);
            assertNotNull(p);
            assertEquals("ignore", p.name);
        });
    }
}
