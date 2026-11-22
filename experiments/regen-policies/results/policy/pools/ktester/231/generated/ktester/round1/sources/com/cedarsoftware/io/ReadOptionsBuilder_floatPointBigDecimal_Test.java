package com.cedarsoftware.io;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.stream.Stream;
import java.util.function.Consumer;
import static org.assertj.core.api.Assertions.*;
import org.junit.jupiter.params.provider.Arguments;

class ReadOptionsBuilder_floatPointBigDecimal_Test {

    private static Stream<Arguments> provideFloatingPointOverrideScenarios() {
        return Stream.of(Arguments.of("floatPointDouble() then floatPointBigDecimal()", (Consumer<ReadOptionsBuilder>) b -> b.floatPointDouble().floatPointBigDecimal()), Arguments.of("floatPointBoth() then floatPointBigDecimal()", (Consumer<ReadOptionsBuilder>) b -> b.floatPointBoth().floatPointBigDecimal()), Arguments.of("floatPointDouble() → floatPointBoth() → floatPointBigDecimal()", (Consumer<ReadOptionsBuilder>) b -> b.floatPointDouble().floatPointBoth().floatPointBigDecimal()));
    }

    private static Stream<Arguments> provideIdempotentScenarios() {
        return Stream.of(Arguments.of("BIG_DECIMAL → DOUBLE → BIG_DECIMAL", (Consumer<ReadOptionsBuilder>) b -> b.floatPointBigDecimal().floatPointDouble().floatPointBigDecimal()), Arguments.of("Three consecutive BIG_DECIMAL calls", (Consumer<ReadOptionsBuilder>) b -> b.floatPointBigDecimal().floatPointBigDecimal().floatPointBigDecimal()));
    }

    @Test
    void floatPointBigDecimal_setsDecimalTypeToBigDecimal() {
        // given
        ReadOptionsBuilder builder = new ReadOptionsBuilder();
        // when
        ReadOptions options = builder.floatPointBigDecimal().build();
        // then
        assertTrue(options.isFloatingPointBigDecimal(), "floatPointBigDecimal() should configure the builder to use BIG_DECIMAL");
        assertFalse(options.isFloatingPointDouble(), "Decimal type should not be DOUBLE after calling floatPointBigDecimal()");
        assertFalse(options.isFloatingPointBoth(), "Decimal type should not be BOTH after calling floatPointBigDecimal()");
    }

    @Test
    void floatPointBigDecimal_overwritesPreviousFloatingPointSetting() {
        // given a builder that first selects DOUBLE
        ReadOptionsBuilder builder = new ReadOptionsBuilder().floatPointDouble();
        // when we change the setting to BIG_DECIMAL
        ReadOptions options = builder.floatPointBigDecimal().build();
        // then the final configuration must be BIG_DECIMAL
        assertTrue(options.isFloatingPointBigDecimal(), "Calling floatPointBigDecimal() after another floating‑point setting must override it");
        assertFalse(options.isFloatingPointDouble(), "Previous DOUBLE setting must be cleared");
        assertFalse(options.isFloatingPointBoth(), "Previous BOTH setting must be cleared");
    }

    @Test
    void floatPointBigDecimal_isChainableWithOtherBuilderMethods() {
        // given a builder with several chained calls
        ReadOptions options = new ReadOptionsBuilder().floatPointBigDecimal().maxDepth(10).lruSize(5).build();
        // then verify that all unrelated settings are still applied
        assertThat(options.getMaxDepth()).isEqualTo(10);
        assertThat(options.getLruSize()).isEqualTo(5);
        // and the floating‑point setting remains BIG_DECIMAL
        assertTrue(options.isFloatingPointBigDecimal());
    }

    /* -------------------------------------------------------------
     *  Default behaviour
     * ------------------------------------------------------------- */
    @Test
    void defaultBuilder_hasDoubleDecimalHandling() {
        // given a fresh builder
        ReadOptionsBuilder builder = new ReadOptionsBuilder();
        // when we build without touching floating‑point configuration
        ReadOptions options = builder.build();
        // then the defaults are DOUBLE (the library default)
        assertTrue(options.isFloatingPointDouble(), "Default decimal handling should be DOUBLE");
        assertFalse(options.isFloatingPointBigDecimal(), "Default BIG_DECIMAL flag must be false");
        assertFalse(options.isFloatingPointBoth(), "Default BOTH flag must be false");
    }

    @Test
    void floatPointBigDecimal_returnsSameBuilderInstance() {
        ReadOptionsBuilder builder = new ReadOptionsBuilder();
        ReadOptionsBuilder returned = builder.floatPointBigDecimal();
        assertSame(builder, returned, "floatPointBigDecimal() must return the same builder to allow fluent chaining");
    }

    /* -------------------------------------------------------------
     *  Idempotence of repeated calls
     * ------------------------------------------------------------- */
    @ParameterizedTest(name = "{index}: {0}")
    @MethodSource("provideIdempotentScenarios")
    void floatPointBigDecimal_isIdempotent(String description, Consumer<ReadOptionsBuilder> config) {
        // given
        ReadOptionsBuilder builder = new ReadOptionsBuilder();
        config.accept(builder);
        // when
        ReadOptions options = builder.build();
        // then
        assertTrue(options.isFloatingPointBigDecimal(), "After idempotent sequence, BIG_DECIMAL must be true");
        assertFalse(options.isFloatingPointDouble(), "DOUBLE flag must be false after idempotent sequence");
        assertFalse(options.isFloatingPointBoth(), "BOTH flag must be false after idempotent sequence");
    }

    /* -------------------------------------------------------------
     *  Unrelated options remain unchanged
     * ------------------------------------------------------------- */
    @Test
    void floatPointBigDecimal_doesNotAffectLruSize() {
        ReadOptionsBuilder builder = new ReadOptionsBuilder().lruSize(// unrelated option
        2000).floatPointBigDecimal();
        ReadOptions options = builder.build();
        assertTrue(options.isFloatingPointBigDecimal(), "BIG_DECIMAL flag must be true");
        assertEquals(2000, options.getLruSize(), "LRU size must stay at the value set before floatPointBigDecimal()");
    }

    @Test
    void floatPointBigDecimal_doesNotAffectCustomOption() {
        ReadOptionsBuilder builder = new ReadOptionsBuilder().addCustomOption("myKey", "myValue").floatPointBigDecimal();
        ReadOptions options = builder.build();
        assertTrue(options.isFloatingPointBigDecimal(), "BIG_DECIMAL flag must be true");
        assertEquals("myValue", options.getCustomOption("myKey"), "Custom option added before floatPointBigDecimal() must be preserved");
    }

    @Test
    void floatPointBigDecimal_doesNotResetAllowNanAndInfinity() {
        ReadOptionsBuilder builder = new ReadOptionsBuilder().allowNanAndInfinity(true).floatPointBigDecimal();
        ReadOptions options = builder.build();
        assertTrue(options.isFloatingPointBigDecimal(), "BIG_DECIMAL flag must be true");
        assertTrue(options.isAllowNanAndInfinity(), "allowNanAndInfinity flag must stay true after calling floatPointBigDecimal()");
    }
}