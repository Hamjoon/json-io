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
    private static class Sample {
        public int publicField;
        private int privateField;
        private static int privateStaticField;
        protected final String protectedFinalField = "";
        int packagePrivateField;
        volatile long volatileField;
        transient int transientField;
    }

    /** Utility to fetch a {@link Field} from {@link Sample} by name. */
    private static Field getField(String name) throws NoSuchFieldException {
        return Sample.class.getDeclaredField(name);
    }

    /** Verify that a mask containing the PUBLIC bit matches a public field and does not match a non‑public field. */
    @Test
    public void testPublicModifierMask() throws Exception {
        Field publicFld = getField("publicField");
        ModifierMaskFilter publicMask = new ModifierMaskFilter(Modifier.PUBLIC);
        assertTrue("Public field should match PUBLIC mask", publicMask.filter(publicFld));

        ModifierMaskFilter privateMask = new ModifierMaskFilter(Modifier.PRIVATE);
        assertFalse("Public field must not match PRIVATE mask", privateMask.filter(publicFld));
    }

    /** Verify that a mask containing multiple bits (PRIVATE | STATIC) matches fields that have any of those bits. */
    @Test
    public void testMultipleBitMaskMatchesAnyBit() throws Exception {
        Field privateStaticFld = getField("privateStaticField");
        int mask = Modifier.PRIVATE | Modifier.STATIC;
        ModifierMaskFilter filter = new ModifierMaskFilter(mask);
        assertTrue("Field with both PRIVATE and STATIC should match mask", filter.filter(privateStaticFld));

        Field privateFld = getField("privateField");
        assertTrue("Field with only PRIVATE should also match mask", filter.filter(privateFld));

        Field publicFld = getField("publicField");
        assertFalse("Field without PRIVATE nor STATIC should not match mask", filter.filter(publicFld));
    }

    /** Verify that a mask containing a bit not present on the field results in false. */
    @Test
    public void testNonMatchingMaskReturnsFalse() throws Exception {
        Field volatileFld = getField("volatileField");
        ModifierMaskFilter finalMask = new ModifierMaskFilter(Modifier.FINAL);
        assertFalse("VOLATILE field must not match FINAL mask", finalMask.filter(volatileFld));

        ModifierMaskFilter protectedMask = new ModifierMaskFilter(Modifier.PROTECTED);
        assertFalse("VOLATILE field must not match PROTECTED mask", protectedMask.filter(volatileFld));
    }

    /** Zero mask must never match any field (the bitwise AND will always be 0). */
    @Test
    public void testZeroMaskNeverMatches() throws Exception {
        Field anyFld = getField("packagePrivateField");
        ModifierMaskFilter zeroMask = new ModifierMaskFilter(0);
        assertFalse("Zero mask should never match any field", zeroMask.filter(anyFld));
    }

    /** Verify that the filter works with the FINAL modifier. */
    @Test
    public void testFinalModifierMask() throws Exception {
        Field finalFld = getField("protectedFinalField");
        ModifierMaskFilter finalMask = new ModifierMaskFilter(Modifier.FINAL);
        assertTrue("FINAL field must match FINAL mask", finalMask.filter(finalFld));

        ModifierMaskFilter staticMask = new ModifierMaskFilter(Modifier.STATIC);
        assertFalse("FINAL field must not match STATIC mask", staticMask.filter(finalFld));
    }

    /** Passing a null Field should result in a NullPointerException (consistent with standard reflection usage). */
    @Test(expected = NullPointerException.class)
    public void testNullFieldThrowsException() {
        ModifierMaskFilter anyMask = new ModifierMaskFilter(Modifier.PUBLIC);
        anyMask.filter(null);
    }
}
