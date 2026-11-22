package com.cedarsoftware.io.reflect.filters.field;

import com.cedarsoftware.io.reflect.filters.FieldFilter;
import org.junit.Test;

import java.lang.reflect.Field;
import java.lang.reflect.Modifier;

import static org.junit.Assert.*;

public class ModifierMaskFilterTest {

    /**
     * Helper class that contains fields with a variety of Java modifiers.
     */
    private static class Sample {
        public int publicField;
        protected int protectedField;
        private int privateField;
        static int staticField;
        final int finalField = 0;
        volatile int volatileField;
        transient int transientField;
    }

    /**
     * Verify that the filter returns {@code true} when the field's modifiers contain the mask bits.
     */
    @Test
    public void testFilterMatchesSingleModifier() throws Exception {
        Field publicField = Sample.class.getDeclaredField("publicField");
        Field protectedField = Sample.class.getDeclaredField("protectedField");
        Field privateField = Sample.class.getDeclaredField("privateField");
        Field staticField = Sample.class.getDeclaredField("staticField");
        Field finalField = Sample.class.getDeclaredField("finalField");
        Field volatileField = Sample.class.getDeclaredField("volatileField");
        Field transientField = Sample.class.getDeclaredField("transientField");

        // PUBLIC
        FieldFilter publicFilter = new ModifierMaskFilter(Modifier.PUBLIC);
        assertTrue(publicFilter.filter(publicField));
        assertFalse(publicFilter.filter(protectedField));
        assertFalse(publicFilter.filter(privateField));

        // PROTECTED
        FieldFilter protectedFilter = new ModifierMaskFilter(Modifier.PROTECTED);
        assertTrue(protectedFilter.filter(protectedField));
        assertFalse(protectedFilter.filter(publicField));

        // PRIVATE
        FieldFilter privateFilter = new ModifierMaskFilter(Modifier.PRIVATE);
        assertTrue(privateFilter.filter(privateField));
        assertFalse(privateFilter.filter(publicField));

        // STATIC
        FieldFilter staticFilter = new ModifierMaskFilter(Modifier.STATIC);
        assertTrue(staticFilter.filter(staticField));
        assertFalse(staticFilter.filter(publicField));

        // FINAL
        FieldFilter finalFilter = new ModifierMaskFilter(Modifier.FINAL);
        assertTrue(finalFilter.filter(finalField));
        assertFalse(finalFilter.filter(publicField));

        // VOLATILE
        FieldFilter volatileFilter = new ModifierMaskFilter(Modifier.VOLATILE);
        assertTrue(volatileFilter.filter(volatileField));
        assertFalse(volatileFilter.filter(publicField));

        // TRANSIENT
        FieldFilter transientFilter = new ModifierMaskFilter(Modifier.TRANSIENT);
        assertTrue(transientFilter.filter(transientField));
        assertFalse(transientFilter.filter(publicField));
    }

    /**
     * Verify that the filter returns {@code false} when none of the mask bits are present.
     */
    @Test
    public void testFilterDoesNotMatchWhenMaskAbsent() throws Exception {
        Field publicField = Sample.class.getDeclaredField("publicField");

        // Mask that looks for PRIVATE – should not match a public field
        FieldFilter privateMask = new ModifierMaskFilter(Modifier.PRIVATE);
        assertFalse(privateMask.filter(publicField));

        // Mask that looks for STATIC – should not match a non‑static field
        FieldFilter staticMask = new ModifierMaskFilter(Modifier.STATIC);
        assertFalse(staticMask.filter(publicField));
    }

    /**
     * A mask of zero should never match any field, regardless of its modifiers.
     */
    @Test
    public void testZeroMaskNeverMatches() throws Exception {
        Field anyField = Sample.class.getDeclaredField("privateField");
        FieldFilter zeroMaskFilter = new ModifierMaskFilter(0);
        assertFalse(zeroMaskFilter.filter(anyField));
    }

    /**
     * Masks that combine several modifier bits should match when any of the bits are present.
     */
    @Test
    public void testMaskWithMultipleBits() throws Exception {
        Field staticField = Sample.class.getDeclaredField("staticField");
        Field finalField = Sample.class.getDeclaredField("finalField");
        Field publicField = Sample.class.getDeclaredField("publicField");

        // Mask for STATIC or FINAL
        int staticOrFinalMask = Modifier.STATIC | Modifier.FINAL;
        FieldFilter staticOrFinalFilter = new ModifierMaskFilter(staticOrFinalMask);

        assertTrue("static field should match STATIC|FINAL mask", staticOrFinalFilter.filter(staticField));
        assertTrue("final field should match STATIC|FINAL mask", staticOrFinalFilter.filter(finalField));
        assertFalse("public field should not match STATIC|FINAL mask", staticOrFinalFilter.filter(publicField));
    }

    /**
     * Verify that a mask containing bits that no field possesses always returns {@code false}.
     */
    @Test
    public void testMaskWithNonexistentBits() throws Exception {
        Field publicField = Sample.class.getDeclaredField("publicField");

        // Choose a high-order bit that is not used by any Java modifier (e.g., 0x8000)
        int unusedMask = 0x8000;
        FieldFilter unusedMaskFilter = new ModifierMaskFilter(unusedMask);
        assertFalse(unusedMaskFilter.filter(publicField));
    }

    /**
     * Passing a {@code null} Field should result in a {@link NullPointerException}
     * because the implementation dereferences the argument.
     */
    @Test(expected = NullPointerException.class)
    public void testNullFieldThrowsException() {
        FieldFilter filter = new ModifierMaskFilter(Modifier.PUBLIC);
        filter.filter(null); // should throw NPE
    }

    /**
     * Ensure that repeated invocations of {@code filter} are deterministic.
     */
    @Test
    public void testRepeatedCallsAreConsistent() throws Exception {
        Field staticField = Sample.class.getDeclaredField("staticField");
        FieldFilter staticFilter = new ModifierMaskFilter(Modifier.STATIC);

        // Call filter many times; all results must be identical.
        for (int i = 0; i < 100; i++) {
            assertTrue("Repeated call #" + i + " should return true", staticFilter.filter(staticField));
        }
    }
}
