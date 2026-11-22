package com.cedarsoftware.io;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import java.lang.reflect.Field;
import java.time.ZonedDateTime;

class ReadOptionsBuilder_floatPointBoth_Test {

    private ReadOptionsBuilder builder;

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh builder for each test to avoid cross‑test contamination.
        builder = new ReadOptionsBuilder();
    }

    @Test
    void floatPointBoth_ShouldReturnSameBuilderInstance() {
        // Act
        ReadOptionsBuilder result = builder.floatPointBoth();
        // Assert – the builder should be returned to enable chaining.
        assertSame(builder, result, "floatPointBoth() must return the same builder instance");
    }

    @Test
    void floatPointBoth_ShouldConfigureDecimalTypeToBoth() {
        // Pre‑condition: default should NOT be BOTH.
        ReadOptions before = builder.build();
        assertFalse(before.isFloatingPointBoth(), "Before calling floatPointBoth(), the decimal type should not be BOTH");
        // Act
        builder.floatPointBoth();
        ReadOptions after = builder.build();
        // Assert – the decimal type must now be BOTH.
        assertTrue(after.isFloatingPointBoth(), "floatPointBoth() should set the decimal type to BOTH");
    }

    @Test
    void floatPointBoth_ShouldOverridePreviousDecimalSettings() {
        // Arrange – set a different decimal mode first.
        // sets to DOUBLE
        builder.floatPointDouble();
        ReadOptions intermediate = builder.build();
        assertTrue(intermediate.isFloatingPointDouble(), "Intermediate state should be DOUBLE");
        // Act – now set BOTH.
        builder.floatPointBoth();
        ReadOptions finalOptions = builder.build();
        // Assert – BOTH must win over the previous setting.
        assertTrue(finalOptions.isFloatingPointBoth(), "floatPointBoth() must override any previous decimal configuration");
        assertFalse(finalOptions.isFloatingPointDouble(), "After setting BOTH, isFloatingPointDouble() must be false");
    }

    @Test
    void floatPointBoth_DoesNotEnableOtherFloatingPointModes() {
        // Act
        builder.floatPointBoth();
        ReadOptions opts = builder.build();
        // Assert – only BOTH should be true.
        assertFalse(opts.isFloatingPointDouble(), "floatPointBoth() must not enable DOUBLE mode");
        assertFalse(opts.isFloatingPointBigDecimal(), "floatPointBoth() must not enable BIG_DECIMAL mode");
    }

    @Test
    void floatPointBoth_IsChainableAndIdempotent() {
        // Act – call twice
        ReadOptionsBuilder first = builder.floatPointBoth();
        ReadOptionsBuilder second = first.floatPointBoth();
        // Assert – both calls return the same instance
        assertSame(builder, first, "First call should return the original builder");
        assertSame(builder, second, "Second call should also return the original builder");
        // Verify the decimal type stays BOTH
        ReadOptions opts = builder.build();
        assertTrue(opts.isFloatingPointBoth(), "Decimal type should remain BOTH after repeated calls");
    }

    @Test
    void floatPointBoth_DoesNotAffectOtherDefaultOptions() {
        // Act
        builder.floatPointBoth();
        ReadOptions opts = builder.build();
        // Assert – a representative set of defaults remain unchanged
        assertFalse(opts.isAllowNanAndInfinity(), "allowNanAndInfinity should stay false by default");
        assertEquals(1000, opts.getMaxDepth(), "maxDepth should stay at its default value");
        assertTrue(opts.isCloseStream(), "closeStream should stay true by default");
        assertEquals(1000, opts.getLruSize(), "lruSize should stay at its default value");
        assertTrue(opts.isReturningJavaObjects(), "Default return type should be JAVA_OBJECTS");
        assertFalse(opts.isReturningJsonObjects(), "Default return type should not be JSON_OBJECTS");
        assertTrue(opts.isIntegerTypeLong(), "Default integer type should be LONG");
        // Ensure other floating‑point modes are still false (already tested elsewhere)
        assertFalse(opts.isFloatingPointDouble(), "DOUBLE mode should remain false");
        assertFalse(opts.isFloatingPointBigDecimal(), "BIG_DECIMAL mode should remain false");
    }

    @Test
    void floatPointBoth_CanBeOverriddenByLaterFloatingPointSetting() {
        // Arrange
        builder.floatPointBoth();
        // Act – later change to BIG_DECIMAL
        builder.floatPointBigDecimal();
        ReadOptions opts = builder.build();
        // Assert
        assertTrue(opts.isFloatingPointBigDecimal(), "After calling floatPointBigDecimal(), BIG_DECIMAL mode must be true");
        assertFalse(opts.isFloatingPointBoth(), "BOTH mode must be cleared after a later floating‑point configuration");
    }

    @Test
    void floatPointBoth_LeavesIntegerTypeUnchanged() {
        // Arrange – set integer handling to BIG_INTEGER first
        builder.integerTypeBigInteger();
        // Act
        builder.floatPointBoth();
        ReadOptions opts = builder.build();
        // Assert
        assertTrue(opts.isIntegerTypeBigInteger(), "Integer type BIG_INTEGER should remain after configuring floatPointBoth()");
        assertTrue(opts.isFloatingPointBoth(), "Decimal type should be BOTH");
    }

    @Test
    void floatPointBoth_PreservesCustomOptions() {
        // Arrange
        builder.addCustomOption("myKey", "myValue");
        // Act
        builder.floatPointBoth();
        ReadOptions opts = builder.build();
        // Assert
        assertEquals("myValue", opts.getCustomOption("myKey"), "Custom options must survive a call to floatPointBoth()");
    }

    @Test
    void floatPointBoth_DoesNotAffectNonReferenceableClassList() {
        // Arrange – mark ZonedDateTime as non‑referenceable
        builder.addNonReferenceableClass(ZonedDateTime.class);
        // Act
        builder.floatPointBoth();
        ReadOptions opts = builder.build();
        // Assert
        assertTrue(opts.isNonReferenceableClass(ZonedDateTime.class), "Non‑referenceable class list must be unchanged after floatPointBoth()");
    }

    @Test
    void floatPointBoth_ThrowsNullPointerExceptionWhenOptionsIsNull() throws Exception {
        // Use reflection to corrupt the internal 'options' field
        Field optionsField = ReadOptionsBuilder.class.getDeclaredField("options");
        optionsField.setAccessible(true);
        optionsField.set(builder, null);
        // Expect NPE when invoking the method
        assertThrows(NullPointerException.class, () -> builder.floatPointBoth(), "Calling floatPointBoth() with a null internal options field should throw NPE");
    }
}
