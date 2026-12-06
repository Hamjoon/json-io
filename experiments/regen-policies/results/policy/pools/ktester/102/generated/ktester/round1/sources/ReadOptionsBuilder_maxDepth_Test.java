package com.cedarsoftware.io;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.params.provider.Arguments;
import java.util.stream.Stream;

class ReadOptionsBuilder_maxDepth_Test {

    private ReadOptionsBuilder builder;

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh builder for each test to avoid state leakage
        builder = new ReadOptionsBuilder();
    }

    @AfterEach
    void teardownAfterEach() {
        // Help GC – not strictly required but keeps the pattern consistent
        builder = null;
    }

    /**
     * Parameter source for the simple {@code maxDepth} tests.
     *
     * Each argument consists of:
     *   - the depth value to set,
     *   - a short description (used only for readability in the test name).
     */
    static Stream<Arguments> maxDepthValues() {
        return Stream.of(Arguments.of(10, "Typical positive value"), Arguments.of(0, "Zero depth (edge case)"), Arguments.of(-1, "Negative depth (no validation)"), Arguments.of(Integer.MAX_VALUE, "Maximum int value"), Arguments.of(1, "Minimum positive value"), Arguments.of(Integer.MIN_VALUE, "Minimum int value"));
    }

    @Test
    void maxDepth_setsValueAndIsReturnedByBuild() {
        int expectedDepth = 42;
        // Act: set maxDepth and build the options
        ReadOptions options = builder.maxDepth(expectedDepth).build();
        // Assert: the builder returns itself for chaining
        assertNotNull(builder, "Builder should not be null after chaining");
        // Assert: the resulting ReadOptions reports the same maxDepth
        assertEquals(expectedDepth, options.getMaxDepth(), "ReadOptions should report the maxDepth that was set via the builder");
    }

    @Test
    void maxDepth_overwritesPreviousValue() {
        // Arrange: set an initial depth, then a different one
        builder.maxDepth(10);
        int newDepth = 99;
        // Act: overwrite the depth and build
        ReadOptions options = builder.maxDepth(newDepth).build();
        // Assert: the final value reflects the last call
        assertEquals(newDepth, options.getMaxDepth(), "Subsequent calls to maxDepth should overwrite the previous value");
    }

    @Test
    void maxDepth_allowsZeroAndNegativeValues() {
        // Zero depth
        ReadOptions zeroOptions = builder.maxDepth(0).build();
        assertEquals(0, zeroOptions.getMaxDepth(), "Zero should be accepted as a valid maxDepth value");
        // Negative depth (behavior defined by the library – we just verify the value is stored)
        int negativeDepth = -5;
        ReadOptions negativeOptions = builder.maxDepth(negativeDepth).build();
        assertEquals(negativeDepth, negativeOptions.getMaxDepth(), "Negative values are stored as‑is; the builder does not enforce range checks");
    }

    @ParameterizedTest(name = "[{index}] maxDepth={0} – {1}")
    @MethodSource("maxDepthValues")
    void maxDepth_setsValueAndReturnsBuilder(int depth, String description) {
        // Act: set maxDepth and capture the returned builder
        ReadOptionsBuilder returned = builder.maxDepth(depth);
        // Assert: the builder returns itself for fluent chaining
        assertSame(builder, returned, "maxDepth should return the same builder instance for method‑chaining");
        // Build the final ReadOptions and verify the stored value
        ReadOptions options = builder.build();
        assertEquals(depth, options.getMaxDepth(), "ReadOptions should report the maxDepth that was set via the builder");
    }

    @Test
    void maxDepth_multipleInvocationsChainCorrectly() {
        // First call
        ReadOptionsBuilder afterFirst = builder.maxDepth(5);
        assertSame(builder, afterFirst, "First call should return the same builder");
        // Second call – should overwrite the first value
        ReadOptionsBuilder afterSecond = builder.maxDepth(20);
        assertSame(builder, afterSecond, "Second call should also return the same builder");
        // Build and verify the final value
        ReadOptions options = builder.build();
        assertEquals(20, options.getMaxDepth(), "After multiple maxDepth calls, the last supplied value should be stored");
    }

//     @Test
//     void maxDepth_chainsWithOtherBuilderMethods() {
//         // Chain setLocale (or any other builder method) with maxDepth
//         // assume this method exists on the builder
//         ReadOptions // assume this method exists on the builder
//         options = // assume this method exists on the builder
//         builder.setLocale(Locale.US).maxDepth(15).build();
//         // Verify both options are present
//         assertEquals(15, options.getMaxDepth(), "maxDepth should be correctly stored when chained with other builder methods");
//         // The ReadOptions interface is expected to expose getLocale(); if not, this line can be removed.
//         assertEquals(Locale.US, options.getLocale(), "Locale set before maxDepth should be retained in the built options");
//     }
}