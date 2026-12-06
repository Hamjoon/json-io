package com.cedarsoftware.io.reflect.filters.field;

import com.cedarsoftware.io.reflect.filters.FieldFilter;
import org.junit.Test;

import java.lang.reflect.Field;

import static org.junit.Assert.*;

public class EnumFieldFilterTest {

    // -----------------------------------------------------------------
    // Helper types used for the tests
    // -----------------------------------------------------------------
    private static class PlainClass {
        public int someField;
    }

    private enum SampleEnum {
        ONE, TWO;

        // fields that should be filtered
        public static final SampleEnum[] ENUM$VALUES = null; // case‑sensitive match
        public static final SampleEnum[] enum$values = null; // case‑insensitive match
        public static final int internal = 0;
        public static final int hash = 1;
        public static final int ordinal = 2;

        // a field that must NOT be filtered
        public static final String notFiltered = "no";
    }

    // -----------------------------------------------------------------
    // 1️⃣ Basic functionality tests
    // -----------------------------------------------------------------
    @Test
    public void testFilterReturnsFalseForNonEnumClass() throws Exception {
        Field field = PlainClass.class.getDeclaredField("someField");
        FieldFilter filter = new EnumFieldFilter();

        assertFalse("Non‑enum class fields must not be filtered", filter.filter(field));
    }

    @Test
    public void testFilterReturnsFalseForEnumFieldNotInList() throws Exception {
        Field field = SampleEnum.class.getDeclaredField("notFiltered");
        FieldFilter filter = new EnumFieldFilter();

        assertFalse("Enum fields that are not in the filter list must return false", filter.filter(field));
    }

    @Test
    public void testFilterReturnsTrueForInternalField() throws Exception {
        Field field = SampleEnum.class.getDeclaredField("internal");
        FieldFilter filter = new EnumFieldFilter();

        assertTrue("Field named \"internal\" must be filtered (true)", filter.filter(field));
    }

    @Test
    public void testFilterReturnsTrueForEnumValuesFieldExactCase() throws Exception {
        Field field = SampleEnum.class.getDeclaredField("ENUM$VALUES");
        FieldFilter filter = new EnumFieldFilter();

        assertTrue("Field named \"ENUM$VALUES\" must be filtered (true)", filter.filter(field));
    }

    @Test
    public void testFilterReturnsTrueForEnumValuesFieldDifferentCase() throws Exception {
        Field field = SampleEnum.class.getDeclaredField("enum$values");
        FieldFilter filter = new EnumFieldFilter();

        assertTrue("Field named \"enum$values\" (different case) must be filtered (true)", filter.filter(field));
    }

    @Test
    public void testFilterReturnsTrueForHashField() throws Exception {
        Field field = SampleEnum.class.getDeclaredField("hash");
        FieldFilter filter = new EnumFieldFilter();

        assertTrue("Field named \"hash\" must be filtered (true)", filter.filter(field));
    }

    @Test
    public void testFilterReturnsTrueForOrdinalField() throws Exception {
        Field field = SampleEnum.class.getDeclaredField("ordinal");
        FieldFilter filter = new EnumFieldFilter();

        assertTrue("Field named \"ordinal\" must be filtered (true)", filter.filter(field));
    }

    // -----------------------------------------------------------------
    // 2️⃣ Edge‑case / exception tests
    // -----------------------------------------------------------------
    @Test(expected = NullPointerException.class)
    public void testFilterThrowsNPEWhenFieldIsNull() {
        FieldFilter filter = new EnumFieldFilter();
        filter.filter(null); // should throw NPE because the implementation dereferences the argument
    }

    @Test
    public void testFilterHandlesSyntheticEnumFieldGracefully() throws Exception {
        // The compiler generates a synthetic field named "$VALUES" for enums.
        // We obtain it via reflection and ensure the filter does NOT throw.
        Field[] fields = SampleEnum.class.getDeclaredFields();
        Field synthetic = null;
        for (Field f : fields) {
            if (f.isSynthetic() || "$VALUES".equals(f.getName())) {
                synthetic = f;
                break;
            }
        }
        // Guard: if the JVM version does not expose a synthetic field, the test is still valid.
        if (synthetic != null) {
            FieldFilter filter = new EnumFieldFilter();
            // The synthetic field name is NOT one of the filtered names, so result should be false.
            assertFalse("Synthetic enum field should not be filtered", filter.filter(synthetic));
        }
    }
}
