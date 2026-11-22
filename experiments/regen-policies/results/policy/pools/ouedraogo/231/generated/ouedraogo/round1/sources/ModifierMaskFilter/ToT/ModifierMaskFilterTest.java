package com.cedarsoftware.io.reflect.filters.field;

import com.cedarsoftware.io.reflect.filters.FieldFilter;
import org.junit.Test;

import java.lang.reflect.Field;
import java.lang.reflect.Modifier;

import static org.junit.Assert.*;

public class ModifierMaskFilterTest {

    /**
     * Helper class containing fields with a variety of Java modifiers.
     */
    private static class Dummy {
        public int publicField;
        private int privateField;
        protected static int protectedStaticField;
        public static final int PUBLIC_STATIC_FINAL = 42;
        volatile long volatileField;
        transient String transientField;
    }

    /**
     * Verify that a mask matching the PUBLIC modifier filters only fields that are public.
     */
    @Test
    public void testPublicModifierMask() throws NoSuchFieldException {
        FieldFilter filter = new ModifierMaskFilter(Modifier.PUBLIC);

        Field publicField = Dummy.class.getDeclaredField("publicField");
        Field privateField = Dummy.class.getDeclaredField("privateField");
        Field protectedStaticField = Dummy.class.getDeclaredField("protectedStaticField");
        Field publicStaticFinal = Dummy.class.getDeclaredField("PUBLIC_STATIC_FINAL");

        assertTrue("publicField should be accepted", filter.filter(publicField));
        assertFalse("privateField should be rejected", filter.filter(privateField));
        assertFalse("protectedStaticField should be rejected", filter.filter(protectedStaticField));
        assertTrue("PUBLIC_STATIC_FINAL should be accepted (public)", filter.filter(publicStaticFinal));
    }

    /**
     * Verify that a mask matching the STATIC modifier filters only static fields.
     */
    @Test
    public void testStaticModifierMask() throws NoSuchFieldException {
        FieldFilter filter = new ModifierMaskFilter(Modifier.STATIC);

        Field protectedStaticField = Dummy.class.getDeclaredField("protectedStaticField");
        Field publicStaticFinal = Dummy.class.getDeclaredField("PUBLIC_STATIC_FINAL");
        Field publicField = Dummy.class.getDeclaredField("publicField");

        assertTrue("protectedStaticField should be accepted (static)", filter.filter(protectedStaticField));
        assertTrue("PUBLIC_STATIC_FINAL should be accepted (static)", filter.filter(publicStaticFinal));
        assertFalse("publicField should be rejected (non‑static)", filter.filter(publicField));
    }

    /**
     * Verify that combining masks (e.g., PUBLIC | STATIC) works as an OR operation.
     */
    @Test
    public void testCombinedMaskPublicOrStatic() throws NoSuchFieldException {
        int mask = Modifier.PUBLIC | Modifier.STATIC;
        FieldFilter filter = new ModifierMaskFilter(mask);

        Field publicField = Dummy.class.getDeclaredField("publicField");            // PUBLIC
        Field protectedStaticField = Dummy.class.getDeclaredField("protectedStaticField"); // STATIC
        Field privateField = Dummy.class.getDeclaredField("privateField");          // neither

        assertTrue("publicField (PUBLIC) should be accepted", filter.filter(publicField));
        assertTrue("protectedStaticField (STATIC) should be accepted", filter.filter(protectedStaticField));
        assertFalse("privateField (neither) should be rejected", filter.filter(privateField));
    }

    /**
     * Verify that a mask of zero never matches any field, regardless of its modifiers.
     */
    @Test
    public void testZeroMaskNeverMatches() throws NoSuchFieldException {
        FieldFilter filter = new ModifierMaskFilter(0);

        for (Field field : Dummy.class.getDeclaredFields()) {
            assertFalse("Zero mask should reject all fields, but rejected field: " + field.getName(),
                    filter.filter(field));
        }
    }

    /**
     * Verify that a mask containing bits that are not defined in {@link Modifier}
     * does not cause unexpected matches.
     */
    @Test
    public void testNonStandardMaskBits() throws NoSuchFieldException {
        // Use a high bit that is not used by any standard modifier.
        int nonStandardMask = 0x80000000;
        FieldFilter filter = new ModifierMaskFilter(nonStandardMask);

        for (Field field : Dummy.class.getDeclaredFields()) {
            assertFalse("Non‑standard mask should not match any field", filter.filter(field));
        }
    }

    /**
     * Verify that fields with multiple modifiers are correctly matched when any
     * of those modifiers are present in the mask.
     */
    @Test
    public void testFieldWithMultipleModifiers() throws NoSuchFieldException {
        // PUBLIC_STATIC_FINAL has PUBLIC, STATIC and FINAL modifiers.
        Field field = Dummy.class.getDeclaredField("PUBLIC_STATIC_FINAL");

        // Mask only FINAL should match.
        FieldFilter finalMaskFilter = new ModifierMaskFilter(Modifier.FINAL);
        assertTrue("PUBLIC_STATIC_FINAL should match FINAL mask", finalMaskFilter.filter(field));

        // Mask only PRIVATE should not match.
        FieldFilter privateMaskFilter = new ModifierMaskFilter(Modifier.PRIVATE);
        assertFalse("PUBLIC_STATIC_FINAL should not match PRIVATE mask", privateMaskFilter.filter(field));
    }

    /**
     * Verify that volatile and transient modifiers are detectable via the filter.
     */
    @Test
    public void testVolatileAndTransientModifiers() throws NoSuchFieldException {
        Field volatileField = Dummy.class.getDeclaredField("volatileField");
        Field transientField = Dummy.class.getDeclaredField("transientField");

        FieldFilter volatileFilter = new ModifierMaskFilter(Modifier.VOLATILE);
        FieldFilter transientFilter = new ModifierMaskFilter(Modifier.TRANSIENT);

        assertTrue("volatileField should be accepted by VOLATILE mask", volatileFilter.filter(volatileField));
        assertFalse("transientField should be rejected by VOLATILE mask", volatileFilter.filter(transientField));

        assertTrue("transientField should be accepted by TRANSIENT mask", transientFilter.filter(transientField));
        assertFalse("volatileField should be rejected by TRANSIENT mask", transientFilter.filter(volatileField));
    }
}
