package com.cedarsoftware.io.reflect.filters.field;

import com.cedarsoftware.io.reflect.filters.FieldFilter;
import org.junit.Test;
import java.lang.reflect.Field;
import java.lang.reflect.Modifier;

import static org.junit.Assert.*;

public class ModifierMaskFilterTest {

    /** Helper class that supplies fields with a variety of modifiers. */
    private static class Sample {
        public int            publicField;
        private static int    privateStaticField;
        protected final String protectedFinalField = "";
        // No abstract fields exist, but we keep this class non‑abstract for completeness.
    }

    /** Retrieves a Field instance from Sample by name. */
    private static Field getField(String name) {
        try {
            return Sample.class.getDeclaredField(name);
        } catch (NoSuchFieldException e) {
            throw new AssertionError("Test field not found: " + name, e);
        }
    }

    /* -------------------------------------------------------------
       BASIC FUNCTIONALITY TESTS
       ------------------------------------------------------------- */

    @Test
    public void testConstructorCreatesInstance() {
        ModifierMaskFilter filter = new ModifierMaskFilter(Modifier.PUBLIC);
        assertNotNull(filter);
        // No direct way to inspect the mask; we will exercise the filter later.
    }

    @Test
    public void testFilterPublicField() {
        Field field = getField("publicField");
        ModifierMaskFilter filter = new ModifierMaskFilter(Modifier.PUBLIC);
        assertTrue("Public field should be accepted when mask includes PUBLIC", filter.filter(field));
    }

    @Test
    public void testFilterPrivateStaticFieldWithStaticMask() {
        Field field = getField("privateStaticField");
        ModifierMaskFilter filter = new ModifierMaskFilter(Modifier.STATIC);
        assertTrue("Static field should be accepted when mask includes STATIC", filter.filter(field));
    }

    @Test
    public void testFilterProtectedFinalFieldWithFinalMask() {
        Field field = getField("protectedFinalField");
        ModifierMaskFilter filter = new ModifierMaskFilter(Modifier.FINAL);
        assertTrue("Final field should be accepted when mask includes FINAL", filter.filter(field));
    }

    @Test
    public void testFilterNonMatchingMaskReturnsFalse() {
        Field field = getField("publicField");
        ModifierMaskFilter filter = new ModifierMaskFilter(Modifier.PRIVATE);
        assertFalse("Public field must not match a PRIVATE mask", filter.filter(field));
    }

    /* -------------------------------------------------------------
       EDGE‑CASE / EXCEPTION TESTS
       ------------------------------------------------------------- */

    @Test
    public void testMaskZeroAlwaysFalse() {
        Field field = getField("publicField");
        ModifierMaskFilter filter = new ModifierMaskFilter(0);
        assertFalse("Mask 0 must never match any field", filter.filter(field));
    }

    @Test
    public void testMaskWithNonExistingModifierReturnsFalse() {
        Field field = getField("publicField");
        // ABSTRACT is a valid modifier for classes/methods but never for fields.
        ModifierMaskFilter filter = new ModifierMaskFilter(Modifier.ABSTRACT);
        assertFalse("ABSTRACT mask should never match a field", filter.filter(field));
    }

    @Test
    public void testFieldWithMultipleModifiersMatchesWhenAnyBitIsMasked() {
        Field field = getField("privateStaticField"); // modifiers: PRIVATE | STATIC
        // Mask only PUBLIC – should be false
        ModifierMaskFilter publicMask = new ModifierMaskFilter(Modifier.PUBLIC);
        assertFalse(publicMask.filter(field));

        // Mask only STATIC – should be true
        ModifierMaskFilter staticMask = new ModifierMaskFilter(Modifier.STATIC);
        assertTrue(staticMask.filter(field));

        // Mask BOTH PUBLIC and STATIC – still true because STATIC matches
        ModifierMaskFilter combinedMask = new ModifierMaskFilter(Modifier.PUBLIC | Modifier.STATIC);
        assertTrue(combinedMask.filter(field));
    }

    @Test(expected = NullPointerException.class)
    public void testFilterNullFieldThrowsNPE() {
        ModifierMaskFilter filter = new ModifierMaskFilter(Modifier.PUBLIC);
        filter.filter(null); // should throw NPE
    }

    @Test
    public void testNegativeMaskMatchesAllFields() {
        // -1 in two's complement has all bits set to 1.
        ModifierMaskFilter filter = new ModifierMaskFilter(-1);
        assertTrue(filter.filter(getField("publicField")));
        assertTrue(filter.filter(getField("privateStaticField")));
        assertTrue(filter.filter(getField("protectedFinalField")));
    }
}
