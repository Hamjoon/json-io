package com.cedarsoftware.io;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.assertj.core.api.Assertions.assertThat;
import java.util.Locale;

@ExtendWith(MockitoExtension.class)
class ReadOptionsBuilder_floatPointDouble_Test {

    @Test
    void testFloatPointDoubleSetsDecimalTypeToDouble() {
        // Given: a new builder with the floatPointDouble configuration applied
        ReadOptions options = new ReadOptionsBuilder().floatPointDouble().build();
        // Then: the resulting ReadOptions reports Double as the decimal type
        assertThat(options.isFloatingPointDouble()).isTrue();
        // And: the other decimal type flags are false
        assertThat(options.isFloatingPointBigDecimal()).isFalse();
        assertThat(options.isFloatingPointBoth()).isFalse();
    }

    /**
     * Verify that the builder returns itself, enabling method chaining.
     */
    @Test
    void testFloatPointDoubleReturnsBuilderInstance() {
        ReadOptionsBuilder builder = new ReadOptionsBuilder();
        ReadOptionsBuilder returned = builder.floatPointDouble();
        assertThat(returned).isSameAs(builder);
    }

    /**
     * A previous BIG_DECIMAL setting must be overridden by floatPointDouble().
     */
    @Test
    void testFloatPointDoubleOverridesBigDecimal() {
        ReadOptions options = new ReadOptionsBuilder().// set to BIG_DECIMAL first
        floatPointBigDecimal().// then override
        floatPointDouble().build();
        assertThat(options.isFloatingPointDouble()).isTrue();
        assertThat(options.isFloatingPointBigDecimal()).isFalse();
        assertThat(options.isFloatingPointBoth()).isFalse();
    }

    /**
     * A previous BOTH setting must be overridden by floatPointDouble().
     */
    @Test
    void testFloatPointDoubleOverridesBoth() {
        ReadOptions options = new ReadOptionsBuilder().// set to BOTH first
        floatPointBoth().// then override
        floatPointDouble().build();
        assertThat(options.isFloatingPointDouble()).isTrue();
        assertThat(options.isFloatingPointBigDecimal()).isFalse();
        assertThat(options.isFloatingPointBoth()).isFalse();
    }

    /**
     * Calling floatPointDouble() twice must leave the builder in the same state (idempotent).
     */
    @Test
    void testFloatPointDoubleIdempotent() {
        ReadOptionsBuilder builder = new ReadOptionsBuilder().floatPointDouble().// second call
        floatPointDouble();
        ReadOptions options = builder.build();
        assertThat(options.isFloatingPointDouble()).isTrue();
        assertThat(options.isFloatingPointBigDecimal()).isFalse();
        assertThat(options.isFloatingPointBoth()).isFalse();
    }

    /**
     * Integer handling must remain unchanged after invoking floatPointDouble().
     */
    @Test
    void testFloatPointDoubleDoesNotAffectIntegerHandling() {
        ReadOptions options = new ReadOptionsBuilder().// set integer handling to BIG_INTEGER
        integerTypeBigInteger().// change decimal handling only
        floatPointDouble().build();
        // unchanged
        assertThat(options.isIntegerTypeBigInteger()).isTrue();
        // decimal is DOUBLE
        assertThat(options.isFloatingPointDouble()).isTrue();
    }

    /**
     * Prior configuration of allowNanAndInfinity must be preserved.
     */
    @Test
    void testFloatPointDoublePreservesAllowNanAndInfinity() {
        ReadOptions options = new ReadOptionsBuilder().allowNanAndInfinity(true).floatPointDouble().build();
        // preserved
        assertThat(options.isAllowNanAndInfinity()).isTrue();
        // decimal is DOUBLE
        assertThat(options.isFloatingPointDouble()).isTrue();
    }

    /**
     * Custom options added before floatPointDouble() must remain intact.
     */
    @Test
    void testFloatPointDoublePreservesCustomOption() {
        ReadOptions options = new ReadOptionsBuilder().addCustomOption("myKey", 123).floatPointDouble().build();
        assertThat(options.getCustomOption("myKey")).isEqualTo(123);
        assertThat(options.isFloatingPointDouble()).isTrue();
    }

    /**
     * A chain of unrelated configuration calls must not be disturbed by floatPointDouble().
     */
    @Test
    void testFloatPointDoublePreservesOtherSettings() {
        ReadOptionsBuilder builder = new ReadOptionsBuilder().aliasTypeName(String.class, // add an alias for java.lang.String
        "Str").maxDepth(// set max depth
        10).setLocale(// set locale (no getter, just ensure no exception)
        Locale.US).// the method under test
        floatPointDouble();
        ReadOptions options = builder.build();
        // Verify decimal handling
        assertThat(options.isFloatingPointDouble()).isTrue();
        assertThat(options.isFloatingPointBigDecimal()).isFalse();
        assertThat(options.isFloatingPointBoth()).isFalse();
        // Verify that the alias mapping is still present
        assertThat(options.getTypeNameAlias("java.lang.String")).isEqualTo("Str");
        // Verify maxDepth retained
        assertThat(options.getMaxDepth()).isEqualTo(10);
    }

    /**
     * Verify that the builder instance returned after floatPointDouble() is the same as before.
     */
    @Test
    void testFloatPointDoubleReturnsSameBuilderAfterOtherCalls() {
        ReadOptionsBuilder builder = new ReadOptionsBuilder().maxDepth(5).floatPointDouble();
        // The returned builder must be the same instance
        assertThat(builder.floatPointDouble()).isSameAs(builder);
    }
}
