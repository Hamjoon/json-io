package com.cedarsoftware.io;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import java.nio.charset.Charset;
import java.nio.charset.StandardCharsets;
import java.util.Locale;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import java.lang.reflect.Field;

@ExtendWith(MockitoExtension.class)
class ReadOptionsBuilder_integerTypeBoth_Test {

    @Test
    void testIntegerTypeBothSetsBothAndOverridesPreviousSettings() {
        // default builder – LONG is the default integer type
        ReadOptions defaultOptions = new ReadOptionsBuilder().build();
        assertTrue(defaultOptions.isIntegerTypeLong(), "Default integer type should be LONG");
        assertFalse(defaultOptions.isIntegerTypeBigInteger(), "Default integer type should not be BIG_INTEGER");
        assertFalse(defaultOptions.isIntegerTypeBoth(), "Default integer type should not be BOTH");
        // Builder that first sets LONG explicitly, then BOTH – BOTH must win
        ReadOptionsBuilder builder = new ReadOptionsBuilder().integerTypeLong().integerTypeBoth();
        // fluent contract – the same builder instance is returned
        assertSame(builder, builder.integerTypeBoth(), "integerTypeBoth() must return the same builder instance for fluent chaining");
        ReadOptions bothOptions = builder.build();
        assertTrue(bothOptions.isIntegerTypeBoth(), "integerTypeBoth() should enable BOTH mode");
        assertFalse(bothOptions.isIntegerTypeLong(), "BOTH mode should disable LONG mode");
        assertFalse(bothOptions.isIntegerTypeBigInteger(), "BOTH mode should disable BIG_INTEGER mode");
    }

    @Test
    void testIntegerTypeBothDirectlyFromFreshBuilder() {
        ReadOptions options = new ReadOptionsBuilder().integerTypeBoth().build();
        assertTrue(options.isIntegerTypeBoth(), "integerTypeBoth() should set integer type to BOTH");
        assertFalse(options.isIntegerTypeLong(), "When BOTH is set, LONG should be false");
        assertFalse(options.isIntegerTypeBigInteger(), "When BOTH is set, BIG_INTEGER should be false");
    }

    /**
     * Calling {@code integerTypeBoth()} twice must leave the state unchanged (still BOTH)
     * and must not throw any exception.
     */
    @Test
    void testIntegerTypeBothIdempotent() {
        ReadOptionsBuilder builder = // second call – should be a no‑op
        new ReadOptionsBuilder().integerTypeBoth().integerTypeBoth();
        ReadOptions options = builder.build();
        assertTrue(options.isIntegerTypeBoth(), "Second call to integerTypeBoth() must keep BOTH mode");
        assertFalse(options.isIntegerTypeLong(), "LONG must remain false after second call");
        assertFalse(options.isIntegerTypeBigInteger(), "BIG_INTEGER must remain false after second call");
    }

    /**
     * Ensure that invoking {@code integerTypeBoth()} does not affect the unrelated
     * {@code allowNanAndInfinity} flag – it should stay at its default value (false).
     */
    @Test
    void testIntegerTypeBothDoesNotAffectAllowNanAndInfinityDefault() {
        ReadOptions options = new ReadOptionsBuilder().integerTypeBoth().build();
        assertFalse(options.isAllowNanAndInfinity(), "integerTypeBoth() must not change the default allowNanAndInfinity flag (should be false)");
    }

    /**
     * When unrelated options are set before calling {@code integerTypeBoth()},
     * those options must retain their values after the call.
     */
    @Test
    void testIntegerTypeBothWithUnrelatedOptionsUnchanged() {
        Locale france = Locale.FRANCE;
        Charset utf16 = StandardCharsets.UTF_16;
        ReadOptions options = new ReadOptionsBuilder().allowNanAndInfinity(// unrelated boolean option
        true).setLocale(// unrelated locale option
        france).setCharset(// unrelated charset option
        utf16).// option under test
        integerTypeBoth().build();
        // integer‑type expectations
        assertTrue(options.isIntegerTypeBoth(), "integerTypeBoth() must set BOTH mode");
        assertFalse(options.isIntegerTypeLong(), "LONG must be false when BOTH is set");
        assertFalse(options.isIntegerTypeBigInteger(), "BIG_INTEGER must be false when BOTH is set");
        // unrelated options must stay as configured
        assertTrue(options.isAllowNanAndInfinity(), "allowNanAndInfinity should remain true");
        assertEquals(france, getField(options, "locale"), "Locale should remain as set before integerTypeBoth()");
        assertEquals(utf16, getField(options, "charset"), "Charset should remain as set before integerTypeBoth()");
    }

    /**
     * Verify that a previously built {@link ReadOptions} instance is immutable with respect
     * to later builder modifications.
     */
    @Test
    void testIntegerTypeBothAfterPreviousBuildDoesNotAffectEarlierReadOptions() {
        ReadOptionsBuilder builder = new ReadOptionsBuilder().// set LONG explicitly
        integerTypeLong();
        // First build – should reflect LONG
        ReadOptions firstReadOptions = builder.build();
        assertTrue(firstReadOptions.isIntegerTypeLong(), "First ReadOptions must report LONG");
        assertFalse(firstReadOptions.isIntegerTypeBoth(), "First ReadOptions must not report BOTH");
        // Change the builder and build again
        ReadOptions secondReadOptions = builder.integerTypeBoth().build();
        // Second build – must report BOTH
        assertTrue(secondReadOptions.isIntegerTypeBoth(), "Second ReadOptions must report BOTH after integerTypeBoth() call");
        assertFalse(secondReadOptions.isIntegerTypeLong(), "Second ReadOptions must not report LONG after integerTypeBoth()");
        assertFalse(secondReadOptions.isIntegerTypeBigInteger(), "Second ReadOptions must not report BIG_INTEGER after integerTypeBoth()");
        // Ensure the first instance is unchanged
        assertTrue(firstReadOptions.isIntegerTypeLong(), "First ReadOptions must still report LONG after builder was modified");
        assertFalse(firstReadOptions.isIntegerTypeBoth(), "First ReadOptions must still report BOTH == false after builder was modified");
    }

    /**
     * Setting {@code integerTypeBigInteger()} first and then {@code integerTypeBoth()}
     * must result in BOTH mode, overriding BIG_INTEGER.
     */
    @Test
    void testIntegerTypeBothAfterBigIntegerOverridesPreviousSetting() {
        ReadOptions options = new ReadOptionsBuilder().integerTypeBigInteger().integerTypeBoth().build();
        assertTrue(options.isIntegerTypeBoth(), "integerTypeBoth() must override BIG_INTEGER and set BOTH");
        assertFalse(options.isIntegerTypeLong(), "LONG must be false when BOTH is set");
        assertFalse(options.isIntegerTypeBigInteger(), "BIG_INTEGER must be false when BOTH is set");
    }

    /**
     * Fluent chaining test – ensure that {@code integerTypeBoth()} can be chained
     * with another builder method without interfering with the other option.
     */
    @Test
    void testFluentChainingWithAllowNanAndInfinity() {
        ReadOptions options = new ReadOptionsBuilder().integerTypeBoth().allowNanAndInfinity(// chain after integerTypeBoth()
        true).build();
        assertTrue(options.isIntegerTypeBoth(), "integerTypeBoth() must set BOTH mode");
        assertFalse(options.isIntegerTypeLong(), "LONG must be false when BOTH is set");
        assertFalse(options.isIntegerTypeBigInteger(), "BIG_INTEGER must be false when BOTH is set");
        assertTrue(options.isAllowNanAndInfinity(), "allowNanAndInfinity(true) must be respected after chaining");
    }

    /**
     * Helper that uses reflection to read a private field from {@link ReadOptions}.
     *
     * @param obj  the ReadOptions instance
     * @param name the field name
     * @return the field value
     */
    @SuppressWarnings("unchecked")
    private static <T> T getField(Object obj, String name) {
        try {
            Field f = obj.getClass().getDeclaredField(name);
            f.setAccessible(true);
            return (T) f.get(obj);
        } catch (Exception e) {
            throw new RuntimeException("Unable to access field '" + name + "' on " + obj.getClass(), e);
        }
    }
}
