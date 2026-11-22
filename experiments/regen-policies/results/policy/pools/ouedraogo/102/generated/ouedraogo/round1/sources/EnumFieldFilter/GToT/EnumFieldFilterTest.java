package com.cedarsoftware.io.reflect.filters.field;

import com.cedarsoftware.io.reflect.filters.FieldFilter;
import org.junit.Test;
import java.lang.reflect.Field;
import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

public class EnumFieldFilterTest {

    private final FieldFilter filter = new EnumFieldFilter();

    /** Helper enum used for reflection tests */
    private enum SampleEnum {
        ONE, TWO;
        // Declared fields that the filter should recognise
        public int internal;
        public int hash;
        // An ordinary field that should NOT be filtered
        public String ordinary;
    }

    /** Helper normal class (non‑enum) */
    private static class NormalClass {
        public int internal;
    }

    @Test
    public void testFilterReturnsFalseForNonEnumField() throws Exception {
        Field field = NormalClass.class.getDeclaredField("internal");
        assertFalse("Field from non‑enum class must not be filtered", filter.filter(field));
    }

    @Test
    public void testFilterReturnsTrueForInternalField() throws Exception {
        Field field = SampleEnum.class.getDeclaredField("internal");
        assertTrue("Enum field named 'internal' must be filtered", filter.filter(field));
    }

    @Test
    public void testFilterReturnsTrueForHashField() throws Exception {
        Field field = SampleEnum.class.getDeclaredField("hash");
        assertTrue("Enum field named 'hash' must be filtered", filter.filter(field));
    }

    @Test
    public void testFilterReturnsFalseForOtherEnumField() throws Exception {
        // Ordinary user‑defined field
        Field field = SampleEnum.class.getDeclaredField("ordinary");
        assertFalse("Ordinary enum field must not be filtered", filter.filter(field));
    }

    @Test
    public void testFilterReturnsFalseForSyntheticValuesField() throws Exception {
        // The compiler creates a synthetic static field named "$VALUES".
        // It does NOT match "ENUM$VALUES" (case‑insensitive) and therefore must not be filtered.
        Field[] fields = SampleEnum.class.getDeclaredFields();
        Field valuesField = null;
        for (Field f : fields) {
            if (f.getName().equals("$VALUES")) {
                valuesField = f;
                break;
            }
        }
        if (valuesField != null) {
            assertFalse("Synthetic $VALUES field must not be filtered", filter.filter(valuesField));
        } else {
            // JDK implementations always generate this field, but guard against unexpected environments.
            System.out.println("Synthetic $VALUES field not found – test skipped.");
        }
    }

    @Test(expected = NullPointerException.class)
    public void testFilterNullFieldThrowsNPE() {
        filter.filter(null);
    }
}
