package com.cedarsoftware.io.reflect.filters.field;

import com.cedarsoftware.io.reflect.filters.FieldFilter;
import org.junit.Test;

import java.lang.reflect.Field;
import java.lang.reflect.Modifier;

import static org.junit.Assert.*;

public class ModifierMaskFilterTest {

    /* ----------------------------------------------------------------------
     * Public API of ModifierMaskFilter (extracted from source)
     * ----------------------------------------------------------------------
     * 1) Constructor: ModifierMaskFilter(int mask)
     * 2) Method:     boolean filter(Field field)
     * ---------------------------------------------------------------------- */

    /**
     * Helper class that provides a variety of fields with different Java modifiers.
     */
    private static class Sample {
        public int publicField;
        protected int protectedField;
        int packagePrivateField; // default (no modifier)
        private int privateField;
        public static final int publicStaticFinal = 0;
    }

    // ----------------------------------------------------------------------
    // Basic functionality tests
    // ----------------------------------------------------------------------

    @Test
    public void testConstructorStoresMask() throws Exception {
        int mask = Modifier.PUBLIC;
        ModifierMaskFilter filter = new ModifierMaskFilter(mask);
        // Use reflection to verify the private field 'mask' holds the expected value
        Field maskField = ModifierMaskFilter.class.getDeclaredField("mask");
        maskField.setAccessible(true);
        int storedMask = (int) maskField.get(filter);
        assertEquals("Constructor should store the mask correctly", mask, storedMask);
    }

    @Test
    public void testFilterMatchesPublicModifier() throws Exception {
        Field publicField = Sample.class.getDeclaredField("publicField");
        ModifierMaskFilter filter = new ModifierMaskFilter(Modifier.PUBLIC);
        assertTrue("Public field should be accepted when mask is PUBLIC", filter.filter(publicField));
    }

    @Test
    public void testFilterDoesNotMatchWhenMaskNotPresent() throws Exception {
        Field privateField = Sample.class.getDeclaredField("privateField");
        ModifierMaskFilter filter = new ModifierMaskFilter(Modifier.PUBLIC);
        assertFalse("Private field should be rejected when mask is PUBLIC", filter.filter(privateField));
    }

    // ----------------------------------------------------------------------
    // Edge‑case & exception handling tests
    // ----------------------------------------------------------------------

    @Test
    public void testFilterWithZeroMaskAlwaysFalse() throws Exception {
        Field anyField = Sample.class.getDeclaredField("publicField");
        ModifierMaskFilter filter = new ModifierMaskFilter(0);
        assertFalse("Any field should be rejected when mask is 0", filter.filter(anyField));
    }

    @Test
    public void testFilterWithAllBitsMaskAlwaysTrue() throws Exception {
        Field anyField = Sample.class.getDeclaredField("privateField");
        ModifierMaskFilter filter = new ModifierMaskFilter(~0); // all bits set
        assertTrue("Any field should be accepted when mask has all bits set", filter.filter(anyField));
    }

    @Test
    public void testFilterWithMultipleBitsMaskMatchesIfAnyBitSet() throws Exception {
        Field protectedField = Sample.class.getDeclaredField("protectedField");
        // Mask includes PUBLIC and PROTECTED bits
        int mask = Modifier.PUBLIC | Modifier.PROTECTED;
        ModifierMaskFilter filter = new ModifierMaskFilter(mask);
        assertTrue("Protected field should be accepted when mask includes PROTECTED", filter.filter(protectedField));

        Field privateField = Sample.class.getDeclaredField("privateField");
        assertFalse("Private field should be rejected when mask does not include PRIVATE", filter.filter(privateField));
    }

    @Test
    public void testFilterWithStaticFinalField() throws Exception {
        Field staticFinalField = Sample.class.getDeclaredField("publicStaticFinal");
        // Mask only for STATIC modifier
        ModifierMaskFilter staticFilter = new ModifierMaskFilter(Modifier.STATIC);
        assertTrue("Static field should be accepted when mask is STATIC", staticFilter.filter(staticFinalField));

        // Mask only for FINAL modifier
        ModifierMaskFilter finalFilter = new ModifierMaskFilter(Modifier.FINAL);
        assertTrue("Final field should be accepted when mask is FINAL", finalFilter.filter(staticFinalField));

        // Mask for PUBLIC only – should also be true because the field is public as well
        ModifierMaskFilter publicFilter = new ModifierMaskFilter(Modifier.PUBLIC);
        assertTrue("Public static final field should be accepted when mask is PUBLIC", publicFilter.filter(staticFinalField));
    }

    @Test
    public void testFilterWithPackagePrivateField() throws Exception {
        Field pkgField = Sample.class.getDeclaredField("packagePrivateField");
        // No explicit modifier bits set for package‑private, so any mask that checks for PUBLIC, PROTECTED, PRIVATE, etc. should be false
        ModifierMaskFilter publicFilter = new ModifierMaskFilter(Modifier.PUBLIC);
        assertFalse("Package‑private field should be rejected when mask is PUBLIC", publicFilter.filter(pkgField));

        // Using a mask that includes no specific visibility bits (e.g., 0) also returns false (already tested)
    }

    @Test
    public void testFilterThrowsNullPointerExceptionOnNullField() {
        ModifierMaskFilter filter = new ModifierMaskFilter(Modifier.PUBLIC);
        try {
            filter.filter(null);
            fail("filter(null) should throw NullPointerException");
        } catch (NullPointerException expected) {
            // Expected path
        }
    }

    // ----------------------------------------------------------------------
    // Additional sanity checks
    // ----------------------------------------------------------------------

    @Test
    public void testFilterIsIdempotentForSameFieldAndMask() throws Exception {
        Field field = Sample.class.getDeclaredField("publicField");
        ModifierMaskFilter filter = new ModifierMaskFilter(Modifier.PUBLIC);
        boolean first = filter.filter(field);
        boolean second = filter.filter(field);
        assertEquals("Repeated calls with same field and mask should yield same result", first, second);
    }

    @Test
    public void testDifferentMasksOnSameFieldProduceDifferentResults() throws Exception {
        Field field = Sample.class.getDeclaredField("privateField");
        ModifierMaskFilter publicMask = new ModifierMaskFilter(Modifier.PUBLIC);
        ModifierMaskFilter privateMask = new ModifierMaskFilter(Modifier.PRIVATE);
        assertFalse("Private field with PUBLIC mask should be false", publicMask.filter(field));
        assertTrue("Private field with PRIVATE mask should be true", privateMask.filter(field));
    }
}
