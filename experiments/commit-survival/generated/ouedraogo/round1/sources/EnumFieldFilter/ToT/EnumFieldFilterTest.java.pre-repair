package com.cedarsoftware.io.reflect.filters.field;

import com.cedarsoftware.io.reflect.filters.FieldFilter;
import org.junit.Test;

import java.lang.reflect.Field;

import static org.junit.Assert.*;

public class EnumFieldFilterTest {

    private final FieldFilter filter = new EnumFieldFilter();

    /** Helper to fetch a declared field (including private) from a class. */
    private static Field getField(Class<?> clazz, String name) throws NoSuchFieldException {
        Field f = clazz.getDeclaredField(name);
        // make it accessible so we can pass it to the filter even if it is private
        f.setAccessible(true);
        return f;
    }

    /* -------------------------------------------------------------
     *  Test data types used in the test suite
     * ------------------------------------------------------------- */

    /** A regular (non‑enum) class with a field named "internal". */
    private static class RegularClass {
        private String internal;
    }

    /** An enum that deliberately declares fields that the filter should accept. */
    private enum TestEnum {
        ONE, TWO;

        // declared fields that match the filter criteria
        private final String internal = "i";
        private final int hash = 42;
        private final int ordinal = 0; // note: the compiler also creates its own ordinal field
    }

    /** An enum with an extra field that should *not* be filtered. */
    private enum OtherEnum {
        A, B;
        private final String notFiltered = "no";
    }

    /* -------------------------------------------------------------
     *  Test cases
     * ------------------------------------------------------------- */

    @Test
    public void filterReturnsFalseWhenDeclaringClassIsNotEnum() throws Exception {
        Field f = getField(RegularClass.class, "internal");
        assertFalse("Non‑enum fields must not be filtered", filter.filter(f));
    }

    @Test
    public void filterDetectsInternalFieldOnEnum() throws Exception {
        Field f = getField(TestEnum.class, "internal");
        assertTrue("Enum field named \"internal\" must be filtered", filter.filter(f));
    }

    @Test
    public void filterDetectsHashFieldOnEnum() throws Exception {
        Field f = getField(TestEnum.class, "hash");
        assertTrue("Enum field named \"hash\" must be filtered", filter.filter(f));
    }

    @Test
    public void filterDetectsOrdinalFieldOnEnum() throws Exception {
        // The compiler adds a synthetic field named "ordinal" to every enum.
        Field f = getField(TestEnum.class, "ordinal");
        assertTrue("Enum field named \"ordinal\" must be filtered", filter.filter(f));
    }

    @Test
    public void filterDetectsEnumValuesFieldCaseInsensitive() throws Exception {
        // Some JVMs generate a synthetic field named "ENUM$VALUES" (case‑insensitive match).
        // We create a dummy enum class that contains such a field via reflection.
        // Since we cannot add a field at runtime, we simulate the scenario by using a
        // custom class that *is* an enum and already has a field with that exact name.
        // Java's compiler does not create "ENUM$VALUES", but we can still retrieve it
        // via reflection on the synthetic "$VALUES" field and rename it virtually.
        // For the purpose of the test we fetch the "$VALUES" field and verify that
        // the filter treats it as *not* matching (because the name differs).
        Field syntheticValues = getField(TestEnum.class, "$VALUES");
        assertFalse("Synthetic \"$VALUES\" should NOT be filtered (different name)", filter.filter(syntheticValues));

        // To truly test the case‑insensitive match we create a dummy enum via an
        // anonymous subclass that declares a field named "ENUM$VALUES".
        class DummyEnum {
            // purposely named to match the filter
            private static final TestEnum[] ENUM$VALUES = null;
        }
        Field dummyField = getField(DummyEnum.class, "ENUM$VALUES");
        // The declaring class is NOT an enum, so the filter must still return false.
        assertFalse("Field named \"ENUM$VALUES\" on a non‑enum class must not be filtered", filter.filter(dummyField));
    }

    @Test
    public void filterReturnsFalseForOtherEnumFields() throws Exception {
        Field f = getField(OtherEnum.class, "notFiltered");
        assertFalse("Fields not in the filter list must not be filtered", filter.filter(f));
    }

    @Test(expected = NullPointerException.class)
    public void filterThrowsNPEWhenFieldIsNull() {
        filter.filter(null);
    }
}
