package com.cedarsoftware.io.reflect.filters.field;

import com.cedarsoftware.io.reflect.filters.FieldFilter;
import org.junit.Test;
import org.junit.Rule;
import org.junit.rules.ExpectedException;

import java.lang.reflect.Field;
import java.lang.reflect.Modifier;

import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

public class ModifierMaskFilterTest {

    /**
     * Helper class that provides fields with a variety of modifier combinations.
     */
    private static class Sample {
        public int publicField;
        private static final int privateStaticFinal = 42;
        protected volatile long protectedVolatile;
        int packagePrivateField;
    }

    @Rule
    public ExpectedException thrown = ExpectedException.none();

    // ----------------------------------------------------------------------
    // List of public methods in ModifierMaskFilter
    // ----------------------------------------------------------------------
    // public ModifierMaskFilter(int mask)
    // public boolean filter(Field field)

    // ----------------------------------------------------------------------
    // Basic functionality tests
    // ----------------------------------------------------------------------

    @Test
    public void testFilterMatchesPublicModifier() throws NoSuchFieldException {
        Field field = Sample.class.getField("publicField"); // public
        ModifierMaskFilter filter = new ModifierMaskFilter(Modifier.PUBLIC);
        assertTrue("Filter should return true for a public field when mask includes PUBLIC",
                filter.filter(field));
    }

    @Test
    public void testFilterDoesNotMatchPublicWhenMaskIsPrivate() throws NoSuchFieldException {
        Field field = Sample.class.getField("publicField"); // public
        ModifierMaskFilter filter = new ModifierMaskFilter(Modifier.PRIVATE);
        assertFalse("Filter should return false for a public field when mask is PRIVATE",
                filter.filter(field));
    }

    @Test
    public void testFilterMatchesAnyOfMultipleModifiers() throws NoSuchFieldException {
        // private static final field
        Field field = Sample.class.getDeclaredField("privateStaticFinal");
        // Mask includes PRIVATE and STATIC – the field has both, but the filter only needs any match
        ModifierMaskFilter filter = new ModifierMaskFilter(Modifier.PRIVATE | Modifier.STATIC);
        assertTrue("Filter should return true when any masked modifier bit is present",
                filter.filter(field));
    }

    @Test
    public void testFilterReturnsFalseWhenNoBitsMatch() throws NoSuchFieldException {
        Field field = Sample.class.getDeclaredField("protectedVolatile"); // protected & volatile
        // Mask with PUBLIC (which the field does not have)
        ModifierMaskFilter filter = new ModifierMaskFilter(Modifier.PUBLIC);
        assertFalse("Filter should return false when none of the masked bits are set",
                filter.filter(field));
    }

    // ----------------------------------------------------------------------
    // Edge‑case and exception handling tests
    // ----------------------------------------------------------------------

    @Test
    public void testFilterWithZeroMaskAlwaysReturnsFalse() throws NoSuchFieldException {
        Field field = Sample.class.getDeclaredField("packagePrivateField");
        ModifierMaskFilter filter = new ModifierMaskFilter(0);
        assertFalse("Mask of 0 should never match any field", filter.filter(field));
    }

    @Test
    public void testFilterWithNegativeMaskMatchesAllFields() throws NoSuchFieldException {
        // Negative mask has all bits set (two's complement)
        ModifierMaskFilter filter = new ModifierMaskFilter(-1);
        for (Field f : Sample.class.getDeclaredFields()) {
            assertTrue("Negative mask should match every field", filter.filter(f));
        }
    }

    @Test
    public void testFilterNullFieldThrowsNullPointerException() {
        ModifierMaskFilter filter = new ModifierMaskFilter(Modifier.PUBLIC);
        thrown.expect(NullPointerException.class);
        filter.filter(null);
    }

    @Test
    public void testFilterWithMaskIncludingIrrelevantBitsDoesNotAffectResult() throws NoSuchFieldException {
        // Use a mask that includes a bit that is never used by Java modifiers (e.g., 0x80000000)
        int irrelevantBit = 0x80000000;
        ModifierMaskFilter filter = new ModifierMaskFilter(Modifier.PUBLIC | irrelevantBit);
        Field field = Sample.class.getField("publicField");
        // The result should be the same as using only Modifier.PUBLIC
        assertTrue("Filter should be true because PUBLIC bit matches, irrelevant bits ignored",
                filter.filter(field));
    }

    @Test
    public void testFilterOnSyntheticFieldBehavior() throws Exception {
        // Create a synthetic field via a lambda (compiler generated)
        // The field will be synthetic and usually has the SYNTHETIC modifier.
        // We just verify that the filter works even if the field is synthetic.
        Class<?> lambdaClass = java.lang.invoke.LambdaMetafactory.class;
        Field[] fields = lambdaClass.getDeclaredFields();
        // Find any synthetic field (there should be at least one)
        Field synthetic = null;
        for (Field f : fields) {
            if (f.isSynthetic()) {
                synthetic = f;
                break;
            }
        }
        // If none found (unlikely), skip the test
        if (synthetic == null) {
            return;
        }
        ModifierMaskFilter filter = new ModifierMaskFilter(Modifier.SYNTHETIC);
        assertTrue("Synthetic field should be matched when mask includes SYNTHETIC",
                filter.filter(synthetic));
    }

    // ----------------------------------------------------------------------
    // Additional sanity checks for constructor behavior via functional testing
    // ----------------------------------------------------------------------

    @Test
    public void testConstructorWithVariousMasksDoesNotThrow() {
        // Ensure that constructing the filter with any int value does not throw
        int[] masks = {0, 1, -1, Integer.MAX_VALUE, Integer.MIN_VALUE, Modifier.FINAL | Modifier.STATIC};
        for (int m : masks) {
            try {
                new ModifierMaskFilter(m);
            } catch (Exception e) {
                fail("Constructor should not throw for mask " + m + ": " + e);
            }
        }
    }
}
