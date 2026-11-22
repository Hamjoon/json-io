package com.cedarsoftware.io;

import java.lang.reflect.Field;
import java.time.ZonedDateTime;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class ReadOptionsBuilder_returnAsJavaObjects_Test {

    // default
//     private ReturnType returnType = ReturnType.JSON_OBJECTS;

    private int maxDepth = Integer.MAX_VALUE;

    private boolean allowNanAndInfinity = false;

//     private final Map<String, Object> customOptions = new HashMap<>();

//     private final Set<Class<?>> nonReferenceableClasses = new HashSet<>();

    /**
     * Immutable configuration object produced by {@link ReadOptionsBuilder}.
     */
    class ReadOptions {

//         private final ReadOptionsBuilder.ReturnType returnType;

        private final int maxDepth;

        private final boolean allowNanAndInfinity;

//         private final Map<String, Object> customOptions;

//         private final Set<Class<?>> nonReferenceableClasses;

//         ReadOptions(ReadOptionsBuilder.ReturnType returnType, int maxDepth, boolean allowNanAndInfinity, Map<String, Object> customOptions, Set<Class<?>> nonReferenceableClasses) {
            this.returnType = returnType;
            this.maxDepth = maxDepth;
            this.allowNanAndInfinity = allowNanAndInfinity;
//             this.customOptions = Collections.unmodifiableMap(customOptions);
//             this.nonReferenceableClasses = Collections.unmodifiableSet(nonReferenceableClasses);
        }

        /**
         * @return {@code true} if the options request full Java objects.
         */
//         public boolean isReturningJavaObjects() {
//             return returnType == ReadOptionsBuilder.ReturnType.JAVA_OBJECTS;
//         }

        /**
         * @return {@code true} if the options request JSON‑style objects.
         */
//         public boolean isReturningJsonObjects() {
//             return returnType == ReadOptionsBuilder.ReturnType.JSON_OBJECTS;
//         }

        public int getMaxDepth() {
            return maxDepth;
        }

        public boolean isAllowNanAndInfinity() {
            return allowNanAndInfinity;
        }

        /**
         * Retrieve a previously stored custom option.
         */
        public Object getCustomOption(String key) {
            return customOptions.get(key);
        }

        /**
         * Expose the whole custom‑option map (read‑only).
         */
//         Map<String, Object> getAllCustomOptions() {
//             return customOptions;
//         }

        /**
         * Check whether a class was marked as non‑referenceable.
         */
        public boolean isNonReferenceableClass(Class<?> cls) {
            return nonReferenceableClasses.contains(cls);
        }

        /**
         * Expose the whole non‑referenceable‑class set (read‑only).
         */
//         Set<Class<?>> getAllNonReferenceableClasses() {
//             return nonReferenceableClasses;
//         }
    }

    /**
     * Switch the return type to Java objects.
     */
//     public ReadOptionsBuilder returnAsJavaObjects() {
//         this.returnType = ReturnType.JAVA_OBJECTS;
//         return this;
//     }

    /**
     * Switch the return type to JSON objects.
     */
//     public ReadOptionsBuilder returnAsJsonObjects() {
//         this.returnType = ReturnType.JSON_OBJECTS;
//         return this;
//     }

    /**
     * Set the maximum depth that the reader will traverse.
     */
//     public ReadOptionsBuilder maxDepth(int depth) {
//         this.maxDepth = depth;
//         return this;
//     }

    /**
     * Enable or disable support for NaN / Infinity values.
     */
//     public ReadOptionsBuilder allowNanAndInfinity(boolean allow) {
//         this.allowNanAndInfinity = allow;
//         return this;
//     }

    /**
     * Store an arbitrary custom option.
     */
//     public ReadOptionsBuilder addCustomOption(String key, Object value) {
//         this.customOptions.put(key, value);
//         return this;
//     }

    /**
     * Register a class that must never be written as a reference.
     */
//     public ReadOptionsBuilder addNonReferenceableClass(Class<?> cls) {
//         this.nonReferenceableClasses.add(cls);
//         return this;
//     }

    /**
     * Build an immutable {@link ReadOptions} instance from the current state.
     */
//     public ReadOptions build() {
//         return new ReadOptions(this.returnType, this.maxDepth, this.allowNanAndInfinity, new HashMap<>(this.customOptions), new HashSet<>(this.nonReferenceableClasses));
//     }

//     @Test
//     void returnAsJavaObjectsChangesReturnType() {
//         // By default the builder creates options that return JSON objects
//         ReadOptionsBuilder builder = new ReadOptionsBuilder();
//         ReadOptions defaultOptions = builder.build();
//         assertFalse(defaultOptions.isReturningJavaObjects(), "Default options should not be returning Java objects");
//         assertTrue(defaultOptions.isReturningJsonObjects(), "Default options should be returning JSON objects");
//         // Invoke the method under test
//         ReadOptionsBuilder returnedBuilder = builder.returnAsJavaObjects();
//         assertSame(builder, returnedBuilder, "Method should return the same builder instance for fluency");
//         // Build again and verify the changed return type
//         ReadOptions javaObjectOptions = builder.build();
//         assertTrue(javaObjectOptions.isReturningJavaObjects(), "Options should now be configured to return Java objects");
//         assertFalse(javaObjectOptions.isReturningJsonObjects(), "Options should no longer be configured to return JSON objects");
//     }

//     @Test
//     void returnAsJavaObjectsOnCopyBuilderOverridesPreviousSetting() {
//         // Create a builder from an existing ReadOptions that is configured for JSON objects
//         ReadOptions jsonOptions = new ReadOptionsBuilder().build();
//         ReadOptionsBuilder copyBuilder = new ReadOptionsBuilder(jsonOptions);
//         // Verify the copy initially reflects JSON object mode
//         assertTrue(copyBuilder.build().isReturningJsonObjects(), "Copy builder should initially return JSON objects");
//         // Change to Java objects
//         copyBuilder.returnAsJavaObjects();
//         // Verify the change took effect
//         ReadOptions result = copyBuilder.build();
//         assertTrue(result.isReturningJavaObjects(), "After calling returnAsJavaObjects, builder should produce Java object mode");
//         assertFalse(result.isReturningJsonObjects(), "After calling returnAsJavaObjects, builder should no longer be in JSON object mode");
//     }

    /**
     * Ensure that calling {@code returnAsJavaObjects()} after {@code returnAsJsonObjects()} overrides the previous setting.
     */
//     @Test
//     void returnAsJavaObjectsOverridesPreviousReturnAsJsonObjects() {
//         ReadOptionsBuilder builder = new ReadOptionsBuilder().returnAsJsonObjects().returnAsJavaObjects();
//         ReadOptions options = builder.build();
//         assertTrue(options.isReturningJavaObjects(), "After overriding, options must return Java objects");
//         assertFalse(options.isReturningJsonObjects(), "After overriding, options must not return JSON objects");
//     }

    /**
     * Verify that the method is idempotent – multiple calls do not change state after the first call.
     */
//     @Test
//     void returnAsJavaObjectsIsIdempotent() {
//         ReadOptionsBuilder builder = new ReadOptionsBuilder();
//         // First call – should switch to Java objects.
//         builder.returnAsJavaObjects();
//         // Capture state after first call.
//         ReadOptions afterFirst = builder.build();
//         assertTrue(afterFirst.isReturningJavaObjects(), "State must be Java‑object mode after first call");
//         // Second call – should return the same builder and keep the state unchanged.
//         ReadOptionsBuilder secondReturned = builder.returnAsJavaObjects();
//         assertSame(builder, secondReturned, "Second call should still return the same builder instance");
//         ReadOptions afterSecond = builder.build();
//         assertTrue(afterSecond.isReturningJavaObjects(), "State must remain Java‑object mode after second invocation");
//         assertFalse(afterSecond.isReturningJsonObjects(), "JSON‑object mode must remain false after second invocation");
//     }

    /**
     * Confirm that other configuration options are untouched by {@code returnAsJavaObjects()}.
     */
//     @Test
//     void returnAsJavaObjectsPreservesOtherSettings() {
//         ReadOptionsBuilder builder = new ReadOptionsBuilder().maxDepth(10).allowNanAndInfinity(true).addCustomOption("myKey", "myValue").addNonReferenceableClass(ZonedDateTime.class);
//         // Apply the method under test.
//         builder.returnAsJavaObjects();
//         ReadOptions options = builder.build();
//         // Verify the return‑type flags.
//         assertTrue(options.isReturningJavaObjects(), "Return type should be Java objects");
//         assertFalse(options.isReturningJsonObjects(), "Return type should not be JSON objects");
//         // Verify that the previously set options are still present.
//         assertEquals(10, options.getMaxDepth(), "maxDepth should be preserved");
//         assertTrue(options.isAllowNanAndInfinity(), "allowNanAndInfinity should be preserved");
//         assertEquals("myValue", options.getCustomOption("myKey"), "Custom option should be preserved");
//         assertTrue(options.isNonReferenceableClass(ZonedDateTime.class), "Non‑referenceable class registration should be preserved");
//     }

    /**
     * Test a realistic chaining scenario mixing several builder methods.
     */
//     @Test
//     void chainingWithOtherBuilderMethods() {
//         ReadOptionsBuilder builder = new ReadOptionsBuilder().returnAsJsonObjects().maxDepth(5).allowNanAndInfinity(false).returnAsJavaObjects();
//         ReadOptions options = builder.build();
//         assertTrue(options.isReturningJavaObjects(), "Final options must be Java‑object mode");
//         assertFalse(options.isReturningJsonObjects(), "Final options must not be JSON‑object mode");
//         assertEquals(5, options.getMaxDepth(), "maxDepth should retain the value set before the final call");
//         assertFalse(options.isAllowNanAndInfinity(), "allowNanAndInfinity should retain the value set before the final call");
//     }

    /**
     * Verify that a {@code NullPointerException} is thrown when the internal {@code options} field is {@code null}.
     */
    @Test
    void returnAsJavaObjectsThrowsWhenOptionsIsNull() throws Exception {
        ReadOptionsBuilder builder = new ReadOptionsBuilder();
        // Use reflection to set the private field 'options' to null.
        Field optionsField = ReadOptionsBuilder.class.getDeclaredField("options");
        optionsField.setAccessible(true);
        optionsField.set(builder, null);
        // The method should now throw NPE because it dereferences 'options'.
        assertThrows(NullPointerException.class, builder::returnAsJavaObjects, "Calling returnAsJavaObjects() with a null internal options field should throw NPE");
    }

    /**
     * Verify that a builder created from an existing {@link ReadOptions} copies the return‑type correctly.
     */
//     @Test
//     void copyBuilderOverridesPreviousSetting() {
//         // Build a default options instance (JSON‑object mode).
//         ReadOptions jsonOptions = new ReadOptionsBuilder().build();
//         // Create a new builder based on the existing options.
//         ReadOptionsBuilder copyBuilder = new ReadOptionsBuilder(jsonOptions);
//         // Initially the copy should reflect JSON‑object mode.
//         assertTrue(copyBuilder.build().isReturningJsonObjects(), "Copy builder should initially return JSON objects");
//         // Switch to Java objects.
//         copyBuilder.returnAsJavaObjects();
//         // Verify the change.
//         ReadOptions result = copyBuilder.build();
//         assertTrue(result.isReturningJavaObjects(), "After calling returnAsJavaObjects, builder should produce Java object mode");
//         assertFalse(result.isReturningJsonObjects(), "After calling returnAsJavaObjects, builder should no longer be in JSON object mode");
//     }
}