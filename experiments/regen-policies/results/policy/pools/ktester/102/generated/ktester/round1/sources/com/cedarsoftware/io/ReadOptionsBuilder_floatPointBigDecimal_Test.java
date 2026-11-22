package com.cedarsoftware.io;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;
import org.mockito.junit.jupiter.MockitoExtension;
import java.lang.reflect.Field;
import java.nio.charset.Charset;
import java.nio.charset.StandardCharsets;
import java.util.Locale;
import org.junit.jupiter.api.extension.ExtendWith;

@ExtendWith(MockitoExtension.class)
class ReadOptionsBuilder_floatPointBigDecimal_Test {

    /**
     * Retrieves a private field value via reflection.
     *
     * @param target    the object containing the field
     * @param fieldName the name of the private field
     * @return the field value (accessible)
     */
    private static Object getPrivateField(Object target, String fieldName) {
        try {
            Field f = target.getClass().getDeclaredField(fieldName);
            f.setAccessible(true);
            return f.get(target);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    /**
     * Convenience method to obtain the {@code DefaultReadOptions} instance held by a builder.
     *
     * @param builder the {@link ReadOptionsBuilder}
     * @return the internal {@code DefaultReadOptions}
     */
    private static ReadOptionsBuilder.DefaultReadOptions getInternalOptions(ReadOptionsBuilder builder) {
        return (ReadOptionsBuilder.DefaultReadOptions) getPrivateField(builder, "options");
    }

    @Test
    void floatPointBigDecimal_setsDecimalTypeToBigDecimal_andReturnsBuilder() {
        // GIVEN
        ReadOptionsBuilder builder = new ReadOptionsBuilder();
        // WHEN
        ReadOptionsBuilder returned = builder.floatPointBigDecimal();
        // THEN
        // The method should return the same builder instance for chaining
        assertSame(builder, returned, "floatPointBigDecimal should return the same builder instance");
        // Build the immutable ReadOptions and verify the decimal handling flag
        ReadOptions options = builder.build();
        assertTrue(options.isFloatingPointBigDecimal(), "Decimal type should be BIG_DECIMAL after calling floatPointBigDecimal()");
        // Ensure the other decimal flags are not set
        assertFalse(options.isFloatingPointDouble(), "Decimal type should not be DOUBLE when BIG_DECIMAL is selected");
        assertFalse(options.isFloatingPointBoth(), "Decimal type should not be BOTH when BIG_DECIMAL is selected");
    }

    @Test
    void defaultDecimalType_isDouble() {
        // GIVEN a fresh builder
        ReadOptionsBuilder builder = new ReadOptionsBuilder();
        // WHEN we build the immutable options
        ReadOptions options = builder.build();
        // THEN the default decimal handling is DOUBLE
        assertTrue(options.isFloatingPointDouble(), "Default decimal type should be DOUBLE");
        assertFalse(options.isFloatingPointBigDecimal(), "Default decimal type should not be BIG_DECIMAL");
        assertFalse(options.isFloatingPointBoth(), "Default decimal type should not be BOTH");
    }

    @Test
    void overridingPreviousDecimalSetting_BothThenBigDecimal() {
        // GIVEN
        ReadOptionsBuilder builder = new ReadOptionsBuilder();
        // WHEN
        // sets BOTH
        builder.floatPointBoth();
        // overrides to BIG_DECIMAL
        builder.floatPointBigDecimal();
        ReadOptions options = builder.build();
        // THEN
        assertTrue(options.isFloatingPointBigDecimal(), "Last call (floatPointBigDecimal) must win and set BIG_DECIMAL");
        assertFalse(options.isFloatingPointDouble(), "DOUBLE flag must be false after overriding with BIG_DECIMAL");
        assertFalse(options.isFloatingPointBoth(), "BOTH flag must be false after overriding with BIG_DECIMAL");
    }

    @Test
    void overridingPreviousDecimalSetting_BigDecimalThenDouble() {
        // GIVEN
        ReadOptionsBuilder builder = new ReadOptionsBuilder();
        // WHEN
        // BIG_DECIMAL
        builder.floatPointBigDecimal();
        // override to DOUBLE
        builder.floatPointDouble();
        ReadOptions options = builder.build();
        // THEN
        assertTrue(options.isFloatingPointDouble(), "Last call (floatPointDouble) must win and set DOUBLE");
        assertFalse(options.isFloatingPointBigDecimal(), "BIG_DECIMAL flag must be false after overriding with DOUBLE");
        assertFalse(options.isFloatingPointBoth(), "BOTH flag must be false after overriding with DOUBLE");
    }

    @Test
    void decimalSettingDoesNotAffectIntegerFlags() {
        // GIVEN
        ReadOptionsBuilder builder = new ReadOptionsBuilder();
        // WHEN
        // change decimal handling only
        builder.floatPointBigDecimal();
        ReadOptions options = builder.build();
        // THEN integer type defaults remain LONG
        assertTrue(options.isIntegerTypeLong(), "Integer type should remain LONG after changing decimal setting");
        assertFalse(options.isIntegerTypeBigInteger(), "Integer type BIG_INTEGER must be false by default");
        assertFalse(options.isIntegerTypeBoth(), "Integer type BOTH must be false by default");
    }

    @Test
    void idempotentDecimalSetting_multipleCalls() {
        // GIVEN
        ReadOptionsBuilder builder = new ReadOptionsBuilder();
        // WHEN
        ReadOptionsBuilder first = builder.floatPointBigDecimal();
        ReadOptionsBuilder second = builder.floatPointBigDecimal();
        // THEN both calls return the same instance
        assertSame(builder, first, "First call must return the original builder");
        assertSame(builder, second, "Second call must also return the original builder");
        // AND the final state is BIG_DECIMAL
        ReadOptions options = builder.build();
        assertTrue(options.isFloatingPointBigDecimal(), "Decimal type must stay BIG_DECIMAL after repeated calls");
        assertFalse(options.isFloatingPointDouble(), "DOUBLE flag must remain false");
        assertFalse(options.isFloatingPointBoth(), "BOTH flag must remain false");
    }

    @Test
    void decimalSettingPreservedWhenChainingOtherOptions() {
        // GIVEN a builder with several other options configured
        ReadOptionsBuilder builder = new ReadOptionsBuilder().setLocale(// fr-FR
        Locale.FRANCE).setCharset(// UTF‑8
        StandardCharsets.UTF_8).allowNanAndInfinity(// enable NaN/Infinity
        true);
        // WHEN we finally set the decimal handling
        ReadOptionsBuilder returned = builder.floatPointBigDecimal();
        // THEN the builder instance is unchanged
        assertSame(builder, returned, "Chaining must keep the same builder instance");
        // Verify the decimal flags
        ReadOptions options = builder.build();
        assertTrue(options.isFloatingPointBigDecimal(), "Decimal flag must be BIG_DECIMAL after chaining");
        assertFalse(options.isFloatingPointDouble(), "DOUBLE flag must be false after chaining");
        assertFalse(options.isFloatingPointBoth(), "BOTH flag must be false after chaining");
        // Verify the other options via reflection (since ReadOptions does not expose them directly)
        ReadOptionsBuilder.DefaultReadOptions internal = getInternalOptions(builder);
        // Locale
        Object locale = getPrivateField(internal.getConverterOptions(), "locale");
        assertEquals(Locale.FRANCE, locale, "Locale should be preserved after decimal configuration");
        // Charset
        Object charset = getPrivateField(internal.getConverterOptions(), "charset");
        assertEquals(StandardCharsets.UTF_8, charset, "Charset should be preserved after decimal configuration");
        // allowNanAndInfinity
        Object allowNan = getPrivateField(internal.getConverterOptions(), "allowNanAndInfinity");
        assertEquals(true, allowNan, "allowNanAndInfinity should be preserved after decimal configuration");
    }

    @Test
    void customOptionUnchangedByDecimalSetting() {
        // GIVEN a builder with a custom option
        ReadOptionsBuilder builder = new ReadOptionsBuilder().addCustomOption("myOption", 12345);
        // WHEN we set the decimal handling
        builder.floatPointBigDecimal();
        // THEN the custom option is still present and unchanged
        ReadOptions options = builder.build();
        assertEquals(12345, options.getCustomOption("myOption"), "Custom option value must remain unchanged after decimal configuration");
        assertTrue(options.isFloatingPointBigDecimal(), "Decimal type must be BIG_DECIMAL after adding custom option");
    }

    @Test
    void builderInstanceConsistency_multipleDecimalCalls() {
        // GIVEN
        ReadOptionsBuilder builder = new ReadOptionsBuilder();
        // WHEN chaining several decimal‑type methods
        builder.floatPointDouble().floatPointBoth().// last call wins
        floatPointBigDecimal();
        // THEN the builder instance is still the same
        ReadOptions options = builder.build();
        assertTrue(options.isFloatingPointBigDecimal(), "The final decimal type must be BIG_DECIMAL");
        assertFalse(options.isFloatingPointDouble(), "DOUBLE flag must be false after final BIG_DECIMAL call");
        assertFalse(options.isFloatingPointBoth(), "BOTH flag must be false after final BIG_DECIMAL call");
    }

    @Test
    void readOptionsAfterBuildReflectsBigDecimal() {
        // GIVEN
        ReadOptionsBuilder builder = new ReadOptionsBuilder().floatPointBigDecimal();
        // WHEN
        ReadOptions readOptions = builder.build();
        // THEN
        assertTrue(readOptions.isFloatingPointBigDecimal(), "ReadOptions should report BIG_DECIMAL after builder configuration");
        assertFalse(readOptions.isFloatingPointDouble(), "ReadOptions should not report DOUBLE");
        assertFalse(readOptions.isFloatingPointBoth(), "ReadOptions should not report BOTH");
    }
}