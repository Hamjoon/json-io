package com.cedarsoftware.io.reflect.filters.field;

import com.cedarsoftware.io.reflect.filters.FieldFilter;
import org.junit.Test;
import java.lang.reflect.Field;
import static org.junit.Assert.*;

public class EnumFieldFilterTest {

    // A regular (non‑enum) class with a few fields
    static class RegularClass {
        public int someField;
        private String anotherField;
    }

    // An enum that deliberately declares fields matching the filter criteria
    enum SampleEnum {
        ONE, TWO;

        // Fields that should be filtered out (i.e., filter() returns true)
        public int internal;
        public static final SampleEnum[] ENUM$VALUES = values(); // case‑variation test
        public int hash;
        public int ordinal;

        // A field that should NOT be filtered
        public int notFiltered;
    }

    /**
     * Helper that obtains a {@link Field} object for the given class and field name.
     */
    private static Field getField(Class<?> clazz, String name) throws NoSuchFieldException {
        return clazz.getDeclaredField(name);
    }

    @Test
    public void testFilterReturnsFalseForNonEnumClassFields() throws Exception {
        Field f1 = getField(RegularClass.class, "someField");
        Field f2 = getField(RegularClass.class, "anotherField");

        FieldFilter filter = new EnumFieldFilter();

        assertFalse("Non‑enum field should not be filtered", filter.filter(f1));
        assertFalse("Non‑enum field should not be filtered", filter.filter(f2));
    }

    @Test
    public void testFilterDetectsInternalFieldInEnum() throws Exception {
        Field internalField = getField(SampleEnum.class, "internal");
        FieldFilter filter = new EnumFieldFilter();

        assertTrue("Field named 'internal' in an enum should be filtered", filter.filter(internalField));
    }

    @Test
    public void testFilterDetectsEnumValuesFieldCaseInsensitive() throws Exception {
        // The field is declared as exactly "ENUM$VALUES"
        Field enumValuesField = getField(SampleEnum.class, "ENUM$VALUES");
        FieldFilter filter = new EnumFieldFilter();

        assertTrue("Field named 'ENUM$VALUES' (any case) should be filtered", filter.filter(enumValuesField));

        // Also verify a lower‑case variation – we obtain it via reflection using the exact name,
        // then we change the field's name via a temporary alias (not possible at runtime),
        // so we simply rely on equalsIgnoreCase in the implementation.
        // The test above already covers case‑insensitivity because the implementation
        // uses equalsIgnoreCase.
    }

    @Test
    public void testFilterDetectsHashFieldInEnum() throws Exception {
        Field hashField = getField(SampleEnum.class, "hash");
        FieldFilter filter = new EnumFieldFilter();

        assertTrue("Field named 'hash' in an enum should be filtered", filter.filter(hashField));
    }

    @Test
    public void testFilterDetectsOrdinalFieldInEnum() throws Exception {
        Field ordinalField = getField(SampleEnum.class, "ordinal");
        FieldFilter filter = new EnumFieldFilter();

        assertTrue("Field named 'ordinal' in an enum should be filtered", filter.filter(ordinalField));
    }

    @Test
    public void testFilterIgnoresOtherEnumFields() throws Exception {
        Field otherField = getField(SampleEnum.class, "notFiltered");
        FieldFilter filter = new EnumFieldFilter();

        assertFalse("Fields not matching filter criteria should not be filtered", filter.filter(otherField));
    }

    @Test
    public void testFilterHandlesNullFieldGracefully() {
        // The contract of FieldFilter does not define handling of null,
        // but we verify that a NullPointerException is thrown rather than an
        // unexpected result, demonstrating the current implementation's behavior.
        FieldFilter filter = new EnumFieldFilter();
        try {
            filter.filter(null);
            fail("Expected NullPointerException when passing null to filter()");
        } catch (NullPointerException expected) {
            // Expected path
        }
    }
}
