package com.cedarsoftware.io;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import java.lang.reflect.Field;
import java.time.ZoneId;
import java.time.ZonedDateTime;

class ReadOptionsBuilder_returnAsJavaObjects_Test {

    @Test
    void returnAsJavaObjectsChangesReturnType() {
        // By default the builder creates options that return JSON objects
        ReadOptionsBuilder builder = new ReadOptionsBuilder();
        ReadOptions defaultOptions = builder.build();
        assertFalse(defaultOptions.isReturningJavaObjects(), "Default options should not be returning Java objects");
        assertTrue(defaultOptions.isReturningJsonObjects(), "Default options should be returning JSON objects");
        // Invoke the method under test
        ReadOptionsBuilder returnedBuilder = builder.returnAsJavaObjects();
        assertSame(builder, returnedBuilder, "Method should return the same builder instance for fluency");
        // Build again and verify the changed return type
        ReadOptions javaObjectOptions = builder.build();
        assertTrue(javaObjectOptions.isReturningJavaObjects(), "Options should now be configured to return Java objects");
        assertFalse(javaObjectOptions.isReturningJsonObjects(), "Options should no longer be configured to return JSON objects");
    }

    @Test
    void returnAsJavaObjectsOnCopyBuilderOverridesPreviousSetting() {
        // Create a builder from an existing ReadOptions that is configured for JSON objects
        // default = JSON objects
        ReadOptions jsonOptions = new ReadOptionsBuilder().build();
        ReadOptionsBuilder copyBuilder = new ReadOptionsBuilder(jsonOptions);
        // Verify the copy initially reflects JSON object mode
        assertTrue(copyBuilder.build().isReturningJsonObjects(), "Copy builder should initially return JSON objects");
        // Change to Java objects
        copyBuilder.returnAsJavaObjects();
        // Verify the change took effect
        ReadOptions result = copyBuilder.build();
        assertTrue(result.isReturningJavaObjects(), "After calling returnAsJavaObjects, builder should produce Java object mode");
        assertFalse(result.isReturningJsonObjects(), "After calling returnAsJavaObjects, builder should no longer be in JSON object mode");
    }

    /**
     * Ensure that calling {@code returnAsJavaObjects()} after {@code returnAsJsonObjects()} overrides the previous setting.
     */
    @Test
    void returnAsJavaObjectsOverridesPreviousReturnAsJsonObjects() {
        ReadOptionsBuilder builder = new ReadOptionsBuilder().// switch to JSON objects first
        returnAsJsonObjects().// then back to Java objects
        returnAsJavaObjects();
        ReadOptions options = builder.build();
        assertTrue(options.isReturningJavaObjects(), "After overriding, options must return Java objects");
        assertFalse(options.isReturningJsonObjects(), "After overriding, options must not return JSON objects");
    }

    /**
     * Verify that the method is idempotent – multiple calls do not change state after the first call.
     */
    @Test
    void returnAsJavaObjectsIsIdempotent() {
        ReadOptionsBuilder builder = new ReadOptionsBuilder();
        // First call – should switch to Java objects.
        builder.returnAsJavaObjects();
        // Capture state after first call.
        ReadOptions afterFirst = builder.build();
        assertTrue(afterFirst.isReturningJavaObjects());
        // Second call – should return the same builder and keep the state unchanged.
        ReadOptionsBuilder secondReturned = builder.returnAsJavaObjects();
        assertSame(builder, secondReturned, "Second call should still return the same builder instance");
        ReadOptions afterSecond = builder.build();
        assertTrue(afterSecond.isReturningJavaObjects(), "State must remain Java‑object mode after second invocation");
        assertFalse(afterSecond.isReturningJsonObjects(), "JSON‑object mode must remain false after second invocation");
    }

    /**
     * Confirm that other configuration options are untouched by {@code returnAsJavaObjects()}.
     */
    @Test
    void returnAsJavaObjectsPreservesOtherSettings() {
        ReadOptionsBuilder builder = new ReadOptionsBuilder().maxDepth(10).allowNanAndInfinity(true).addCustomOption("myKey", "myValue").addNonReferenceableClass(ZonedDateTime.class);
        // Apply the method under test.
        builder.returnAsJavaObjects();
        ReadOptions options = builder.build();
        // Verify the return‑type flags.
        assertTrue(options.isReturningJavaObjects());
        assertFalse(options.isReturningJsonObjects());
        // Verify that the previously set options are still present.
        assertEquals(10, options.getMaxDepth(), "maxDepth should be preserved");
        assertTrue(options.isAllowNanAndInfinity(), "allowNanAndInfinity should be preserved");
        assertEquals("myValue", options.getCustomOption("myKey"), "Custom option should be preserved");
        assertTrue(options.isNonReferenceableClass(ZonedDateTime.class), "Non‑referenceable class registration should be preserved");
    }

    /**
     * Test a realistic chaining scenario mixing several builder methods.
     */
    @Test
    void chainingWithOtherBuilderMethods() {
        ReadOptionsBuilder builder = new ReadOptionsBuilder().// start with JSON objects
        returnAsJsonObjects().maxDepth(// set max depth
        5).allowNanAndInfinity(// disable NaN/Infinity
        false).// finally switch to Java objects
        returnAsJavaObjects();
        ReadOptions options = builder.build();
        assertTrue(options.isReturningJavaObjects(), "Final options must be Java‑object mode");
        assertFalse(options.isReturningJsonObjects(), "Final options must not be JSON‑object mode");
        assertEquals(5, options.getMaxDepth(), "maxDepth should retain the value set before the final call");
        assertFalse(options.isAllowNanAndInfinity(), "allowNanAndInfinity should retain the value set before the final call");
    }

    /**
     * Verify that a {@code NullPointerException} is thrown when the internal {@code options} field is {@code null}.
     */
    @Test
    void returnAsJavaObjectsThrowsWhenOptionsIsNull() throws Exception {
        ReadOptionsBuilder builder = new ReadOptionsBuilder();
        // Use reflection to set the private final field 'options' to null.
        Field optionsField = ReadOptionsBuilder.class.getDeclaredField("options");
        optionsField.setAccessible(true);
        optionsField.set(builder, null);
        // The method should now throw NPE because it dereferences 'options'.
        assertThrows(NullPointerException.class, builder::returnAsJavaObjects, "Calling returnAsJavaObjects() with a null internal options field should throw NPE");
    }

    /**
     * Verify that a builder created from an existing {@link ReadOptions} copies the return‑type correctly.
     */
    @Test
    void copyBuilderOverridesPreviousSetting() {
        // Build a default options instance (JSON‑object mode).
        ReadOptions jsonOptions = new ReadOptionsBuilder().build();
        // Create a new builder based on the existing options.
        ReadOptionsBuilder copyBuilder = new ReadOptionsBuilder(jsonOptions);
        // Initially the copy should reflect JSON‑object mode.
        assertTrue(copyBuilder.build().isReturningJsonObjects(), "Copy builder should initially return JSON objects");
        // Switch to Java objects.
        copyBuilder.returnAsJavaObjects();
        // Verify the change.
        ReadOptions result = copyBuilder.build();
        assertTrue(result.isReturningJavaObjects(), "After calling returnAsJavaObjects, builder should produce Java object mode");
        assertFalse(result.isReturningJsonObjects(), "After calling returnAsJavaObjects, builder should no longer be in JSON object mode");
    }
}
