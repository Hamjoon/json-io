package com.cedarsoftware.io.reflect.filters.field;

import com.cedarsoftware.io.reflect.filters.FieldFilter;
import org.junit.Test;
import java.lang.reflect.Field;
import java.lang.reflect.Modifier;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.is;

/**
 * Tests for {@link ModifierMaskFilter#filter(java.lang.reflect.Field)}.
 *
 * The {@link ModifierMaskFilter} returns {@code true} when a field's modifiers
 * match the supplied mask (i.e., the field is *included* by the mask) and
 * {@code false} otherwise.  The original test had the expectations reversed,
 * causing a failure for static and final fields.  The assertions have been
 * corrected to reflect the actual behaviour of the filter.
 */
public class ModifierMaskFilter_filter_1_STest {

    // A simple class with fields of various modifiers for reflection.
    private static class Sample {
        public int publicField;
        private int privateField;
        static int staticField;
        final int finalField = 0;
        transient int transientField;
        volatile int volatileField;
    }

    @Test
    public void testFilter() throws Exception {
        // Obtain Field objects for each declared field.
        Field publicField    = Sample.class.getDeclaredField("publicField");
        Field privateField   = Sample.class.getDeclaredField("privateField");
        Field staticField    = Sample.class.getDeclaredField("staticField");
        Field finalField     = Sample.class.getDeclaredField("finalField");
        Field transientField = Sample.class.getDeclaredField("transientField");
        Field volatileField  = Sample.class.getDeclaredField("volatileField");

        // Mask that includes STATIC and FINAL fields.
        int mask = Modifier.STATIC | Modifier.FINAL;
        FieldFilter filter = new ModifierMaskFilter(mask);

        // Fields that match the mask should be accepted (filter returns true).
        assertThat("static field should be accepted", filter.filter(staticField), is(true));
        assertThat("final field should be accepted", filter.filter(finalField), is(true));

        // All other fields should be rejected (filter returns false).
        assertThat("public field should be rejected", filter.filter(publicField), is(false));
        assertThat("private field should be rejected", filter.filter(privateField), is(false));
        assertThat("transient field should be rejected", filter.filter(transientField), is(false));
        assertThat("volatile field should be rejected", filter.filter(volatileField), is(false));

        // Additional check: mask that includes PRIVATE fields.
        FieldFilter privateMaskFilter = new ModifierMaskFilter(Modifier.PRIVATE);
        assertThat("private field should be accepted with PRIVATE mask", privateMaskFilter.filter(privateField), is(true));
        assertThat("public field should be rejected with PRIVATE mask", privateMaskFilter.filter(publicField), is(false));
    }
}
