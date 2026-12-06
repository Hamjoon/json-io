package com.cedarsoftware.io;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;

class ReadOptionsBuilder_failOnUnknownType_Test {

    @Test
    void defaultFailOnUnknownType_isTrue() {
        ReadOptions options = new ReadOptionsBuilder().build();
        assertTrue(options.isFailOnUnknownType(), "The default for failOnUnknownType should be true");
    }

    @Test
    void failOnUnknownType_canBeSetToFalse() {
        ReadOptions options = new ReadOptionsBuilder().failOnUnknownType(false).build();
        assertFalse(options.isFailOnUnknownType(), "failOnUnknownType should be false after calling failOnUnknownType(false)");
    }

    @Test
    void failOnUnknownType_canBeSetToTrueExplicitly() {
        // Start from a builder where we first set it to false, then back to true
        ReadOptions options = new ReadOptionsBuilder().failOnUnknownType(false).failOnUnknownType(true).build();
        assertTrue(options.isFailOnUnknownType(), "failOnUnknownType should be true after calling failOnUnknownType(true)");
    }

    @Test
    void failOnUnknownType_isChainable() {
        // Verify that the method returns the builder itself, allowing further chaining
        ReadOptionsBuilder builder = new ReadOptionsBuilder().failOnUnknownType(false).maxDepth(// another builder method to chain after
        10).// and another
        floatPointDouble();
        // Build and verify both settings
        ReadOptions options = builder.build();
        assertFalse(options.isFailOnUnknownType(), "failOnUnknownType should be false");
        assertEquals(10, options.getMaxDepth(), "maxDepth should be set to 10");
        assertTrue(options.isFloatingPointDouble(), "floating point should be double");
    }

    /**
     * Verify that {@code failOnUnknownType(..)} returns the same builder
     * instance (fluent API).
     */
    @Test
    void failOnUnknownType_returnsSameBuilderInstance() {
        ReadOptionsBuilder builder = new ReadOptionsBuilder();
        ReadOptionsBuilder returned = builder.failOnUnknownType(false);
        // The returned object must be the very same instance we started with.
        assertSame(builder, returned, "failOnUnknownType should return the same builder instance for chaining");
    }

    /**
     * Ensure that a {@link ReadOptions} instance captures the flag value at the
     * moment {@code build()} is called. After building once, changing the flag
     * and building again must not affect the first options object.
     *
     * <p>Scenario: start with {@code false}, then switch to {@code true}.</p>
     */
    @Test
    void immutabilityAfterBuild_falseThenTrue() {
        ReadOptionsBuilder builder = new ReadOptionsBuilder();
        // First configuration: false
        ReadOptions first = builder.failOnUnknownType(false).build();
        assertFalse(first.isFailOnUnknownType(), "First built options should reflect failOnUnknownType(false)");
        // Change the flag on the same builder and build again
        ReadOptions second = builder.failOnUnknownType(true).build();
        assertTrue(second.isFailOnUnknownType(), "Second built options should reflect failOnUnknownType(true)");
        // Verify the first options remain unchanged
        assertFalse(first.isFailOnUnknownType(), "First options must remain false after the builder is mutated");
    }

    /**
     * Ensure that a {@link ReadOptions} instance captures the flag value at the
     * moment {@code build()} is called. After building once, changing the flag
     * and building again must not affect the first options object.
     *
     * <p>Scenario: start with {@code true} (default), then switch to {@code false}.</p>
     */
    @Test
    void immutabilityAfterBuild_trueThenFalse() {
        ReadOptionsBuilder builder = new ReadOptionsBuilder();
        // First configuration: true (explicitly set for clarity)
        ReadOptions first = builder.failOnUnknownType(true).build();
        assertTrue(first.isFailOnUnknownType(), "First built options should reflect failOnUnknownType(true)");
        // Change the flag on the same builder and build again
        ReadOptions second = builder.failOnUnknownType(false).build();
        assertFalse(second.isFailOnUnknownType(), "Second built options should reflect failOnUnknownType(false)");
        // Verify the first options remain unchanged
        assertTrue(first.isFailOnUnknownType(), "First options must remain true after the builder is mutated");
    }
}
