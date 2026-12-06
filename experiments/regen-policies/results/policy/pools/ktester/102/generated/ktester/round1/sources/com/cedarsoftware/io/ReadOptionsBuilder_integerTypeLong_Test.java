package com.cedarsoftware.io;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import java.lang.reflect.Field;
import java.nio.charset.StandardCharsets;
import java.util.Locale;

@ExtendWith(MockitoExtension.class)
class ReadOptionsBuilder_integerTypeLong_Test {

    private ReadOptionsBuilder builder;

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh builder for each test to avoid state leakage
        builder = new ReadOptionsBuilder();
    }

    @AfterEach
    void teardownAfterEach() {
        // Help GC and ensure no stray references remain
        builder = null;
    }

    @Test
    void integerTypeLong_setsIntegerOptionAndReturnsBuilder() {
        // GIVEN: a fresh ReadOptionsBuilder (already set up in @BeforeEach)
        // WHEN: the integerTypeLong() method is invoked
        ReadOptionsBuilder returned = builder.integerTypeLong();
        // THEN: the method should return the same builder instance (fluent API)
        assertSame(builder, returned, "integerTypeLong() should return the same builder for chaining");
        // AND: the built ReadOptions should report the integer type as LONG
        ReadOptions options = builder.build();
        assertTrue(options.isIntegerTypeLong(), "Integer type should be LONG after calling integerTypeLong()");
        assertFalse(options.isIntegerTypeBigInteger(), "Integer type should not be BIG_INTEGER after calling integerTypeLong()");
        assertFalse(options.isIntegerTypeBoth(), "Integer type should not be BOTH after calling integerTypeLong()");
    }

    @Test
    void integerTypeLong_overridesBigIntegerSetting() {
        // set to BIG_INTEGER first
        builder.integerTypeBigInteger();
        // now override
        builder.integerTypeLong();
        ReadOptions options = builder.build();
        assertTrue(options.isIntegerTypeLong(), "Integer type should be LONG after overriding BIG_INTEGER");
        assertFalse(options.isIntegerTypeBigInteger(), "BIG_INTEGER flag must be cleared");
        assertFalse(options.isIntegerTypeBoth(), "BOTH flag must be cleared");
    }

    @Test
    void integerTypeLong_overridesBothSetting() {
        // set to BOTH first
        builder.integerTypeBoth();
        // now override
        builder.integerTypeLong();
        ReadOptions options = builder.build();
        assertTrue(options.isIntegerTypeLong(), "Integer type should be LONG after overriding BOTH");
        assertFalse(options.isIntegerTypeBoth(), "BOTH flag must be cleared");
        assertFalse(options.isIntegerTypeBigInteger(), "BIG_INTEGER flag must be cleared");
    }

    @Test
    void integerTypeLong_idempotentWhenCalledMultipleTimes() {
        builder.integerTypeLong();
        // second call should not change state
        builder.integerTypeLong();
        ReadOptions options = builder.build();
        assertTrue(options.isIntegerTypeLong(), "Integer type remains LONG after repeated calls");
        assertFalse(options.isIntegerTypeBigInteger(), "BIG_INTEGER must stay false");
        assertFalse(options.isIntegerTypeBoth(), "BOTH must stay false");
    }

    @Test
    void integerTypeLong_fluentChainWithOtherOptions() {
        // Chain several builder calls
        ReadOptionsBuilder returned = builder.maxDepth(10).integerTypeLong().closeStream(false);
        assertSame(builder, returned, "Fluent chaining should return the original builder");
        ReadOptions options = builder.build();
        assertEquals(10, options.getMaxDepth(), "maxDepth should be preserved");
        assertFalse(options.isCloseStream(), "closeStream should be false after chaining");
        assertTrue(options.isIntegerTypeLong(), "Integer type should be LONG");
    }

    @Test
    void integerTypeLong_doesNotAffectDecimalOption() {
        builder.floatPointBigDecimal().integerTypeLong();
        ReadOptions options = builder.build();
        assertTrue(options.isFloatingPointBigDecimal(), "Decimal option must stay BIG_DECIMAL");
        assertTrue(options.isIntegerTypeLong(), "Integer type must be LONG");
        assertFalse(options.isIntegerTypeBigInteger(), "BIG_INTEGER must be false");
        assertFalse(options.isIntegerTypeBoth(), "BOTH must be false");
    }

    @Test
    void integerTypeLong_doesNotAffectAllowNanAndInfinity() {
        builder.allowNanAndInfinity(true).integerTypeLong();
        ReadOptions options = builder.build();
        assertTrue(options.isAllowNanAndInfinity(), "allowNanAndInfinity flag must stay true");
        assertTrue(options.isIntegerTypeLong(), "Integer type must be LONG");
    }

    @Test
    void integerTypeLong_preservesCustomOption() {
        builder.addCustomOption("myKey", 42).integerTypeLong();
        ReadOptions options = builder.build();
        assertEquals(42, options.getCustomOption("myKey"), "Custom option must be preserved");
        assertTrue(options.isIntegerTypeLong(), "Integer type must be LONG");
    }

    @Test
    void integerTypeLong_preservesMaxDepth() {
        builder.maxDepth(7).integerTypeLong();
        ReadOptions options = builder.build();
        assertEquals(7, options.getMaxDepth(), "maxDepth must remain unchanged");
        assertTrue(options.isIntegerTypeLong(), "Integer type must be LONG");
    }

    @Test
    void integerTypeLong_partOfLongFluentChain()throws Exception {
        ReadOptionsBuilder returned = builder.setLocale(Locale.GERMAN).setTrueCharacter('Y').integerTypeLong().setCharset(StandardCharsets.UTF_16);
        assertSame(builder, returned, "All chained calls should return the same builder");
        ReadOptions options = builder.build();
        // Use reflection to verify the values because the public getters are not part of the API.
        Field localeField = ReadOptions.class.getDeclaredField("locale");
        localeField.setAccessible(true);
        Locale locale = (Locale) localeField.get(options);
        assertEquals(Locale.GERMAN, locale, "Locale should be German");
        Field trueCharField = ReadOptions.class.getDeclaredField("trueCharacter");
        trueCharField.setAccessible(true);
        char trueChar = (char) trueCharField.get(options);
        assertEquals('Y', trueChar, "True character should be 'Y'");
        Field charsetField = ReadOptions.class.getDeclaredField("charset");
        charsetField.setAccessible(true);
        java.nio.charset.Charset charset = (java.nio.charset.Charset) charsetField.get(options);
        assertEquals(StandardCharsets.UTF_16, charset, "Charset should be UTF-16");
        assertTrue(options.isIntegerTypeLong(), "Integer type must be LONG");
    }

    @Test
    void integerTypeLong_throwsWhenInternalOptionsIsNull() throws Exception {
        // Corrupt the internal 'options' field via reflection
        Field optionsField = ReadOptionsBuilder.class.getDeclaredField("options");
        optionsField.setAccessible(true);
        optionsField.set(builder, null);
        // Expect a NullPointerException when the method dereferences the null field
        assertThrows(NullPointerException.class, () -> builder.integerTypeLong(), "Calling integerTypeLong() with a null internal options should throw NPE");
    }
}