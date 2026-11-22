package com.cedarsoftware.io;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class ReadOptionsBuilder_returnAsJsonObjects_Test {

    /**
     * Verify that the builder’s {@code returnAsJsonObjects()} method changes the
     * {@link ReadOptions.ReturnType} to {@code JSON_OBJECTS} and that the method
     * returns the same builder instance (fluent API).
     */
    @Test
    void testReturnAsJsonObjectsChangesReturnType() {
        ReadOptionsBuilder builder = new ReadOptionsBuilder();
        // call the method under test and verify fluent return
        ReadOptionsBuilder returned = builder.returnAsJsonObjects();
        assertSame(builder, returned, "returnAsJsonObjects() should return the same builder instance");
        // build the options and verify the return type
        ReadOptions options = builder.build();
        assertTrue(options.isReturningJsonObjects(), "After calling returnAsJsonObjects(), options should indicate JSON_OBJECTS return type");
        assertFalse(options.isReturningJavaObjects(), "After calling returnAsJsonObjects(), options should not indicate JAVA_OBJECTS return type");
    }

    /**
     * Verify the default return type of a newly created builder (without calling
     * {@code returnAsJsonObjects()}) is {@code JAVA_OBJECTS}.
     */
    @Test
    void testDefaultReturnTypeIsJavaObjects() {
        ReadOptions options = new ReadOptionsBuilder().build();
        assertTrue(options.isReturningJavaObjects(), "Default builder should have return type JAVA_OBJECTS");
        assertFalse(options.isReturningJsonObjects(), "Default builder should not have return type JSON_OBJECTS");
    }

    /**
     * Verify that calling {@code returnAsJavaObjects()} first and then
     * {@code returnAsJsonObjects()} overwrites the previously set return type.
     *
     * This ensures the builder respects the last‑called configuration method.
     */
    @Test
    void testReturnAsJsonObjectsOverridesPreviousReturnAsJavaObjects() {
        ReadOptionsBuilder builder = new ReadOptionsBuilder();
        // Set return type to JAVA_OBJECTS first
        builder.returnAsJavaObjects();
        // Now overwrite with JSON_OBJECTS
        ReadOptionsBuilder returned = builder.returnAsJsonObjects();
        assertSame(builder, returned, "Fluent API should still return the original builder instance");
        // Verify the final built options reflect JSON_OBJECTS, not JAVA_OBJECTS
        ReadOptions options = builder.build();
        assertTrue(options.isReturningJsonObjects(), "After overriding, options should indicate JSON_OBJECTS return type");
        assertFalse(options.isReturningJavaObjects(), "After overriding, options should not indicate JAVA_OBJECTS return type");
    }
}
