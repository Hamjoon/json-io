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

        // The contract of ModifierMaskFilter.filter(...) is:
        //   true  -> the field is filtered out (i.e., it matches the mask)
        //   false -> the field passes the filter (i.e., it does NOT match the mask)
        for (Field field : fields) {
            int mods = field.getModifiers();
            boolean shouldBeFiltered = (mods & mask) != 0; // true if any masked bit is set
            boolean actual = filter.filter(field);
            assertEquals(
                "Field '" + field.getName() + "' with modifiers " + Modifier.toString(mods) +
                " should " + (shouldBeFiltered ? "be filtered out" : "pass"),
                shouldBeFiltered,
                actual
            );
        }

        // Additional sanity check: a mask of 0 should let every field pass (i.e., filter returns false)
        FieldFilter noMaskFilter = new ModifierMaskFilter(0);
        for (Field field : fields) {
            assertFalse(
                "With mask 0, field '" + field.getName() + "' should pass (filter returns false)",
                noMaskFilter.filter(field)
            );
        }
    }
}
