package com.cedarsoftware.io.reflect.filters.field;

import com.cedarsoftware.io.reflect.filters.FieldFilter;
import org.junit.Test;

import java.lang.reflect.Field;
import java.lang.reflect.Modifier;

import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

public class ModifierMaskFilterTest {

    /** Helper class that defines fields with a wide variety of Java modifiers. */
    @SuppressWarnings("unused")
    static class Sample {
        public int publicField;
        private int privateField;
        protected int protectedField;
        static int staticField;
        final int finalField = 0;
        transient int transientField;
        volatile int volatileField;
        public static final int PUBLIC_STATIC_FINAL = 1;
    }

    private Field getField(String name) {
        try {
            return Sample.class.getDeclaredField(name);
        } catch (NoSuchFieldException e) {
            throw new AssertionError("Field '" + name + "' not found in Sample class", e);
        }
    }

    @Test
    public void testFilterMatchesPublicModifier() {
        Field publicField = getField("publicField");
        Field privateField = getField("privateField");

        ModifierMaskFilter filter = new ModifierMaskFilter(Modifier.PUBLIC);

        assertTrue("Public field should match PUBLIC mask", filter.filter(publicField));
        assertFalse("Private field should not match PUBLIC mask", filter.filter(privateField));
    }

    @Test
    public void testFilterMatchesPrivateAndProtectedModifiers() {
        Field privateField = getField("privateField");
        Field protectedField = getField("protectedField");
        Field publicField = getField("publicField");

        int mask = Modifier.PRIVATE | Modifier.PROTECTED;
        ModifierMaskFilter filter = new ModifierMaskFilter(mask);

        assertTrue("Private field should match mask", filter.filter(privateField));
        assertTrue("Protected field should match mask", filter.filter(protectedField));
        assertFalse("Public field should not match mask", filter.filter(publicField));
    }

    @Test
    public void testFilterMatchesStaticModifier() {
        Field staticField = getField("staticField");
        Field publicField = getField("publicField");

        ModifierMaskFilter filter = new ModifierMaskFilter(Modifier.STATIC);

        assertTrue("Static field should match STATIC mask", filter.filter(staticField));
        assertFalse("Non‑static field should not match STATIC mask", filter.filter(publicField));
    }

    @Test
    public void testFilterMatchesFinalModifier() {
        Field finalField = getField("finalField");
        Field staticField = getField("staticField");

        ModifierMaskFilter filter = new ModifierMaskFilter(Modifier.FINAL);

        assertTrue("Final field should match FINAL mask", filter.filter(finalField));
        assertFalse("Static field should not match FINAL mask", filter.filter(staticField));
    }

    @Test
    public void testFilterMatchesTransientAndVolatileModifiers() {
        Field transientField = getField("transientField");
        Field volatileField = getField("volatileField");
        Field publicField = getField("publicField");

        ModifierMaskFilter transientFilter = new ModifierMaskFilter(Modifier.TRANSIENT);
        ModifierMaskFilter volatileFilter = new ModifierMaskFilter(Modifier.VOLATILE);

        assertTrue("Transient field should match TRANSIENT mask", transientFilter.filter(transientField));
        assertFalse("Public field should not match TRANSIENT mask", transientFilter.filter(publicField));

        assertTrue("Volatile field should match VOLATILE mask", volatileFilter.filter(volatileField));
        assertFalse("Public field should not match VOLATILE mask", volatileFilter.filter(publicField));
    }

    @Test
    public void testFilterWithMultipleModifiersOnOneField() {
        Field pubStatFinal = getField("PUBLIC_STATIC_FINAL");

        // The field has PUBLIC, STATIC and FINAL modifiers.
        ModifierMaskFilter publicMask = new ModifierMaskFilter(Modifier.PUBLIC);
        ModifierMaskFilter staticMask = new ModifierMaskFilter(Modifier.STATIC);
        ModifierMaskFilter finalMask = new ModifierMaskFilter(Modifier.FINAL);
        ModifierMaskFilter privateMask = new ModifierMaskFilter(Modifier.PRIVATE);

        assertTrue("PUBLIC_STATIC_FINAL should match PUBLIC mask", publicMask.filter(pubStatFinal));
        assertTrue("PUBLIC_STATIC_FINAL should match STATIC mask", staticMask.filter(pubStatFinal));
        assertTrue("PUBLIC_STATIC_FINAL should match FINAL mask", finalMask.filter(pubStatFinal));
        assertFalse("PUBLIC_STATIC_FINAL should not match PRIVATE mask", privateMask.filter(pubStatFinal));
    }

    @Test
    public void testZeroMaskNeverMatches() {
        Field anyField = getField("publicField");
        ModifierMaskFilter zeroMaskFilter = new ModifierMaskFilter(0);

        assertFalse("Zero mask should never match any field", zeroMaskFilter.filter(anyField));
    }

    @Test
    public void testMaskWithIrrelevantBitsNeverMatches() {
        // Modifier.ABSTRACT is not applicable to fields; using it should never match.
        Field anyField = getField("privateField");
        ModifierMaskFilter abstractMaskFilter = new ModifierMaskFilter(Modifier.ABSTRACT);

        assertFalse("ABSTRACT mask should not match any field", abstractMaskFilter.filter(anyField));
    }

    @Test
    public void testNegativeMaskBehavesLikeBitwiseAnd() {
        // Negative mask means all bits set except sign bit; result should be true for any field with at least one modifier.
        Field anyField = getField("publicField");
        ModifierMaskFilter negativeMaskFilter = new ModifierMaskFilter(-1);

        assertTrue("Negative mask should match any field with modifiers", negativeMaskFilter.filter(anyField));
    }
}
