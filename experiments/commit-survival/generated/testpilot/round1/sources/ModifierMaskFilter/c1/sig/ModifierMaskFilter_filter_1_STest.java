package com.cedarsoftware.io.reflect.filters.field;

import com.cedarsoftware.io.reflect.filters.field.ModifierMaskFilter;
import com.cedarsoftware.io.reflect.filters.FieldFilter;
import org.junit.Test;
import java.lang.reflect.Field;
import java.lang.reflect.Modifier;
import static org.junit.Assert.*;

public class ModifierMaskFilter_filter_1_STest {

    // Simple class with fields of various modifiers for testing
    private static class TestClass {
        public int publicField;                 // no special modifiers
        private static int staticField;         // static
        protected final int finalField = 0;    // final
        volatile long volatileField;            // volatile (should be ignored by mask)
        transient String transientField;        // transient (should be ignored by mask)
    }

    @Test
    public void testFilter() throws Exception {
        // Obtain all declared fields of TestClass
        Field[] fields = TestClass.class.getDeclaredFields();

        // Create a filter that excludes STATIC and FINAL fields
        int mask = Modifier.STATIC | Modifier.FINAL;
        FieldFilter filter = new ModifierMaskFilter(mask);

        // Expected results: true means the field passes the filter (i.e., is NOT excluded)
        // false means the field is filtered out.
        for (Field field : fields) {
            int mods = field.getModifiers();
            boolean expected = (mods & mask) == 0; // passes when none of the masked bits are set
            boolean actual = filter.filter(field);
            assertEquals(
                "Field '" + field.getName() + "' with modifiers " + Modifier.toString(mods) +
                " should " + (expected ? "pass" : "be filtered out"),
                expected,
                actual
            );
        }

        // Additional sanity check: a mask of 0 should let every field pass
        FieldFilter noMaskFilter = new ModifierMaskFilter(0);
        for (Field field : fields) {
            assertTrue("With mask 0, field '" + field.getName() + "' should pass", noMaskFilter.filter(field));
        }
    }
}
