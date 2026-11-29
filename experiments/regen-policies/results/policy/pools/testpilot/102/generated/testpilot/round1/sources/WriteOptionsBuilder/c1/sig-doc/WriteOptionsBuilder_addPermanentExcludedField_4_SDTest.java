package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptionsBuilder;
import com.cedarsoftware.io.WriteOptions;
import com.cedarsoftware.io.reflect.filters.FieldFilter;
import org.junit.Test;

import java.lang.reflect.Field;

import static org.hamcrest.CoreMatchers.is;
import static org.hamcrest.MatcherAssert.assertThat;

/**
 * Tests the permanent‑field exclusion feature of {@link WriteOptionsBuilder}.
 */
public class WriteOptionsBuilder_addPermanentExcludedField_4_SDTest {

    /** Simple POJO used for the test. */
    public static class Sample {
        public String secret;   // field that will be permanently excluded
        public String visible;  // field that should remain visible
    }

    @Test
    public void testAddPermanentExcludedField() throws Exception {
        // -----------------------------------------------------------------
        // Arrange – make sure the field is not excluded before we add it.
        // -----------------------------------------------------------------
        WriteOptions before = WriteOptionsBuilder.builder().build();
        FieldFilter beforeFilter = before.getFieldFilter();
        Field secretField = Sample.class.getDeclaredField("secret");
        Field visibleField = Sample.class.getDeclaredField("visible");
        // By default both fields are accepted (the secret field is not yet excluded)
        assertThat(beforeFilter.accept(secretField), is(true));
        assertThat(beforeFilter.accept(visibleField), is(true));

        // -----------------------------------------------------------------
        // Act – add a permanent exclusion for Sample.secret
        // -----------------------------------------------------------------
        WriteOptionsBuilder.addPermanentExcludedField(Sample.class, "secret");

        // -----------------------------------------------------------------
        // Assert – a newly created WriteOptions must now reject the field.
        // -----------------------------------------------------------------
        WriteOptions after = WriteOptionsBuilder.builder().build();
        FieldFilter afterFilter = after.getFieldFilter();

        // The permanently excluded field must be rejected.
        assertThat(afterFilter.accept(secretField), is(false));

        // All other fields must still be accepted.
        assertThat(afterFilter.accept(visibleField), is(true));
    }
}
