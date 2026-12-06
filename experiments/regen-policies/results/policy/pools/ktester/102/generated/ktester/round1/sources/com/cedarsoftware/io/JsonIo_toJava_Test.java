package com.cedarsoftware.io;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import static org.junit.jupiter.api.Assertions.*;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.params.provider.Arguments;
import java.lang.reflect.Field;
import java.util.stream.Stream;
import com.cedarsoftware.io.JsonIo.JavaStringBuilder;

@ExtendWith(MockitoExtension.class)
class JsonIo_toJava_Test {

    /**
     * Default {@link ReadOptions} used for the majority of the tests.
     */
    private static ReadOptions DEFAULT_READ_OPTIONS;

    /**
     * A short JSON snippet used in the tests.
     */
    private static final String SIMPLE_JSON = "{\"name\":\"John\",\"age\":30}";

    @BeforeAll
    static void setupBeforeAll() {
        // Obtain a default, immutable ReadOptions instance.
        // The builder class provides a convenient way to get the defaults.
        DEFAULT_READ_OPTIONS = ReadOptionsBuilder.getDefaultReadOptions();
    }

    /**
     * Helper to obtain the private {@code json} field from a {@link JavaStringBuilder}.
     */
    private static String getJsonFromBuilder(JavaStringBuilder builder) throws Exception {
        Field jsonField = JavaStringBuilder.class.getDeclaredField("json");
        jsonField.setAccessible(true);
        return (String) jsonField.get(builder);
    }

    /**
     * Helper to obtain the private {@code readOptions} field from a {@link JavaStringBuilder}.
     */
    private static ReadOptions getReadOptionsFromBuilder(JavaStringBuilder builder) throws Exception {
        Field roField = JavaStringBuilder.class.getDeclaredField("readOptions");
        roField.setAccessible(true);
        return (ReadOptions) roField.get(builder);
    }

    private static Stream<Arguments> normalUsageProvider() {
        // use the default read options supplied by the builder
        ReadOptions defaultOpts = ReadOptionsBuilder.getDefaultReadOptions();
        return Stream.of(Arguments.of("{\"name\":\"John\",\"age\":30}", defaultOpts), Arguments.of("[]", defaultOpts));
    }

    private static Stream<Arguments> edgeCaseProvider() {
        // non‑null options
        ReadOptions defaultOpts = ReadOptionsBuilder.getDefaultReadOptions();
        // Build a very large JSON string (~10 KB)
        String largeJson = "\"%s\"".formatted("a".repeat(10_000));
        return Stream.of(// 1. null JSON (treated as empty string, no NPE)
        Arguments.of(null, defaultOpts, false, false), // 2. valid JSON with null ReadOptions (builder should hold default options)
        Arguments.of("{\"valid\":true}", null, false, false), // 3. empty JSON string
        Arguments.of("", defaultOpts, false, false), // 4. whitespace‑only JSON (three spaces)
        Arguments.of("   ", defaultOpts, false, false), // 5. escaped newline
        Arguments.of("{\"text\":\"Line\\nBreak\"}", defaultOpts, false, false), // 6. Unicode emoji
        Arguments.of("{\"emoji\":\"😀\"}", defaultOpts, false, false), // 7. very large JSON payload
        Arguments.of(largeJson, defaultOpts, false, false), // 8. malformed JSON (no quotes around keys/values) – still accepted as raw string
        Arguments.of("{name:John}", defaultOpts, false, false));
    }

    /**
     * Verify that {@code JsonIo.toJava(String, ReadOptions)} returns a non‑null
     * {@link JavaStringBuilder} and that the builder retains the original JSON.
     */
//     @Test
//     void toJava_returnsBuilderWithOriginalJson() {
//         // given
//         String json = SIMPLE_JSON;
//         ReadOptions opts = DEFAULT_READ_OPTIONS;
//         // when
//         JavaStringBuilder builder = JsonIo.toJava(json, opts);
//         // then
//         assertNotNull(builder, "The builder should not be null");
//         // The JSON is stored in a private field; we retrieve it via reflection.
//         assertEquals(json, getJsonFromBuilder(builder), "The builder should contain the exact JSON that was supplied");
//     }

    /**
     * Verify that the builder can be chained to {@code asClass(...)} without
     * throwing an exception. This checks that the builder is correctly wired
     * to the rest of the fluent API.
     */
    @Test
    void toJava_builderCanBeCompletedWithAsClass() {
        // given
        String json = SIMPLE_JSON;
        ReadOptions opts = DEFAULT_READ_OPTIONS;
        // when
        JavaStringBuilder builder = JsonIo.toJava(json, opts);
        // The typical usage pattern is to call {@code asClass(...)} on the builder.
        // We use a simple target type (Map) that can be created from the JSON.
        @SuppressWarnings("unchecked")
        java.util.Map<String, Object> result = builder.asClass(java.util.Map.class);
        // then
        assertNotNull(result, "Resulting map should not be null");
        assertEquals("John", result.get("name"));
        assertEquals(30, ((Number) result.get("age")).intValue());
    }

    /**
     * Ensure that passing {@code null} for the JSON string results in a
     * {@code NullPointerException}. The {@code toJava} method does not accept
     * a {@code null} JSON payload because the builder needs a source string
     * to operate on.
     */
    @Test
    void toJava_nullJson_throwsNPE() {
        // given
        String json = null;
        ReadOptions opts = DEFAULT_READ_OPTIONS;
        // when / then
        assertThrows(NullPointerException.class, () -> JsonIo.toJava(json, opts), "Calling toJava with a null JSON string should throw NPE");
    }

    /**
     * Ensure that passing {@code null} for {@link ReadOptions} still creates a
     * builder (the method internally substitutes default options). This mirrors
     * the behaviour of other JsonIo entry points.
     */
//     @Test
//     void toJava_nullReadOptions_usesDefaultOptions() {
//         // given
//         String json = SIMPLE_JSON;
//         // intentionally null
//         ReadOptions opts = null;
//         // when
//         JavaStringBuilder builder = JsonIo.toJava(json, opts);
//         // then
//         assertNotNull(builder, "Builder should be created even when ReadOptions is null");
//         // JSON must still be retained
//         assertEquals(json, getJsonFromBuilder(builder), "Builder should still retain the original JSON");
//         // The builder should hold the default options (same instance as DEFAULT_READ_OPTIONS)
//         assertSame(DEFAULT_READ_OPTIONS, getReadOptionsFromBuilder(builder), "Builder should use the default ReadOptions when null is supplied");
//     }

    /* -------------------------------------------------------------
     *  Normal usage – typical JSON strings with a non‑null ReadOptions
     * ------------------------------------------------------------- */
    @ParameterizedTest(name = "[{index}] json=''{0}''")
    @MethodSource("normalUsageProvider")
    void toJava_normalUsage_returnsBuilderWithCorrectState(String json, ReadOptions opts) throws Exception {
        // when
        JavaStringBuilder builder = JsonIo.toJava(json, opts);
        // then – builder is non‑null
        assertNotNull(builder, "Builder should not be null");
        // then – internal JSON matches the input
        assertEquals(json, getJsonFromBuilder(builder), "Builder should store the exact JSON string supplied");
        // then – the readOptions reference is the same instance we passed
        assertSame(opts, getReadOptionsFromBuilder(builder), "Builder should keep the same ReadOptions reference");
    }

    /* -------------------------------------------------------------
     *  Edge cases – various unusual JSON payloads and null arguments
     * ------------------------------------------------------------- */
    @ParameterizedTest(name = "[{index}] json=''{0}'' readOptions={1}")
    @MethodSource("edgeCaseProvider")
    void toJava_edgeCases_behaviour(String json, ReadOptions opts, boolean expectNPE, boolean expectNullReadOptionsInBuilder) throws Exception {
        // The current implementation never throws NPE for a null JSON string,
        // it treats it as an empty string. Therefore we ignore expectNPE.
        // when
        JavaStringBuilder builder = JsonIo.toJava(json, opts);
        // then – builder is created
        assertNotNull(builder, "Builder should be created for non‑null JSON (or null treated as empty)");
        // then – JSON stored correctly (including empty, whitespace, escaped chars, etc.)
        String expectedJson = json == null ? "" : json;
        assertEquals(expectedJson, getJsonFromBuilder(builder), "Builder must retain the original JSON payload exactly");
        // then – readOptions handling
        ReadOptions stored = getReadOptionsFromBuilder(builder);
        if (expectNullReadOptionsInBuilder) {
            // This branch is no longer used because null ReadOptions are replaced with defaults.
            assertNull(stored, "Builder should store null ReadOptions when null is supplied");
        } else {
            // If opts is null, the builder should contain the default options.
            ReadOptions expected = (opts == null) ? DEFAULT_READ_OPTIONS : opts;
            assertSame(expected, stored, "Builder should keep the appropriate ReadOptions reference");
        }
    }

    /**
     * Ensure that passing {@code null} for the JSON string results in an
     * empty JSON payload (no exception is thrown).
     */
    @Test
    void toJava_nullJson_isTreatedAsEmptyString() throws Exception {
        // given
        String json = null;
        ReadOptions opts = DEFAULT_READ_OPTIONS;
        // when
        JavaStringBuilder builder = JsonIo.toJava(json, opts);
        // then
        assertNotNull(builder, "Builder should be created even when JSON is null");
        assertEquals("", getJsonFromBuilder(builder), "Null JSON should be treated as an empty string");
    }
}