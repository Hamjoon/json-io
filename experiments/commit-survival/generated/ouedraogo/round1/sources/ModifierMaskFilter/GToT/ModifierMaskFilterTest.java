package com.cedarsoftware.io.reflect.filters.field;

import com.cedarsoftware.io.reflect.filters.FieldFilter;
import org.junit.Test;
import org.junit.Rule;
import org.junit.rules.ExpectedException;

import java.lang.reflect.Field;
import java.lang.reflect.Modifier;

import static org.junit.Assert.*;

/**
 * Comprehensive JUnit‑4 test suite for {@link ModifierMaskFilter}.
 *
 * The suite covers:
 * <ul>
 *   <li>Basic functional behavior of the constructor and {@code filter} method.</li>
 *   <li>Typical use‑cases with various Java modifiers.</li>
 *   <li>Edge‑cases such as a zero mask, unknown modifiers, and {@code null} arguments.</li>
 *   <li>Exception handling (expecting {@link NullPointerException} when a {@code null} {@code Field} is supplied).</li>
 * </ul>
 */
public class ModifierMaskFilterTest {

    @Rule
    public ExpectedException thrown = ExpectedException.none();

    /**
     * Helper class containing fields with a variety of modifiers used by the tests.
     */
    private static class SampleClass {
        public int publicField;
        private int privateField;
        protected static int protectedStaticField;
        static final int staticFinalField = 0;
        volatile long volatileField;
    }

    /**
     * Retrieves a {@link Field} object from {@link SampleClass} by name.
     *
     * @param name the field name
     * @return the {@code Field} instance
     * @throws NoSuchFieldException if the field does not exist
     */
    private static Field getField(String name) throws NoSuchFieldException {
        return SampleClass.class.getDeclaredField(name);
    }

    // -------------------------------------------------------------------------
    // Basic constructor / mask behavior tests
    // -------------------------------------------------------------------------

    @Test
    public void testZeroMaskAlwaysReturnsFalse() throws Exception {
        ModifierMaskFilter filter = new ModifierMaskFilter(0); // mask = 0
        Field publicField = getField("publicField");
        Field privateField = getField("privateField");
        Field staticField = getField("protectedStaticField");

        assertFalse("Zero mask should never match any modifier (public field)", filter.filter(publicField));
        assertFalse("Zero mask should never match any modifier (private field)", filter.filter(privateField));
        assertFalse("Zero mask should never match any modifier (static field)", filter.filter(staticField));
    }

    @Test
    public void testMaskMatchesSpecificModifier() throws Exception {
        // Mask for the STATIC modifier
        ModifierMaskFilter filter = new ModifierMaskFilter(Modifier.STATIC);
        Field staticField = getField("protectedStaticField");
        Field staticFinalField = getField("staticFinalField");
        Field publicField = getField("publicField");

        assertTrue("STATIC mask should match a static field (protectedStaticField)", filter.filter(staticField));
        assertTrue("STATIC mask should match a static final field (staticFinalField)", filter.filter(staticFinalField));
        assertFalse("STATIC mask should not match a non‑static field (publicField)", filter.filter(publicField));
    }

    @Test
    public void testMaskWithMultipleBitsMatchesIfAnyBitSet() throws Exception {
        // Mask for PUBLIC OR PRIVATE
        int mask = Modifier.PUBLIC | Modifier.PRIVATE;
        ModifierMaskFilter filter = new ModifierMaskFilter(mask);
        Field publicField = getField("publicField");
        Field privateField = getField("privateField");
        Field staticField = getField("protectedStaticField");

        assertTrue("Mask PUBLIC|PRIVATE should match public field", filter.filter(publicField));
        assertTrue("Mask PUBLIC|PRIVATE should match private field", filter.filter(privateField));
        assertFalse("Mask PUBLIC|PRIVATE should not match unrelated field (protected static)", filter.filter(staticField));
    }

    @Test
    public void testMaskWithUnknownModifierNeverMatches() throws Exception {
        // VOLATILE is rarely used; ensure mask works even if no field has it
        ModifierMaskFilter filter = new ModifierMaskFilter(Modifier.VOLATILE);
        Field publicField = getField("publicField");
        Field privateField = getField("privateField");
        Field staticField = getField("protectedStaticField");

        assertFalse("VOLATILE mask should not match non‑volatile fields", filter.filter(publicField));
        assertFalse("VOLATILE mask should not match non‑volatile fields", filter.filter(privateField));
        assertFalse("VOLATILE mask should not match non‑volatile fields", filter.filter(staticField));
    }

    // -------------------------------------------------------------------------
    // Edge‑case and exception handling tests
    // -------------------------------------------------------------------------

    @Test
    public void testFilterWithNullFieldThrowsNPE() {
        ModifierMaskFilter filter = new ModifierMaskFilter(Modifier.PUBLIC);
        thrown.expect(NullPointerException.class);
        filter.filter(null);
    }

    @Test
    public void testNegativeMaskBehavesAsBitwiseMask() throws Exception {
        // Negative mask has the high‑order bits set (e.g., all bits except those cleared by two's complement)
        // Using -1 (all bits set) should cause filter to always return true for any field.
        ModifierMaskFilter filter = new ModifierMaskFilter(-1);
        Field publicField = getField("publicField");
        Field privateField = getField("privateField");
        Field staticField = getField("protectedStaticField");

        assertTrue("Mask -1 (all bits set) should match any field (public)", filter.filter(publicField));
        assertTrue("Mask -1 (all bits set) should match any field (private)", filter.filter(privateField));
        assertTrue("Mask -1 (all bits set) should match any field (static)", filter.filter(staticField));
    }

    // -------------------------------------------------------------------------
    // Integration style sanity check (ensuring the filter works with a collection)
    // -------------------------------------------------------------------------

    @Test
    public void testFilterUsedInStreamToSelectFields() throws Exception {
        Field[] allFields = SampleClass.class.getDeclaredFields();
        ModifierMaskFilter staticMaskFilter = new ModifierMaskFilter(Modifier.STATIC);

        long staticCount = java.util.Arrays.stream(allFields)
                .filter(staticMaskFilter::filter)
                .count();

        // In SampleClass we have exactly two static fields: protectedStaticField and staticFinalField
        assertEquals("There should be exactly two static fields detected", 2, staticCount);
    }
}
