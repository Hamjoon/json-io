package com.cedarsoftware.io.reflect.filters.field;

import com.cedarsoftware.io.reflect.filters.FieldFilter;
import org.junit.Test;

import java.lang.reflect.Field;
import java.lang.reflect.Modifier;

import static org.junit.Assert.*;

public class ModifierMaskFilterTest {

    /**
     * Helper class containing fields with a wide variety of modifiers.
     */
    private static class Sample {
        public int publicField;
        private int privateField;
        protected static final int protectedStaticFinalField = 0;
        static volatile long staticVolatileField;
        final String finalField = "";
        transient double transientField;
    }

    /**
     * Verify that the constructor correctly stores the mask and that the filter
     * works for a simple, single‑bit mask (e.g., {@link Modifier#PUBLIC}).
     */
    @Test
    public void testFilterWithPublicMask() throws NoSuchFieldException {
        FieldFilter filter = new ModifierMaskFilter(Modifier.PUBLIC);

        Field publicField = Sample.class.getDeclaredField("publicField");
        Field privateField = Sample.class.getDeclaredField("privateField");

        assertTrue("public field should be accepted", filter.filter(publicField));
        assertFalse("private field should be rejected", filter.filter(privateField));
    }

    /**
     * Verify that the filter correctly matches when the mask contains several bits.
     * The mask used here is a combination of {@code STATIC} and {@code FINAL}.
     */
    @Test
    public void testFilterWithCombinedMask() throws NoSuchFieldException {
        int mask = Modifier.STATIC | Modifier.FINAL;
        FieldFilter filter = new ModifierMaskFilter(mask);

        Field staticFinalField = Sample.class.getDeclaredField("protectedStaticFinalField");
        Field staticVolatileField = Sample.class.getDeclaredField("staticVolatileField");
        Field finalField = Sample.class.getDeclaredField("finalField");

        // Field is both static and final → matches
        assertTrue("static & final field should be accepted", filter.filter(staticFinalField));

        // Field is static but not final → matches because mask requires any bit set
        assertTrue("static (non‑final) field should be accepted", filter.filter(staticVolatileField));

        // Field is final but not static → matches
        assertTrue("final (non‑static) field should be accepted", filter.filter(finalField));
    }

    /**
     * Edge case: a mask of zero should never match any field because
     * {@code (modifiers & 0)} is always zero.
     */
    @Test
    public void testFilterWithZeroMask() throws NoSuchFieldException {
        FieldFilter filter = new ModifierMaskFilter(0);

        for (Field f : Sample.class.getDeclaredFields()) {
            assertFalse("Zero mask must reject every field", filter.filter(f));
        }
    }

    /**
     * Edge case: a mask that contains bits not used by the Java language
     * (e.g., the high‑order bits). The filter should still behave correctly,
     * simply returning {@code false} because those bits are never set on a field.
     */
    @Test
    public void testFilterWithUnusedBitsMask() throws NoSuchFieldException {
        // 0x80000000 is the sign bit, not used by any Modifier constant.
        int unusedMask = 0x80000000;
        FieldFilter filter = new ModifierMaskFilter(unusedMask);

        for (Field f : Sample.class.getDeclaredFields()) {
            assertFalse("Mask with unused bits must reject every field", filter.filter(f));
        }
    }

    /**
     * Verify that the filter works for fields with the {@code TRANSIENT} modifier.
     */
    @Test
    public void testFilterWithTransientMask() throws NoSuchFieldException {
        FieldFilter filter = new ModifierMaskFilter(Modifier.TRANSIENT);
        Field transientField = Sample.class.getDeclaredField("transientField");
        Field publicField = Sample.class.getDeclaredField("publicField");

        assertTrue("Transient field should be accepted", filter.filter(transientField));
        assertFalse("Non‑transient field should be rejected", filter.filter(publicField));
    }

    /**
     * Ensure that the filter does not throw when passed a {@code null} field.
     * According to the contract of {@link FieldFilter}, callers are expected
     * to provide a non‑null {@code Field}, but the implementation should still
     * behave predictably (i.e., throw {@link NullPointerException}).
     */
    @Test(expected = NullPointerException.class)
    public void testFilterWithNullFieldThrows() {
        FieldFilter filter = new ModifierMaskFilter(Modifier.PUBLIC);
        filter.filter(null);
    }
}
