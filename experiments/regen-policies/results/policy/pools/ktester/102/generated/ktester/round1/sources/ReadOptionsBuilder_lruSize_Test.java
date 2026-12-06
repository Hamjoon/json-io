package com.cedarsoftware.io;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.stream.Stream;
import org.junit.jupiter.params.provider.Arguments;

@ExtendWith(MockitoExtension.class)
class ReadOptionsBuilder_lruSize_Test {

    /**
     * The builder instance used in each test.
     */
    private ReadOptionsBuilder builder;

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh builder for every test to avoid state leakage.
        builder = new ReadOptionsBuilder();
    }

    @AfterEach
    void teardownAfterEach() {
        // Nothing to clean up after each test.
        builder = null;
    }

    /**
     * Provides a stream of arguments: the value passed to {@code lruSize},
     * and the expected value retrieved from {@link ReadOptions#getLruSize()}.
     */
    private static Stream<Arguments> singleLruSizeProvider() {
        return Stream.of(Arguments.of(500, 500, "normal positive value"), Arguments.of(0, 0, "zero is accepted"), Arguments.of(-1, -1, "negative value is stored as‑is"), Arguments.of(Integer.MAX_VALUE, Integer.MAX_VALUE, "maximum int value"), Arguments.of(Integer.MIN_VALUE, Integer.MIN_VALUE, "minimum int value"));
    }

    @Test
    void lruSize_setsValueAndReturnsBuilder() {
        // GIVEN
        int expectedLruSize = 42;
        // WHEN
        ReadOptionsBuilder returned = builder.lruSize(expectedLruSize);
        // THEN
        // The method should return the same builder instance (fluent API).
        assertSame(builder, returned, "lruSize should return the same builder instance");
        // Build the ReadOptions and verify the LRU size was stored correctly.
        ReadOptions options = builder.build();
        // The concrete implementation (DefaultReadOptions) exposes getLruSize().
        assertEquals(expectedLruSize, options.getLruSize(), "The LRU size should be set to the value provided to lruSize()");
    }

    @Test
    void lruSize_overwritesPreviousValue() {
        // GIVEN
        int firstValue = 10;
        int secondValue = 999;
        // WHEN
        builder.lruSize(firstValue);
        builder.lruSize(secondValue);
        ReadOptions options = builder.build();
        // THEN
        assertEquals(secondValue, options.getLruSize(), "A subsequent call to lruSize should overwrite the previous value");
    }

    @Test
    void lruSize_defaultWhenNotSet() {
        // GIVEN – a fresh builder with no lruSize call.
        // WHEN
        ReadOptions options = builder.build();
        // THEN
        // The default LRU size defined in DefaultReadOptions is 1000.
        assertEquals(1000, options.getLruSize(), "If lruSize is never called, the default value should be 1000");
    }

    @ParameterizedTest(name = "[{index}] lruSize({0}) → expected {1} ({2})")
    @MethodSource("singleLruSizeProvider")
    void lruSize_singleCall_storesCorrectValue(int input, int expected, String description) {
        // GIVEN – a fresh builder (handled by @BeforeEach)
        // WHEN – set the LRU size
        ReadOptionsBuilder returned = builder.lruSize(input);
        // THEN – the builder itself is returned (fluent API)
        assertSame(builder, returned, "lruSize should return the same builder instance for chaining");
        // Build the final ReadOptions and verify the stored value
        ReadOptions options = builder.build();
        assertEquals(expected, options.getLruSize(), "Stored LRU size should match the input value (" + description + ")");
    }

    @Test
    void lruSize_multipleCalls_lastValueWins() {
        // GIVEN
        int first = 100;
        int second = 200;
        // WHEN – invoke lruSize twice
        builder.lruSize(first);
        builder.lruSize(second);
        ReadOptions options = builder.build();
        // THEN – the second value overwrites the first
        assertEquals(second, options.getLruSize(), "A subsequent call to lruSize should overwrite the previous value");
    }

    @Test
    void lruSize_and_maxDepth_areIndependent_whenMaxDepthSetFirst() {
        // GIVEN
        int maxDepth = 10;
        int lru = 250;
        // WHEN – set maxDepth before lruSize
        builder.maxDepth(maxDepth);
        builder.lruSize(lru);
        ReadOptions options = builder.build();
        // THEN – both values are stored independently
        assertEquals(maxDepth, options.getMaxDepth(), "maxDepth should retain the value set before lruSize");
        assertEquals(lru, options.getLruSize(), "lruSize should retain its own value and not affect maxDepth");
    }

    @Test
    void lruSize_and_maxDepth_areIndependent_whenLruSizeSetFirst() {
        // GIVEN
        int lru = 350;
        int maxDepth = 20;
        // WHEN – set lruSize before maxDepth
        builder.lruSize(lru);
        builder.maxDepth(maxDepth);
        ReadOptions options = builder.build();
        // THEN – both values are stored independently
        assertEquals(lru, options.getLruSize(), "lruSize should retain its own value even when set before maxDepth");
        assertEquals(maxDepth, options.getMaxDepth(), "maxDepth should retain the later value and not overwrite lruSize");
    }
}