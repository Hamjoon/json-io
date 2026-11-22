package com.cedarsoftware.io.reflect.filters.field;

import com.cedarsoftware.io.reflect.filters.FieldFilter;
import org.junit.Test;
import static org.junit.Assert.*;

import java.lang.reflect.Field;
import java.lang.reflect.Modifier;

/**
 * Tests for {@link ModifierMaskFilter}.
 */
public class ModifierMaskFilterTest {

    /** Helper class that provides fields with a variety of modifiers. */
    private static class TestClass {
        public int publicField;
        private int privateField;
        protected int protectedField;
        public static int publicStaticField;
        static int packageStaticField;
        public final int publicFinalField = 0;
        protected final int protectedFinalField = 0;
        static final int staticFinalField = 0;
        public static final int publicStaticFinalField = 0;
    }

    /** Utility to obtain a {@link Field} object from {@link TestClass}. */
    private static Field getField(String name) throws NoSuchFieldException {
        return TestClass.class.getDeclaredField(name);
    }

    /* -----------------------------------------------------------------------
     * Basic functionality tests
     * ----------------------------------------------------------------------- */

    @Test
    public void testConstructorAndFilter_MatchingMask() throws Exception {
        // public field -> Modifier.PUBLIC is set
        Field field = getField("publicField");
        ModifierMaskFilter filter = new ModifierMaskFilter(Modifier.PUBLIC);
        assertTrue("Filter should return true when mask matches field modifiers", filter.filter(field));
    }

    @Test
    public void testFilter_NoMatchingMask() throws Exception {
        // private field -> Modifier.PRIVATE is set, we test with PUBLIC mask
        Field field = getField("privateField");
        ModifierMaskFilter filter = new ModifierMaskFilter(Modifier.PUBLIC);
        assertFalse("Filter should return false when mask does not match field modifiers", filter.filter(field));
    }

    /* -----------------------------------------------------------------------
     * Edge‑case tests
     * ----------------------------------------------------------------------- */

    @Test
    public void testFilter_MaskZeroAlwaysFalse() throws Exception {
        Field field = getField("publicStaticFinalField");
        ModifierMaskFilter filter = new ModifierMaskFilter(0);
        assertFalse("With mask 0 the filter must always return false", filter.filter(field));
    }

    @Test
    public void testFilter_MultipleBitsMask_MatchAnyBit() throws Exception {
        // public static final field has PUBLIC, STATIC and FINAL bits set
        Field field = getField("publicStaticFinalField");
        int mask = Modifier.PUBLIC | Modifier.STATIC;   // two bits
        ModifierMaskFilter filter = new ModifierMaskFilter(mask);
        assertTrue("Filter should be true when any bit of the mask matches", filter.filter(field));

        // private field has only PRIVATE; mask asks for PUBLIC|STATIC – none match
        Field privateField = getField("privateField");
        assertFalse("Filter should be false when none of the mask bits match", filter.filter(privateField));
    }

    @Test
    public void testFilter_FieldWithOnlyStaticBit() throws Exception {
        Field field = getField("publicStaticField");
        ModifierMaskFilter filter = new ModifierMaskFilter(Modifier.STATIC);
        assertTrue("Static field should match STATIC mask", filter.filter(field));
    }

    @Test
    public void testFilter_FieldWithFinalBitOnly() throws Exception {
        Field field = getField("staticFinalField");
        ModifierMaskFilter filter = new ModifierMaskFilter(Modifier.FINAL);
        assertTrue("Field with FINAL modifier should match FINAL mask", filter.filter(field));
    }

    @Test(expected = NullPointerException.class)
    public void testFilter_NullFieldThrowsNPE() {
        ModifierMaskFilter filter = new ModifierMaskFilter(Modifier.PUBLIC);
        filter.filter(null); // should throw NPE because method dereferences field
    }

    /* -----------------------------------------------------------------------
     * Additional sanity checks (combined modifiers)
     * ----------------------------------------------------------------------- */

    @Test
    public void testFilter_PublicStaticMask_OnPublicStaticFinalField() throws Exception {
        Field field = getField("publicStaticFinalField");
        // Mask contains PUBLIC, STATIC and FINAL – any one is enough
        ModifierMaskFilter filter = new ModifierMaskFilter(Modifier.PUBLIC | Modifier.STATIC | Modifier.FINAL);
        assertTrue("Field that has all three modifiers must return true for combined mask", filter.filter(field));
    }

    @Test
    public void testFilter_ProtectedMaskOnProtectedField() throws Exception {
        Field field = getField("protectedField");
        ModifierMaskFilter filter = new ModifierMaskFilter(Modifier.PROTECTED);
        assertTrue("Protected field should match PROTECTED mask", filter.filter(field));
    }
}
