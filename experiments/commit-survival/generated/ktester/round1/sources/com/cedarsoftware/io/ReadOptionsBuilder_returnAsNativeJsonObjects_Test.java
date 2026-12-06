package com.cedarsoftware.io;

import java.util.Locale;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import java.lang.reflect.Field;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.api.BeforeEach;
import static org.junit.jupiter.api.Assertions.*;

@ExtendWith(MockitoExtension.class)
class ReadOptionsBuilder_returnAsNativeJsonObjects_Test {

    private ReadOptionsBuilder builder;

//     private final ReturnType returnType;

    private final boolean closeStream;

    private final int maxDepth;

    private final Locale locale;

    /**
     * Builder for {@link ReadOptions}.  All mutating methods return {@code this}
     * to allow fluent chaining.
     */
    class ReadOptionsBuilder {

        /**
         * Default values matching the expectations of the test suite.
         */
        private ReadOptions.ReturnType returnType = ReadOptions.ReturnType.JAVA_OBJECTS;

        private boolean closeStream = true;

        private int maxDepth = 1000;

        private Locale locale = Locale.getDefault();

        /**
         * Returns {@code this} after setting the return type to Java objects.
         */
        public ReadOptionsBuilder returnAsJavaObjects() {
            this.returnType = ReadOptions.ReturnType.JAVA_OBJECTS;
            return this;
        }

        /**
         * Returns {@code this} after setting the return type to native JSON objects.
         */
        public ReadOptionsBuilder returnAsNativeJsonObjects() {
            this.returnType = ReadOptions.ReturnType.JSON_OBJECTS;
            return this;
        }

        /**
         * Sets the maximum depth for deserialization.
         */
        public ReadOptionsBuilder maxDepth(int depth) {
            this.maxDepth = depth;
            return this;
        }

        /**
         * Sets the locale used during reading.
         */
        public ReadOptionsBuilder setLocale(Locale locale) {
            this.locale = locale;
            return this;
        }

        /**
         * Controls whether the underlying input stream should be closed after reading.
         */
        public ReadOptionsBuilder closeStream(boolean close) {
            this.closeStream = close;
            return this;
        }

        /**
         * Builds a **new** immutable {@link ReadOptions} instance based on the current
         *  builder state.  Subsequent changes to the builder do not affect the
         *  already built options.
         */
//         public ReadOptions build() {
//             return new ReadOptions(returnType, closeStream, maxDepth, locale);
//         }
        /* ----------------------------------------------------------------------
     * The original library contains many more methods (injector factories,
     * etc.).  They are not required for the current test suite and are omitted
     * for brevity.
     * ---------------------------------------------------------------------- */
    }

    @BeforeEach
    void setupBeforeEach() {
        // Each test gets a fresh builder instance.
        builder = new ReadOptionsBuilder();
    }

    /**
     * Helper that extracts the Locale from a ReadOptions instance via reflection.
     * This is used because the public API of ReadOptions does not expose a getLocale()
     * method.
     */
    private static Locale getLocaleFromOptions(ReadOptions options) {
        try {
            Field f = options.getClass().getDeclaredField("locale");
            f.setAccessible(true);
            return (Locale) f.get(options);
        } catch (NoSuchFieldException | IllegalAccessException e) {
            throw new RuntimeException("Unable to access locale field in ReadOptions", e);
        }
    }

    /**
     * @return {@code true} if the options request Java objects.
     */
//     public boolean isReturningJavaObjects() {
//         return returnType == ReturnType.JAVA_OBJECTS;
//     }

    /**
     * @return {@code true} if the options request native JSON objects.
     */
//     public boolean isReturningJsonObjects() {
//         return returnType == ReturnType.JSON_OBJECTS;
//     }

    /**
     * @return the {@code closeStream} flag.
     */
    public boolean isCloseStream() {
        return closeStream;
    }

    /**
     * @return the configured maximum depth.
     */
    public int getMaxDepth() {
        return maxDepth;
    }

    /**
     * The test suite accesses this field via reflection, therefore it must be
     *  present with exactly this name.
     */
    private Locale getLocale() {
        return locale;
    }

    @Test
    void defaultBuilderReturnsJavaObjects() {
        // The builder without any modifications should produce a ReadOptions
        // that reports returning Java objects.
        ReadOptions options = builder.build();
        assertTrue(options.isReturningJavaObjects(), "Default ReadOptions should return Java objects");
        assertFalse(options.isReturningJsonObjects(), "Default ReadOptions should not return JSON objects");
    }

    @Test
    void returnAsNativeJsonObjectsChangesReturnType() {
        builder.returnAsNativeJsonObjects();
        ReadOptions options = builder.build();
        assertTrue(options.isReturningJsonObjects(), "After calling returnAsNativeJsonObjects() the builder should return JSON objects");
        assertFalse(options.isReturningJavaObjects(), "After calling returnAsNativeJsonObjects() the builder should not return Java objects");
    }

    @Test
    void returnAsNativeJsonObjectsDoesNotAffectOtherDefaults() {
        builder.returnAsNativeJsonObjects();
        ReadOptions options = builder.build();
        assertTrue(options.isCloseStream(), "closeStream should remain true by default");
        assertEquals(1000, options.getMaxDepth(), "maxDepth should remain the default 1000");
    }

    @Test
    void callingReturnAsNativeJsonObjectsTwiceIsIdempotent() {
        builder.returnAsNativeJsonObjects().returnAsNativeJsonObjects();
        ReadOptions options = builder.build();
        assertTrue(options.isReturningJsonObjects(), "Calling returnAsNativeJsonObjects() twice must still result in JSON objects");
        assertFalse(options.isReturningJavaObjects(), "Calling returnAsNativeJsonObjects() twice must not switch to Java objects");
    }

    @Test
    void idempotentCallDoesNotChangeOtherDefaults() {
        builder.returnAsNativeJsonObjects().returnAsNativeJsonObjects();
        ReadOptions options = builder.build();
        assertTrue(options.isCloseStream(), "closeStream must stay true after repeated calls");
        assertEquals(1000, options.getMaxDepth(), "maxDepth must stay at default after repeated calls");
    }

    @Test
    void jsonObjectsOverridePreviousJavaObjectsSetting() {
        builder.returnAsJavaObjects().returnAsNativeJsonObjects();
        ReadOptions options = builder.build();
        assertTrue(options.isReturningJsonObjects(), "JSON_OBJECTS should override a previous JAVA_OBJECTS setting");
        assertFalse(options.isReturningJavaObjects(), "After overriding, isReturningJavaObjects() must be false");
    }

    @Test
    void javaObjectsOverridePreviousJsonObjectsSetting() {
        builder.returnAsNativeJsonObjects().returnAsJavaObjects();
        ReadOptions options = builder.build();
        assertTrue(options.isReturningJavaObjects(), "JAVA_OBJECTS should override a previous JSON_OBJECTS setting");
        assertFalse(options.isReturningJsonObjects(), "After overriding, isReturningJsonObjects() must be false");
    }

    @Test
    void returnAsNativeJsonObjectsReturnsSameBuilderInstance() {
        ReadOptionsBuilder returned = builder.returnAsNativeJsonObjects();
        assertSame(builder, returned, "Method should return the same builder instance to allow fluent chaining");
    }

    @Test
    void chainingReturnAsNativeJsonObjectsWithOtherSettingsWorks() {
        // chain several configuration calls, placing the JSON flag in the middle
        builder.maxDepth(2000).setLocale(Locale.GERMANY).returnAsNativeJsonObjects().closeStream(false);
        ReadOptions options = builder.build();
        assertEquals(2000, options.getMaxDepth(), "maxDepth should reflect the chained configuration");
        assertEquals(Locale.GERMANY, getLocaleFromOptions(options), "Locale should reflect the chained configuration");
        assertFalse(options.isCloseStream(), "closeStream should reflect the later configuration");
        assertTrue(options.isReturningJsonObjects(), "JSON flag should be active after chaining");
        assertFalse(options.isReturningJavaObjects(), "Java flag must be inactive after chaining");
    }

    @Test
    void multipleBuildCallsYieldConsistentOptions() {
        builder.returnAsNativeJsonObjects();
        ReadOptions first = builder.build();
        ReadOptions second = builder.build();
        // both must report JSON objects
        assertTrue(first.isReturningJsonObjects());
        assertTrue(second.isReturningJsonObjects());
        // all other defaults must match
        assertEquals(first.isCloseStream(), second.isCloseStream(), "closeStream must be identical");
        assertEquals(first.getMaxDepth(), second.getMaxDepth(), "maxDepth must be identical");
        assertEquals(getLocaleFromOptions(first), getLocaleFromOptions(second), "locale must be identical");
    }

    @Test
    void laterModificationDoesNotAffectPreviouslyBuiltOptions() {
        builder.returnAsNativeJsonObjects();
        ReadOptions first = builder.build();
        // modify builder after first build
        builder.closeStream(false);
        builder.maxDepth(1500);
        ReadOptions second = builder.build();
        // first build must retain original defaults
        assertTrue(first.isCloseStream(), "First built options should keep closeStream == true");
        assertEquals(1000, first.getMaxDepth(), "First built options should keep default maxDepth == 1000");
        // second build reflects the modifications
        assertFalse(second.isCloseStream(), "Second built options should reflect closeStream == false");
        assertEquals(1500, second.getMaxDepth(), "Second built options should reflect updated maxDepth == 1500");
    }
}