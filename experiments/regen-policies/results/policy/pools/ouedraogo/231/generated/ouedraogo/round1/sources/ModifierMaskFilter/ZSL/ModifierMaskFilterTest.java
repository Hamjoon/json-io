package com.cedarsoftware.io.reflect.filters.field;

import com.cedarsoftware.io.reflect.filters.FieldFilter;
import org.junit.Test;

import java.lang.reflect.Field;
import java.lang.reflect.Modifier;

import static org.junit.Assert.*;

public class ModifierMaskFilterTest {

    /** Helper class containing fields with a variety of modifiers. */
    private static class Sample {
        public int publicField;
        private int privateField;
        protected int protectedField;
        public static int publicStaticField;
        private static int privateStaticField;
        protected static int protectedStaticField;
        public final int publicFinalField = 1;
        private final int privateFinalField = 2;
        protected final int protectedFinalField = 3;
        public static final int publicStaticFinalField = 4;
        private static final int privateStaticFinalField = 5;
        protected static final int protectedStaticFinalField = 6;
        volatile int volatileField;
        transient int transientField;
    }

    private Field getField(String name) {
        try {
            return Sample.class.getDeclaredField(name);
        } catch (NoSuchFieldException e) {
            throw new RuntimeException(e);
        }
    }

    @Test
    public void testPublicMaskMatchesPublicField() {
        ModifierMaskFilter filter = new ModifierMaskFilter(Modifier.PUBLIC);
        assertTrue("Public field should be accepted by PUBLIC mask", filter.filter(getField("publicField")));
        assertTrue("Public static field should be accepted by PUBLIC mask", filter.filter(getField("publicStaticField")));
        assertTrue("Public final field should be accepted by PUBLIC mask", filter.filter(getField("publicFinalField")));
        assertTrue("Public static final field should be accepted by PUBLIC mask", filter.filter(getField("publicStaticFinalField")));
    }

    @Test
    public void testPrivateMaskMatchesOnlyPrivateFields() {
        ModifierMaskFilter filter = new ModifierMaskFilter(Modifier.PRIVATE);
        assertTrue(filter.filter(getField("privateField")));
        assertTrue(filter.filter(getField("privateStaticField")));
        assertTrue(filter.filter(getField("privateFinalField")));
        assertTrue(filter.filter(getField("privateStaticFinalField")));

        // Ensure non‑private fields are rejected
        assertFalse(filter.filter(getField("publicField")));
        assertFalse(filter.filter(getField("protectedField")));
    }

    @Test
    public void testStaticMaskMatchesStaticFieldsOnly() {
        ModifierMaskFilter filter = new ModifierMaskFilter(Modifier.STATIC);
        assertTrue(filter.filter(getField("publicStaticField")));
        assertTrue(filter.filter(getField("privateStaticField")));
        assertTrue(filter.filter(getField("protectedStaticField")));
        assertTrue(filter.filter(getField("publicStaticFinalField")));
        assertTrue(filter.filter(getField("privateStaticFinalField")));
        assertTrue(filter.filter(getField("protectedStaticFinalField")));

        // Non‑static fields must be rejected
        assertFalse(filter.filter(getField("publicField")));
        assertFalse(filter.filter(getField("privateField")));
    }

    @Test
    public void testFinalMaskMatchesFinalFieldsOnly() {
        ModifierMaskFilter filter = new ModifierMaskFilter(Modifier.FINAL);
        assertTrue(filter.filter(getField("publicFinalField")));
        assertTrue(filter.filter(getField("privateFinalField")));
        assertTrue(filter.filter(getField("protectedFinalField")));
        assertTrue(filter.filter(getField("publicStaticFinalField")));
        assertTrue(filter.filter(getField("privateStaticFinalField")));
        assertTrue(filter.filter(getField("protectedStaticFinalField")));

        // Non‑final fields must be rejected
        assertFalse(filter.filter(getField("publicField")));
        assertFalse(filter.filter(getField("privateStaticField")));
    }

    @Test
    public void testCombinedMaskMatchesIfAnyBitMatches() {
        int mask = Modifier.PUBLIC | Modifier.PRIVATE; // match either public or private
        ModifierMaskFilter filter = new ModifierMaskFilter(mask);
        assertTrue(filter.filter(getField("publicField")));
        assertTrue(filter.filter(getField("privateField")));
        assertFalse(filter.filter(getField("protectedField"))); // neither public nor private
    }

    @Test
    public void testZeroMaskNeverMatches() {
        ModifierMaskFilter filter = new ModifierMaskFilter(0);
        // Regardless of field modifiers, result must be false
        assertFalse(filter.filter(getField("publicField")));
        assertFalse(filter.filter(getField("privateStaticFinalField")));
        assertFalse(filter.filter(getField("protectedStaticField")));
    }

    @Test
    public void testMaskWithUnusedBits() {
        // Use a mask that contains a bit not defined by any Java modifier (e.g., 0x8000)
        int unusedBit = 0x8000;
        ModifierMaskFilter filter = new ModifierMaskFilter(unusedBit);
        // No field has that bit set, so all should be false
        assertFalse(filter.filter(getField("publicField")));
        assertFalse(filter.filter(getField("privateStaticFinalField")));
    }

    @Test(expected = NullPointerException.class)
    public void testFilterWithNullFieldThrowsException() {
        ModifierMaskFilter filter = new ModifierMaskFilter(Modifier.PUBLIC);
        filter.filter(null); // should throw NPE because getModifiers() is invoked on null
    }

    @Test
    public void testVolatileAndTransientModifiersAreHandledCorrectly() {
        // Verify that volatile and transient modifiers do not affect a PUBLIC mask
        ModifierMaskFilter publicFilter = new ModifierMaskFilter(Modifier.PUBLIC);
        assertTrue(publicFilter.filter(getField("publicField")));

        // Verify that a mask for VOLATILE matches the volatile field
        ModifierMaskFilter volatileFilter = new ModifierMaskFilter(Modifier.VOLATILE);
        assertTrue(volatileFilter.filter(getField("volatileField")));
        assertFalse(volatileFilter.filter(getField("publicField")));

        // Verify that a mask for TRANSIENT matches the transient field
        ModifierMaskFilter transientFilter = new ModifierMaskFilter(Modifier.TRANSIENT);
        assertTrue(transientFilter.filter(getField("transientField")));
        assertFalse(transientFilter.filter(getField("publicField")));
    }
}
