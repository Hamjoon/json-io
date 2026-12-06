package com.cedarsoftware.io.reflect.filters.field;

import com.cedarsoftware.io.reflect.filters.field.ModifierMaskFilter;
import com.cedarsoftware.io.reflect.filters.FieldFilter;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

import java.lang.reflect.Field;
import java.lang.reflect.Modifier;

/**
 * Tests for {@link ModifierMaskFilter#filter(java.lang.reflect.Field)}.
 */
public class ModifierMaskFilter_filter_1_STest {

    // A simple class with fields of various modifiers to exercise the filter.
    private static class Sample {
        public int      publicField;
        private int     privateField;
        protected int   protectedField;
        static int      staticField;
        final int       finalField = 0;
        transient int   transientField;
        volatile int    volatileField;
    }

    @Test
    public void testFilter() throws Exception {
        // Build a mask that selects STATIC and TRANSIENT fields.
        int mask = Modifier.STATIC | Modifier.TRANSIENT;
        FieldFilter filter = new ModifierMaskFilter(mask);

        // Retrieve all declared fields from the Sample class.
        Field[] fields = Sample.class.getDeclaredFields();

        // Verify each field's outcome against the actual behaviour of ModifierMaskFilter.
        // The filter returns true when a field's modifiers intersect the mask (i.e., the field is
        // static or transient in this case) and false otherwise.
        for (Field f : fields) {
            boolean isStaticOrTransient = (f.getModifiers() & mask) != 0;
            boolean expected = isStaticOrTransient; // filter returns true for masked fields
            boolean actual = filter.filter(f);
            assertThat("Field '" + f.getName() + "' filter result", actual, Matchers.is(expected));
        }
    }
}
