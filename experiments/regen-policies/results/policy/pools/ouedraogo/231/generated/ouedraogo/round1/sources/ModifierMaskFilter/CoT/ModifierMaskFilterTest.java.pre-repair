package com.cedarsoftware.io.reflect.filters.field;

import com.cedarsoftware.io.reflect.filters.FieldFilter;
import org.junit.Test;

import java.lang.reflect.Field;
import java.lang.reflect.Modifier;

import static org.junit.Assert.*;

public class ModifierMaskFilterTest {

    /**
     * Helper class that defines fields with a variety of Java modifiers.
     */
    private static class Sample {
        public int publicField;
        private int privateField;
        protected int protectedField;
        static int staticField;
        final int finalField = 0;
        public static final int publicStaticFinalField = 1;
    }

    /*** 1. Public methods extracted from ModifierMaskFilter ***/
    // Constructor:
    // public ModifierMaskFilter(int mask)
    // Method:
    // public boolean filter(Field field)

    /*** 2. Basic functionality tests ***/

    @Test
    public void testFilterMatchesPublicModifier() throws NoSuchFieldException {
        Field field = Sample.class.getDeclaredField("publicField");
        ModifierMaskFilter filter = new ModifierMaskFilter(Modifier.PUBLIC);
        assertTrue("Filter should return true for a public field when mask includes PUBLIC", filter.filter(field));
    }

    @Test
    public void testFilterDoesNotMatchWhenMaskDoesNotApply() throws NoSuchFieldException {
        Field field = Sample.class.getDeclaredField("privateField");
        ModifierMaskFilter filter = new ModifierMaskFilter(Modifier.PUBLIC);
        assertFalse("Filter should return false for a private field when mask is PUBLIC", filter.filter(field));
    }

    @Test
    public void testFilterMatchesMultipleModifiers() throws NoSuchFieldException {
        Field field = Sample.class.getDeclaredField("publicStaticFinalField");
        int mask = Modifier.PUBLIC | Modifier.STATIC;
        ModifierMaskFilter filter = new ModifierMaskFilter(mask);
        assertTrue("Filter should return true when field has at least one of the masked modifiers (PUBLIC or STATIC)", filter.filter(field));
    }

    @Test
    public void testFilterMatchesSingleModifierAmongMany() throws NoSuchFieldException {
        Field field = Sample.class.getDeclaredField("publicStaticFinalField");
        ModifierMaskFilter filter = new ModifierMaskFilter(Modifier.STATIC);
        assertTrue("Filter should return true because the field is static", filter.filter(field));

        filter = new ModifierMaskFilter(Modifier.FINAL);
        assertTrue("Filter should return true because the field is final", filter.filter(field));
    }

    @Test
    public void testFilterWithZeroMaskAlwaysFalse() throws NoSuchFieldException {
        Field field = Sample.class.getDeclaredField("protectedField");
        ModifierMaskFilter filter = new ModifierMaskFilter(0);
        assertFalse("When mask is zero, filter must always return false", filter.filter(field));
    }

    @Test
    public void testFilterWithNegativeMaskAlwaysTrue() throws NoSuchFieldException {
        Field field = Sample.class.getDeclaredField("staticField");
        // -1 has all bits set, so (modifiers & -1) == modifiers, which is never zero for a declared field.
        ModifierMaskFilter filter = new ModifierMaskFilter(-1);
        assertTrue("Negative mask (all bits set) should cause filter to return true for any real field", filter.filter(field));
    }

    /*** 3. Edge‑case and exception handling tests ***/

    @Test(expected = NullPointerException.class)
    public void testFilterNullFieldThrowsNPE() {
        ModifierMaskFilter filter = new ModifierMaskFilter(Modifier.PUBLIC);
        // Passing null should result in a NullPointerException because field.getModifiers() cannot be invoked.
        filter.filter(null);
    }

    @Test
    public void testFilterWithSyntheticFieldBehaviour() throws NoSuchFieldException, IllegalAccessException {
        // Create a synthetic field via an inner class scenario.
        class Inner {
            // The compiler generates a synthetic field referencing the outer instance.
        }
        Field[] fields = Inner.class.getDeclaredFields();
        boolean syntheticFound = false;
        for (Field f : fields) {
            if (f.isSynthetic()) {
                syntheticFound = true;
                ModifierMaskFilter filter = new ModifierMaskFilter(Modifier.PRIVATE);
                // Synthetic fields usually have the PRIVATE modifier; ensure the filter works as expected.
                boolean expected = (f.getModifiers() & Modifier.PRIVATE) != 0;
                assertEquals("Synthetic field filter result should match direct bit check", expected, filter.filter(f));
            }
        }
        // If the JVM version does not create a synthetic field, the test still passes.
        assertTrue("At least one synthetic field should be present for the inner class", syntheticFound);
    }

    @Test
    public void testFilterWithFieldHavingNoExplicitModifiers() throws NoSuchFieldException {
        // In Java, every field has at least one modifier (default is package‑private, which is 0 in the Modifier bitmask).
        // We'll create a field with default (package‑private) access.
        class PackagePrivateClass {
            int defaultField; // no explicit modifier
        }
        Field field = PackagePrivateClass.class.getDeclaredField("defaultField");
        // Mask that checks for PUBLIC should not match.
        ModifierMaskFilter publicMaskFilter = new ModifierMaskFilter(Modifier.PUBLIC);
        assertFalse("Package‑private field should not match PUBLIC mask", publicMaskFilter.filter(field));

        // Mask that checks for 0 (no bits) is already tested; using a mask that includes none of the bits should also be false.
        ModifierMaskFilter anyMaskFilter = new ModifierMaskFilter(Modifier.PRIVATE | Modifier.PROTECTED | Modifier.PUBLIC);
        assertFalse("Package‑private field should not match any of PUBLIC, PRIVATE, PROTECTED masks", anyMaskFilter.filter(field));
    }
}
