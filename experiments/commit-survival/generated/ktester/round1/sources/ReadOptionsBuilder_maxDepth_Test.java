package com.cedarsoftware.io;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.*;
import java.util.stream.Stream;

class ReadOptionsBuilder_maxDepth_Test {

    private ReadOptionsBuilder builder;

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh builder for each test case
        builder = new ReadOptionsBuilder();
    }

    private static Stream<Arguments> basicAndEdgeCases() {
        return Stream.of(// 1. default value – builder identity unchanged
        Arguments.of(new Object[] { "maxDepth", 1000 }, 1000, null, null), // 2. zero value – accepted without validation
        Arguments.of(new Object[] { "maxDepth", 0 }, 0, null, null), // 3. negative value – accepted without validation
        Arguments.of(new Object[] { "maxDepth", -5 }, -5, null, null), // 4. maximum int value – no overflow/truncation
        Arguments.of(new Object[] { "maxDepth", Integer.MAX_VALUE }, Integer.MAX_VALUE, null, null), // 5. fluent chaining with another option
        Arguments.of(new Object[] { "maxDepth", 42, "allowNanAndInfinity", true }, 42, true, null));
    }

    private static Stream<Arguments> additionalScenarios() {
        return Stream.of(// 1. Integer.MIN_VALUE – smallest possible int
        Arguments.of(new Object[] { "maxDepth", Integer.MIN_VALUE }, Integer.MIN_VALUE, null, null), // 2. Smallest positive depth (1)
        Arguments.of(new Object[] { "maxDepth", 1 }, 1, null, null), // 3. Large but not maximal depth (1_000_000)
        Arguments.of(new Object[] { "maxDepth", 1_000_000 }, 1_000_000, null, null), // 4. Two successive maxDepth calls – later overwrites earlier
        Arguments.of(new Object[] { "maxDepth", 10, "maxDepth", 20 }, 20, null, null), // 5. maxDepth followed by another fluent option
        Arguments.of(new Object[] { "maxDepth", 55, "allowNanAndInfinity", true }, 55, true, null), // 6. Isolation test – ensure LRU size stays default (1000)
        Arguments.of(new Object[] { "maxDepth", 77 }, 77, null, 1000));
    }

    @Test
    void maxDepth_setsValueCorrectly() {
        // given
        int expectedDepth = 250;
        // when
        ReadOptions options = builder.maxDepth(expectedDepth).build();
        // then
        assertEquals(expectedDepth, options.getMaxDepth(), "ReadOptions should report the maxDepth that was set via the builder");
    }

    @Test
    void maxDepth_defaultIsOneThousand() {
        // when
        ReadOptions options = builder.build();
        // then
        assertEquals(1000, options.getMaxDepth(), "Default maxDepth should be 1000 as defined in DefaultReadOptions");
    }

    @Test
    void maxDepth_isChainable() {
        // given
        int firstDepth = 10;
        int secondDepth = 20;
        // when
        ReadOptions options = builder.maxDepth(firstDepth).maxDepth(// overwrite previous value
        secondDepth).build();
        // then
        assertEquals(secondDepth, options.getMaxDepth(), "The second call to maxDepth should overwrite the first one");
    }

    @Test
    void maxDepth_allowsZeroAndNegativeValues() {
        // Zero
        ReadOptions zeroOptions = builder.maxDepth(0).build();
        assertEquals(0, zeroOptions.getMaxDepth(), "Zero should be accepted as a valid maxDepth value");
        // Negative
        ReadOptions negativeOptions = builder.maxDepth(-5).build();
        assertEquals(-5, negativeOptions.getMaxDepth(), "Negative values should be accepted (validation is not performed in the builder)");
    }

    /* --------------------------------------------------------------------- */
    @ParameterizedTest(name = "[{index}] maxDepth={0}{1}")
    @MethodSource("basicAndEdgeCases")
    void maxDepth_basicAndEdgeCases(Object[] params, int expectedDepth, Boolean expectedAllowNan, Integer expectedLruSize) {
        // apply each configuration step, asserting fluent return
        ReadOptionsBuilder current = builder;
        for (int i = 0; i < params.length; i += 2) {
            String param = (String) params[i];
            Object value = params[i + 1];
            ReadOptionsBuilder after;
            switch(param) {
                case "maxDepth":
                    after = current.maxDepth((Integer) value);
                    break;
                case "allowNanAndInfinity":
                    after = current.allowNanAndInfinity((Boolean) value);
                    break;
                default:
                    throw new IllegalArgumentException("Unsupported parameter: " + param);
            }
            assertSame(current, after, "Builder must return the same instance after setting " + param);
        }
        // build and verify expectations
        ReadOptions options = builder.build();
        assertEquals(expectedDepth, options.getMaxDepth(), "maxDepth should be stored and returned correctly");
        if (expectedAllowNan != null) {
            assertEquals(expectedAllowNan, options.isAllowNanAndInfinity(), "allowNanAndInfinity flag should reflect the configuration");
        }
        if (expectedLruSize != null) {
            assertEquals(expectedLruSize.intValue(), options.getLruSize(), "Changing maxDepth must not affect unrelated options such as LRU size");
        }
    }

    /* --------------------------------------------------------------------- */
    @ParameterizedTest(name = "[{index}] maxDepth={0}{1}")
    @MethodSource("additionalScenarios")
    void maxDepth_additionalScenarios(Object[] params, int expectedDepth, Boolean expectedAllowNan, Integer expectedLruSize) {
        // identical logic to the first parameterized test
        ReadOptionsBuilder current = builder;
        for (int i = 0; i < params.length; i += 2) {
            String param = (String) params[i];
            Object value = params[i + 1];
            ReadOptionsBuilder after;
            switch(param) {
                case "maxDepth":
                    after = current.maxDepth((Integer) value);
                    break;
                case "allowNanAndInfinity":
                    after = current.allowNanAndInfinity((Boolean) value);
                    break;
                default:
                    throw new IllegalArgumentException("Unsupported parameter: " + param);
            }
            assertSame(current, after, "Builder must return the same instance after setting " + param);
        }
        ReadOptions options = builder.build();
        assertEquals(expectedDepth, options.getMaxDepth(), "maxDepth should be stored and returned correctly");
        if (expectedAllowNan != null) {
            assertEquals(expectedAllowNan, options.isAllowNanAndInfinity(), "allowNanAndInfinity flag should reflect the configuration");
        }
        if (expectedLruSize != null) {
            assertEquals(expectedLruSize.intValue(), options.getLruSize(), "Changing maxDepth must not affect unrelated options such as LRU size");
        }
    }
}
