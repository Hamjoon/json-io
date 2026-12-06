package com.cedarsoftware.io.reflect.filters.field;

import com.cedarsoftware.io.reflect.filters.FieldFilter;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;
import java.lang.reflect.Modifier;

/**
 * Unit tests for {@link ModifierMaskFilter}.
 *
 * The tests cover:
 * <ul>
 *   <li>Behaviour with each individual {@link Modifier} constant.</li>
 *   <li>Combination masks (e.g., PUBLIC | STATIC).</li>
 *   <li>Zero mask (should never match).</li>
 *   <li>Mask bits that are not present on the inspected field.</li>
 * </ul>
 */
public class ModifierMaskFilterTest {

    /** Helper class that defines fields with a wide variety of modifiers. */
    private static class Sample {
        public static int PUBLIC_STATIC;
        public int PUBLIC_INSTANCE;
        private static final String PRIVATE_STATIC_FINAL = "";
        private final String PRIVATE_FINAL = "";
        protected volatile long PROTECTED_VOLATILE;
        // default (package‑private) field, non‑static, non‑final
        int packagePrivate;
    }

    /** Utility to obtain a {@link Field} instance from {@link Sample}. */
    private static Field getField(String name) {
        try {
            return Sample.class.getDeclaredField(name);
        } catch (NoSuchFieldException e) {
            throw new AssertionError("Test setup error: field not found: " + name, e);
        }
    }

    @Test
    public void testPublicMaskMatchesPublicFieldsOnly() {
        ModifierMaskFilter filter = new ModifierMaskFilter(Modifier.PUBLIC);

        assertTrue("public static field should match PUBLIC mask",
                filter.filter(getField("PUBLIC_STATIC")));

        assertTrue("public instance field should match PUBLIC mask",
                filter.filter(getField("PUBLIC_INSTANCE")));

        assertFalse("private static final field should NOT match PUBLIC mask",
                filter.filter(getField("PRIVATE_STATIC_FINAL")));

        assertFalse("protected volatile field should NOT match PUBLIC mask",
                filter.filter(getField("PROTECTED_VOLATILE")));
    }

    @Test
    public void testStaticMaskMatchesStaticFieldsOnly() {
        ModifierMaskFilter filter = new ModifierMaskFilter(Modifier.STATIC);

        assertTrue("public static field should match STATIC mask",
                filter.filter(getField("PUBLIC_STATIC")));

        assertTrue("private static final field should match STATIC mask",
                filter.filter(getField("PRIVATE_STATIC_FINAL")));

        assertFalse("public instance field should NOT match STATIC mask",
                filter.filter(getField("PUBLIC_INSTANCE")));

        assertFalse("protected volatile field should NOT match STATIC mask",
                filter.filter(getField("PROTECTED_VOLATILE")));
    }

    @Test
    public void testFinalMaskMatchesFinalFieldsOnly() {
        ModifierMaskFilter filter = new ModifierMaskFilter(Modifier.FINAL);

        assertTrue("private static final field should match FINAL mask",
                filter.filter(getField("PRIVATE_STATIC_FINAL")));

        assertTrue("private final field should match FINAL mask",
                filter.filter(getField("PRIVATE_FINAL")));

        assertFalse("public static field should NOT match FINAL mask",
                filter.filter(getField("PUBLIC_STATIC")));

        assertFalse("protected volatile field should NOT match FINAL mask",
                filter.filter(getField("PROTECTED_VOLATILE")));
    }

    @Test
    public void testVolatileMaskMatchesVolatileFieldsOnly() {
        ModifierMaskFilter filter = new ModifierMaskFilter(Modifier.VOLATILE);

        assertTrue("protected volatile field should match VOLATILE mask",
                filter.filter(getField("PROTECTED_VOLATILE")));

        assertFalse("public static field should NOT match VOLATILE mask",
                filter.filter(getField("PUBLIC_STATIC")));
    }

    @Test
    public void testCombinationMaskMatchesWhenAllBitsPresent() {
        // PUBLIC | STATIC -> only fields that are both public AND static should match
        int mask = Modifier.PUBLIC | Modifier.STATIC;
        ModifierMaskFilter filter = new ModifierMaskFilter(mask);

        assertTrue("public static field has both PUBLIC and STATIC bits",
                filter.filter(getField("PUBLIC_STATIC")));

        assertFalse("public instance field lacks STATIC bit",
                filter.filter(getField("PUBLIC_INSTANCE")));

        assertFalse("private static final lacks PUBLIC bit",
                filter.filter(getField("PRIVATE_STATIC_FINAL")));
    }

    @Test
    public void testCombinationMaskMatchesWhenAnyBitPresent() {
        // The filter logic checks (modifiers & mask) != 0, i.e., any bit set in mask matches.
        // Use mask PUBLIC | STATIC and verify that a field with only STATIC still matches.
        int mask = Modifier.PUBLIC | Modifier.STATIC;
        ModifierMaskFilter filter = new ModifierMaskFilter(mask);

        assertTrue("private static final field has STATIC bit, should match mask",
                filter.filter(getField("PRIVATE_STATIC_FINAL")));

        assertTrue("public instance field has PUBLIC bit, should match mask",
                filter.filter(getField("PUBLIC_INSTANCE")));
    }

    @Test
    public void testZeroMaskNeverMatches() {
        ModifierMaskFilter filter = new ModifierMaskFilter(0);

        assertFalse("Zero mask must never match any field (public static)",
                filter.filter(getField("PUBLIC_STATIC")));

        assertFalse("Zero mask must never match any field (private final)",
                filter.filter(getField("PRIVATE_FINAL")));
    }

    @Test
    public void testMaskWithUnusedBitsNeverMatches() {
        // Use SYNCHRONIZED which is not applicable to fields; fields never have this bit set.
        ModifierMaskFilter filter = new ModifierMaskFilter(Modifier.SYNCHRONIZED);

        assertFalse("SYNCHRONIZED mask should never match public static field",
                filter.filter(getField("PUBLIC_STATIC")));

        assertFalse("SYNCHRONIZED mask should never match private final field",
                filter.filter(getField("PRIVATE_FINAL")));
    }

    @Test
    public void testFilterIsStatelessAndReusable() {
        ModifierMaskFilter filter = new ModifierMaskFilter(Modifier.PRIVATE);
        // The filter instance should give consistent results across multiple calls.
        Field privateStaticFinal = getField("PRIVATE_STATIC_FINAL");
        Field privateFinal = getField("PRIVATE_FINAL");
        Field publicStatic = getField("PUBLIC_STATIC");

        assertTrue(filter.filter(privateStaticFinal));
        assertTrue(filter.filter(privateFinal));
        assertFalse(filter.filter(publicStatic));

        // Re‑invoke to ensure no hidden state.
        assertTrue(filter.filter(privateStaticFinal));
        assertTrue(filter.filter(privateFinal));
        assertFalse(filter.filter(publicStatic));
    }
}
