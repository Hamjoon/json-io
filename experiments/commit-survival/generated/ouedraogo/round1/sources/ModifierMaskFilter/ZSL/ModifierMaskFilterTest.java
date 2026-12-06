package com.cedarsoftware.io.reflect.filters.field;

import com.cedarsoftware.io.reflect.filters.FieldFilter;
import org.junit.Test;

import java.lang.reflect.Field;
import java.lang.reflect.Modifier;

import static org.junit.Assert.*;

public class ModifierMaskFilterTest {

    /**
     * Helper class that defines fields with a wide range of Java modifiers.
     */
    private static class Sample {
        public int publicField;
        protected int protectedField;
        private int privateField;
        static int staticField;
        final int finalField = 0;
        volatile int volatileField;
        transient int transientField;
        public static final int publicStaticFinalField = 1;
        private static volatile int privateStaticVolatileField;
    }

    /**
     * Retrieves a {@link Field} instance from {@link Sample} by name.
     */
    private static Field getField(String name) {
        try {
            return Sample.class.getDeclaredField(name);
        } catch (NoSuchFieldException e) {
            throw new AssertionError("Field not found: " + name, e);
        }
    }

    @Test
    public void testFilterMatchesPublicModifier() {
        Field field = getField("publicField");
        FieldFilter filter = new ModifierMaskFilter(Modifier.PUBLIC);
        assertTrue("Public field should match PUBLIC mask", filter.filter(field));
    }

    @Test
    public void testFilterDoesNotMatchPublicModifierWhenFieldIsPrivate() {
        Field field = getField("privateField");
        FieldFilter filter = new ModifierMaskFilter(Modifier.PUBLIC);
        assertFalse("Private field should not match PUBLIC mask", filter.filter(field));
    }

    @Test
    public void testFilterMatchesPrivateModifier() {
        Field field = getField("privateField");
        FieldFilter filter = new ModifierMaskFilter(Modifier.PRIVATE);
        assertTrue("Private field should match PRIVATE mask", filter.filter(field));
    }

    @Test
    public void testFilterMatchesStaticModifier() {
        Field field = getField("staticField");
        FieldFilter filter = new ModifierMaskFilter(Modifier.STATIC);
        assertTrue("Static field should match STATIC mask", filter.filter(field));
    }

    @Test
    public void testFilterMatchesFinalModifier() {
        Field field = getField("finalField");
        FieldFilter filter = new ModifierMaskFilter(Modifier.FINAL);
        assertTrue("Final field should match FINAL mask", filter.filter(field));
    }

    @Test
    public void testFilterMatchesVolatileModifier() {
        Field field = getField("volatileField");
        FieldFilter filter = new ModifierMaskFilter(Modifier.VOLATILE);
        assertTrue("Volatile field should match VOLATILE mask", filter.filter(field));
    }

    @Test
    public void testFilterMatchesTransientModifier() {
        Field field = getField("transientField");
        FieldFilter filter = new ModifierMaskFilter(Modifier.TRANSIENT);
        assertTrue("Transient field should match TRANSIENT mask", filter.filter(field));
    }

    @Test
    public void testFilterWithCombinedMaskMatchesAny() {
        // Mask combines PUBLIC and PRIVATE – should match both publicField and privateField
        int combinedMask = Modifier.PUBLIC | Modifier.PRIVATE;
        FieldFilter filter = new ModifierMaskFilter(combinedMask);

        Field publicField = getField("publicField");
        Field privateField = getField("privateField");
        Field protectedField = getField("protectedField");

        assertTrue("Public field should match combined PUBLIC|PRIVATE mask", filter.filter(publicField));
        assertTrue("Private field should match combined PUBLIC|PRIVATE mask", filter.filter(privateField));
        assertFalse("Protected field should NOT match combined PUBLIC|PRIVATE mask", filter.filter(protectedField));
    }

    @Test
    public void testFilterWithMaskMatchingMultipleModifiersOnSingleField() {
        // public static final field has PUBLIC, STATIC and FINAL bits set.
        Field field = getField("publicStaticFinalField");
        // Mask only STATIC – should still be true because the field is static.
        FieldFilter staticFilter = new ModifierMaskFilter(Modifier.STATIC);
        assertTrue("publicStaticFinalField should match STATIC mask", staticFilter.filter(field));

        // Mask only FINAL – should be true.
        FieldFilter finalFilter = new ModifierMaskFilter(Modifier.FINAL);
        assertTrue("publicStaticFinalField should match FINAL mask", finalFilter.filter(field));

        // Mask only PRIVATE – should be false.
        FieldFilter privateFilter = new ModifierMaskFilter(Modifier.PRIVATE);
        assertFalse("publicStaticFinalField should NOT match PRIVATE mask", privateFilter.filter(field));
    }

    @Test
    public void testZeroMaskNeverMatches() {
        Field field = getField("privateField");
        FieldFilter filter = new ModifierMaskFilter(0);
        assertFalse("Zero mask should never match any field", filter.filter(field));
    }

    @Test
    public void testMaskWithBitsNotRepresentingModifiersDoesNotAffectResult() {
        // Use a mask that includes an undefined high-order bit (e.g., 0x80000000)
        int weirdMask = Modifier.PRIVATE | 0x80000000;
        FieldFilter filter = new ModifierMaskFilter(weirdMask);
        Field privateField = getField("privateField");
        Field publicField = getField("publicField");

        // Private field should still match because the PRIVATE bit is present.
        assertTrue("Private field should match mask containing PRIVATE and unknown bit", filter.filter(privateField));
        // Public field should not match because PRIVATE bit is not set on it.
        assertFalse("Public field should not match mask containing PRIVATE and unknown bit", filter.filter(publicField));
    }

    @Test
    public void testFilterWorksOnFieldWithMultipleModifiers() {
        // private static volatile field has PRIVATE, STATIC and VOLATILE bits.
        Field field = getField("privateStaticVolatileField");
        // Mask for STATIC should match.
        assertTrue(new ModifierMaskFilter(Modifier.STATIC).filter(field));
        // Mask for VOLATILE should match.
        assertTrue(new ModifierMaskFilter(Modifier.VOLATILE).filter(field));
        // Mask for PUBLIC should not match.
        assertFalse(new ModifierMaskFilter(Modifier.PUBLIC).filter(field));
    }
}
