package com.cedarsoftware.io;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.*;
import org.junit.jupiter.params.provider.*;
import java.util.stream.Stream;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class ReadOptionsBuilder_maxDepth_Test {

    /**
     * Builder instance created for each test.
     */
    private ReadOptionsBuilder builder;

    @BeforeEach
    void setupBeforeEach() {
        // Fresh builder for every test to avoid state leakage.
        builder = new ReadOptionsBuilder();
        builder = new ReadOptionsBuilder();
    }

    @AfterEach
    void teardownAfterEach() {
        // Help the GC and make the intent explicit.
        builder = null;
        builder = null;
    }

    private static Stream<Arguments> maxDepthValueProvider() {
        return Stream.of(// typical positive
        Arguments.of(500), // zero (disable checking)
        Arguments.of(0), // negative
        Arguments.of(-10), // extreme positive
        Arguments.of(Integer.MAX_VALUE), // extreme negative
        Arguments.of(Integer.MIN_VALUE), // far beyond default
        Arguments.of(1_000_000));
    }

    @Test
    @DisplayName("Default maxDepth should be 1000")
    void defaultMaxDepth_is1000() {
        ReadOptions options = new ReadOptionsBuilder().build();
        assertEquals(1000, options.getMaxDepth(), "The default maxDepth defined in DefaultReadOptions should be 1000");
    }

    @Test
    @DisplayName("maxDepth(int) sets the provided depth")
    void maxDepth_setsCustomValue() {
        int customDepth = 42;
        ReadOptions options = builder.maxDepth(customDepth).build();
        assertEquals(customDepth, options.getMaxDepth(), "maxDepth should store the value supplied to the builder");
    }

    @Test
    @DisplayName("maxDepth(int) accepts zero")
    void maxDepth_acceptsZero() {
        int customDepth = 0;
        ReadOptions options = builder.maxDepth(customDepth).build();
        assertEquals(customDepth, options.getMaxDepth(), "maxDepth should accept zero (used to disable depth checking)");
    }

    @Test
    @DisplayName("maxDepth(int) accepts negative values")
    void maxDepth_acceptsNegative() {
        int customDepth = -5;
        ReadOptions options = builder.maxDepth(customDepth).build();
        assertEquals(customDepth, options.getMaxDepth(), "maxDepth should store negative values even if they are not typical usage");
    }

    /* --------------------------------------------------------------------- */
    @ParameterizedTest(name = "{index} => depth={0}")
    @MethodSource("maxDepthValueProvider")
    @DisplayName("maxDepth(int) stores the supplied value")
    void maxDepth_storesSuppliedValue(int depth) {
        ReadOptions options = builder.maxDepth(depth).build();
        assertEquals(depth, options.getMaxDepth(), "maxDepth should store the value supplied to the builder");
    }

    /* --------------------------------------------------------------------- */
    @Test
    @DisplayName("maxDepth returns the same builder instance for chaining")
    void maxDepth_returnsSameBuilder() {
        ReadOptionsBuilder returned = builder.maxDepth(123);
        assertSame(builder, returned, "maxDepth should return 'this' to allow fluent chaining");
    }

    /* --------------------------------------------------------------------- */
    @Test
    @DisplayName("Second maxDepth call overrides the first")
    void maxDepth_overwritesPreviousValue() {
        ReadOptions options = builder.maxDepth(200).maxDepth(// overwrite
        400).build();
        assertEquals(400, options.getMaxDepth(), "The last maxDepth call should win");
    }

    /* --------------------------------------------------------------------- */
    @Test
    @DisplayName("Setting another option does not affect maxDepth")
    void maxDepth_doesNotAffectOtherOptions() {
        ReadOptions options = // another option
        builder.closeStream(false).maxDepth(250).build();
        assertAll(() -> assertEquals(250, options.getMaxDepth(), "maxDepth should be stored correctly"), () -> assertFalse(options.isCloseStream(), "closeStream flag set earlier must stay unchanged"));
    }

    /* --------------------------------------------------------------------- */
    @Test
    @DisplayName("Chaining multiple builder methods works correctly")
    void maxDepth_fluentChainingWithOtherMethods() {
        // Chain three methods; each must return the same builder instance.
        ReadOptionsBuilder chainResult = builder.maxDepth(300).closeStream(true).allowNanAndInfinity(true);
        assertSame(builder, chainResult, "All builder methods should return the same instance for chaining");
        ReadOptions options = builder.build();
        assertAll(() -> assertEquals(300, options.getMaxDepth(), "maxDepth should reflect the value set in the chain"), () -> assertTrue(options.isCloseStream(), "closeStream should be true as set in the chain"), () -> assertTrue(options.isAllowNanAndInfinity(), "allowNanAndInfinity should be true as set in the chain"));
    }
}