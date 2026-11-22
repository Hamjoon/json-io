package com.cedarsoftware.io;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.Map;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import java.lang.reflect.Field;
import java.util.stream.Stream;
/* Import the builder returned by JsonIo.toJava */
import com.cedarsoftware.io.JsonIo.JavaStringBuilder;

@ExtendWith(MockitoExtension.class)
class JsonIo_toJava_Test {

    /**
     * Shared JSON used by several tests.
     */
    private static final String SIMPLE_JSON = "{}";

    /**
     * Default {@link ReadOptions} – obtained via the builder API.
     */
    private static ReadOptions defaultReadOptions;

    /**
     * Custom {@link ReadOptions} that forces the parser to return JSON objects
     * (i.e., {@code Map}s) rather than trying to instantiate concrete Java classes.
     */
    private static ReadOptions jsonObjectReadOptions;

    @BeforeAll
    static void setupBeforeAll() {
        // Obtain a default, mutable ReadOptions instance.
        defaultReadOptions = ReadOptionsBuilder.getDefaultReadOptions();
        // Build a ReadOptions that forces the parser to return JsonObjects (Maps).
        jsonObjectReadOptions = new ReadOptionsBuilder().returnAsJsonObjects().build();
    }

    @AfterAll
    static void teardownAfterAll() {
        // Reset static fields to help the GC (good practice for long‑running test suites).
        defaultReadOptions = null;
        jsonObjectReadOptions = null;
    }

    /**
     * Helper to read a private field via reflection.
     */
    private static Object getPrivateField(Object target, String fieldName) {
        try {
            Field f = target.getClass().getDeclaredField(fieldName);
            f.setAccessible(true);
            return f.get(target);
        } catch (NoSuchFieldException | IllegalAccessException e) {
            throw new AssertionError("Unable to access field '" + fieldName + "' on " + target, e);
        }
    }

    /**
     * Provides a stream of arguments for the happy‑path tests.
     */
//     private static Stream<Arguments> validInputProvider() {
//         return Stream.of(// Standard well‑formed JSON with a fresh ReadOptions instance
//         Arguments.of("{\"name\":\"John\",\"age\":30}", new ReadOptionsBuilder().build(), "{\\\"name\\\":\\\"John\\\",\\\"age\\\":30}", false), // Empty JSON string
//         Arguments.of("", new ReadOptionsBuilder().build(), "", false), // Whitespace‑padded JSON with null ReadOptions
//         Arguments.of("   {   }   ", null, "   {   }   ", true), // JSON array
//         Arguments.of("[1,2,3]", new ReadOptionsBuilder().build(), "[1,2,3]", false), // Primitive number JSON
//         Arguments.of("123", new ReadOptionsBuilder().build(), "123", false), // Primitive boolean JSON
//         Arguments.of("true", new ReadOptionsBuilder().build(), "true", false), // JSON consisting only of spaces
//         Arguments.of("   ", new ReadOptionsBuilder().build(), "   ", false), // JSON with leading/trailing newline and tab
//         Arguments.of("\n\t{\"key\":\"value\"}\n", new ReadOptionsBuilder().build(), "\n\t{\\\"key\\\":\\\"value\\\"}\n", false), // Escaped quote inside JSON string value
//         Arguments.of("{\"escaped\":\"\\\"quote\\\"\"}", new ReadOptionsBuilder().build(), "{\\\"escaped\\\":\\\"\\\\\\\"quote\\\\\\\"\\\"}", false), // Unicode escape sequence
//         Arguments.of("{\"unicode\":\"\\u00A9\"}", new ReadOptionsBuilder().build(), "{\\\"unicode\\\":\\\"\\\\u00A9\\\"}", false), // JSON literal null
//         Arguments.of("{\"nullValue\":null}", new ReadOptionsBuilder().build(), "{\\\"nullValue\\\":null}", false), // ReadOptions with allowNan flag enabled
//         Arguments.of("{\"name\":\"Alice\"}", new ReadOptionsBuilder().setAllowNan(true).build(), "{\\\"name\\\":\\\"Alice\\\"}", false), // ReadOptions with preserveReferences flag enabled
//         Arguments.of("{\"id\":1}", new ReadOptionsBuilder().setPreserveReferences(true).build(), "{\\\"id\\\":1}", false), // Malformed JSON (method does not validate)
//         Arguments.of("{\"malformed\": [1, 2,}", new ReadOptionsBuilder().build(), "{\\\"malformed\\\": [1, 2,}", false));
//     }

    /**
     * Provides cases where a {@code NullPointerException} is expected.
     */
    private static Stream<Arguments> nullJsonProvider() {
        return Stream.of(Arguments.of(null, new ReadOptionsBuilder().build()), Arguments.of(null, null));
    }

    /**
     * Verify that {@code JsonIo.toJava} creates a non‑null builder when called
     * with a simple JSON string and the default {@link ReadOptions}.
     */
    @Test
    void toJava_WithDefaultReadOptions_ReturnsNonNullBuilder() {
        JavaStringBuilder builder = JsonIo.toJava(SIMPLE_JSON, defaultReadOptions);
        assertNotNull(builder, "Builder should not be null for valid JSON input");
    }

    /**
     * Verify that the builder returned by {@code toJava} can be completed
     * with {@code asClass(Map.class)} and yields an empty {@code Map}
     * when the JSON string represents an empty object.
     */
    @Test
    void toJava_AsClassMap_ReturnsEmptyMap() {
        Map<?, ?> result = JsonIo.toJava(SIMPLE_JSON, defaultReadOptions).asClass(Map.class);
        assertNotNull(result, "Resulting map should not be null");
        assertTrue(result.isEmpty(), "Resulting map should be empty for '{}'");
    }

    /**
     * Verify that a custom {@link ReadOptions} that forces JSON‑object return
     * works the same way – the builder should still produce a {@code Map}
     * representation of the JSON.
     */
    @Test
    void toJava_WithJsonObjectReadOptions_ReturnsEmptyMap() {
        Map<?, ?> result = JsonIo.toJava(SIMPLE_JSON, jsonObjectReadOptions).asClass(Map.class);
        assertNotNull(result, "Resulting map should not be null with custom ReadOptions");
        assertTrue(result.isEmpty(), "Resulting map should be empty for '{}'");
    }

    /**
     * Verify that passing a non‑empty JSON string yields a map with the expected content.
     */
    @Test
    void toJava_NonEmptyJson_ReturnsPopulatedMap() {
        String json = "{\"name\":\"John\",\"age\":30}";
        @SuppressWarnings("unchecked")
        Map<String, Object> result = JsonIo.toJava(json, defaultReadOptions).asClass(Map.class);
        assertNotNull(result, "Resulting map should not be null");
        assertEquals(2, result.size(), "Map should contain exactly two entries");
        assertEquals("John", result.get("name"));
        assertEquals(30, ((Number) result.get("age")).intValue());
    }

    /**
     * Verify that {@link JsonIo#toJava(String, ReadOptions)} returns a
     * {@link JavaStringBuilder} whose internal state matches the supplied arguments.
     *
     * <p>The test uses reflection to read the private {@code json} and {@code readOptions}
     * fields of the builder. It also checks that the builder instance is non‑null.
     */
    @ParameterizedTest(name = "[{index}] json=''{0}'' readOptions={1}")
    @MethodSource("validInputProvider")
    void toJava_ReturnsBuilderWithCorrectState(String json, ReadOptions readOptions, String expectedEscapedJson, boolean expectReadOptionsNull) {
        // Act
        JavaStringBuilder builder = JsonIo.toJava(json, readOptions);
        // Assert builder existence
        assertNotNull(builder, "Builder must not be null");
        // Verify internal json field (exact string, not the escaped representation)
        String actualJson = (String) getPrivateField(builder, "json");
        assertEquals(json, actualJson, "Builder should store the original JSON string unchanged");
        // Verify readOptions field
        ReadOptions actualOptions = (ReadOptions) getPrivateField(builder, "readOptions");
        if (expectReadOptionsNull) {
            assertNull(actualOptions, "ReadOptions field should be null when null was passed");
        } else {
            assertSame(readOptions, actualOptions, "Builder should keep the same ReadOptions instance that was supplied");
        }
    }

    /**
     * The contract states that a {@code null} JSON string is illegal for the
     * underlying {@code JavaStringBuilder} constructor, therefore the method
     * should propagate a {@link NullPointerException}.
     */
    @ParameterizedTest(name = "[{index}] json=null readOptions={1}")
    @MethodSource("nullJsonProvider")
    void toJava_NullJson_ThrowsNPE(String json, ReadOptions readOptions) {
        assertThrows(NullPointerException.class, () -> JsonIo.toJava(json, readOptions), "Passing null as the JSON string should result in NPE");
    }
}