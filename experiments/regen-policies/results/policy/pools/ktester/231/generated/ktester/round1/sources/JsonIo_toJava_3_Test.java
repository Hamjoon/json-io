package com.cedarsoftware.io;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import static org.junit.jupiter.api.Assertions.*;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import java.lang.reflect.Field;
import java.util.stream.Stream;

@ExtendWith(MockitoExtension.class)
class JsonIo_toJava_3_Test {

    /**
     * Supplies a stream of valid argument pairs.
     * Each element is an array where:
     *   [0] – JsonObject instance,
     *   [1] – ReadOptions instance,
     *   [2] – description for the test case.
     */
    private static Stream<Object[]> validInputProvider() {
        JsonObject empty = new JsonObject();
        JsonObject populated = new JsonObject();
        populated.put("key", "value");
        // Two distinct ReadOptions instances – the library does not expose a
        // setClassLoader method, so we simply create two separate builders.
        ReadOptions defaultOpts = new ReadOptionsBuilder().build();
        ReadOptions customOpts = new ReadOptionsBuilder().build();
        return Stream.of(new Object[] { empty, defaultOpts, "empty JsonObject with default ReadOptions" }, new Object[] { populated, customOpts, "populated JsonObject with customised ReadOptions" });
    }

    /**
     * Verify that the factory method returns a non‑null builder.
     */
    @Test
    void toJavaReturnsNonNullBuilder() {
        // Given – a minimal JsonObject and default ReadOptions.
        JsonObject jsonObject = new JsonObject();
        ReadOptions readOptions = new ReadOptionsBuilder().build();
        // When – the method under test is invoked.
        JsonIo.JavaObjectBuilder builder = JsonIo.toJava(jsonObject, readOptions);
        // Then – a non‑null builder must be returned.
        assertNotNull(builder, "JsonIo.toJava should never return null");
    }

    /**
     * Verify that each invocation creates a distinct builder instance.
     */
    @Test
    void toJavaCreatesDistinctBuilders() {
        // Given
        JsonObject jsonObject = new JsonObject();
        ReadOptions readOptions = new ReadOptionsBuilder().build();
        // When
        JsonIo.JavaObjectBuilder firstBuilder = JsonIo.toJava(jsonObject, readOptions);
        JsonIo.JavaObjectBuilder secondBuilder = JsonIo.toJava(jsonObject, readOptions);
        // Then – the two builders must be different objects.
        assertNotSame(firstBuilder, secondBuilder, "Each call to JsonIo.toJava should produce a new JavaObjectBuilder");
    }

    /**
     * For each valid pair we assert that the returned builder:
     * <ul>
     *   <li>is non‑null,</li>
     *   <li>holds the exact same JsonObject reference,</li>
     *   <li>holds the exact same ReadOptions reference.</li>
     * </ul>
     */
    @ParameterizedTest(name = "[{index}] {2}")
    @MethodSource("validInputProvider")
    void toJavaReturnsBuilderWithSuppliedReferences(JsonObject jsonObject, ReadOptions readOptions, String description) throws Exception {
        // When
        JsonIo.JavaObjectBuilder builder = JsonIo.toJava(jsonObject, readOptions);
        // Then – builder must not be null
        assertNotNull(builder, "Builder should not be null for " + description);
        // Use reflection to inspect the private fields of JavaObjectBuilder
        Field jsonField = JsonIo.JavaObjectBuilder.class.getDeclaredField("jsonObject");
        jsonField.setAccessible(true);
        Object jsonInside = jsonField.get(builder);
        Field optsField = JsonIo.JavaObjectBuilder.class.getDeclaredField("readOptions");
        optsField.setAccessible(true);
        Object optsInside = optsField.get(builder);
        // Verify that the builder keeps the *same* instances (reference equality)
        assertSame(jsonObject, jsonInside, "Builder should retain the original JsonObject reference for " + description);
        assertSame(readOptions, optsInside, "Builder should retain the original ReadOptions reference for " + description);
    }

    @Test
    void toJavaThrowsWhenReadOptionsIsNull() {
        JsonObject jsonObject = new JsonObject();
        ReadOptions readOptions = null;
        assertThrows(NullPointerException.class, () -> JsonIo.toJava(jsonObject, readOptions), "Expected NullPointerException when readOptions is null");
    }

    @Test
    void toJavaThrowsWhenJsonObjectIsNull() {
        JsonObject jsonObject = null;
        ReadOptions readOptions = new ReadOptionsBuilder().build();
        assertThrows(IllegalArgumentException.class, () -> JsonIo.toJava(jsonObject, readOptions), "Expected IllegalArgumentException when jsonObject is null");
    }

    @Test
    void toJavaThrowsWhenBothArgumentsAreNull() {
        assertThrows(IllegalArgumentException.class, () -> JsonIo.toJava((JsonObject) null, null), "Expected IllegalArgumentException when both arguments are null");
    }

    @Test
    void builderKeepsReferenceToOriginalJsonObject() throws Exception {
        // Given – a JsonObject that we will mutate after obtaining the builder
        JsonObject json = new JsonObject();
        json.put("a", 1);
        ReadOptions readOptions = new ReadOptionsBuilder().build();
        // When – create the builder
        JsonIo.JavaObjectBuilder builder = JsonIo.toJava(json, readOptions);
        // Mutate the original JsonObject
        json.put("b", 2);
        // Then – via reflection the builder should see the mutation
        Field jsonField = JsonIo.JavaObjectBuilder.class.getDeclaredField("jsonObject");
        jsonField.setAccessible(true);
        JsonObject jsonInsideBuilder = (JsonObject) jsonField.get(builder);
        assertEquals(2, jsonInsideBuilder.size(), "Builder should reflect mutations made to the original JsonObject");
        assertTrue(jsonInsideBuilder.containsKey("b"), "Builder's JsonObject must contain the newly added entry");
    }

    /**
     * The API specifies that a {@code null} {@code ReadOptions} is allowed – the method will
     * substitute the default options. Therefore we verify that a builder is still returned.
     */
    @Test
    void toJavaHandlesNullReadOptionsGracefully() {
        JsonObject jsonObject = new JsonObject();
        // intentional null
        ReadOptions readOptions = null;
        JsonIo.JavaObjectBuilder builder = JsonIo.toJava(jsonObject, readOptions);
        assertNotNull(builder, "Builder should be returned when readOptions is null (defaults are used)");
    }
}
