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
        Field publicField = Sample.class.getDeclaredField("publicField");
        Field privateField = Sample.class.getDeclaredField("privateField");
        Field staticField = Sample.class.getDeclaredField("staticField");
        Field finalField = Sample.class.getDeclaredField("finalField");
        Field transientField = Sample.class.getDeclaredField("transientField");
        Field volatileField = Sample.class.getDeclaredField("volatileField");

        // Mask that excludes STATIC and FINAL fields.
        int mask = Modifier.STATIC | Modifier.FINAL;
        FieldFilter filter = new ModifierMaskFilter(mask);

        // Fields that match the mask should be filtered out (filter returns false).
        assertThat("static field should be filtered out", filter.filter(staticField), is(false));
        assertThat("final field should be filtered out", filter.filter(finalField), is(false));

        // All other fields should pass the filter (filter returns true).
        assertThat("public field should pass", filter.filter(publicField), is(true));
        assertThat("private field should pass", filter.filter(privateField), is(true));
        assertThat("transient field should pass", filter.filter(transientField), is(true));
        assertThat("volatile field should pass", filter.filter(volatileField), is(true));

        // Additional check: mask that excludes PRIVATE fields.
        FieldFilter privateMaskFilter = new ModifierMaskFilter(Modifier.PRIVATE);
        assertThat("private field should be filtered out with PRIVATE mask", privateMaskFilter.filter(privateField), is(false));
        assertThat("public field should pass with PRIVATE mask", privateMaskFilter.filter(publicField), is(true));
    }
}
