package com.cedarsoftware.io;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import java.util.Locale;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import java.lang.reflect.Field;

@ExtendWith(MockitoExtension.class)
class ReadOptionsBuilder_returnAsNativeJsonObjects_Test {

    private ReadOptionsBuilder builder;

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
        // Invoke the method under test.
        builder.returnAsNativeJsonObjects();
        // Build the options and verify the return type.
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
