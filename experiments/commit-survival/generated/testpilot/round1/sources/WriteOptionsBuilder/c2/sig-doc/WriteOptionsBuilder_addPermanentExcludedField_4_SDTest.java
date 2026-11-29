package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptionsBuilder;
import com.cedarsoftware.io.WriteOptions;
import com.cedarsoftware.io.reflect.filters.field.FieldFilter;
import org.junit.Test;

import java.lang.reflect.Field;

import static org.junit.Assert.*;

public class WriteOptionsBuilder_addPermanentExcludedField_4_SDTest {

    // Simple POJO used for the test
    public static class Sample {
        public int secret = 42;
        public int visible = 7;
    }

    @Test
    public void testAddPermanentExcludedField() throws Exception {
        // -----------------------------------------------------------------
        // 1. Verify that before adding a permanent exclusion the field is NOT excluded
        // -----------------------------------------------------------------
        WriteOptionsBuilder builderBefore = WriteOptionsBuilder.builder();
        WriteOptions optionsBefore = builderBefore.build();
        FieldFilter filterBefore = optionsBefore.getFieldFilter();

        Field secretField = Sample.class.getDeclaredField("secret");
        Field visibleField = Sample.class.getDeclaredField("visible");

        assertFalse("Field 'secret' should NOT be excluded before adding permanent exclusion",
                filterBefore.exclude(secretField));
        assertFalse("Field 'visible' should NOT be excluded before adding permanent exclusion",
                filterBefore.exclude(visibleField));

        // -----------------------------------------------------------------
        // 2. Add a permanent excluded field for Sample.secret
        // -----------------------------------------------------------------
        WriteOptionsBuilder.addPermanentExcludedField(Sample.class, "secret");

        // -----------------------------------------------------------------
        // 3. Build a new WriteOptions and verify that the field is now excluded
        // -----------------------------------------------------------------
        WriteOptionsBuilder builderAfter = WriteOptionsBuilder.builder();
        WriteOptions optionsAfter = builderAfter.build();
        FieldFilter filterAfter = optionsAfter.getFieldFilter();

        assertTrue("Field 'secret' should be excluded after permanent registration",
                filterAfter.exclude(secretField));
        assertFalse("Field 'visible' should still be included after permanent registration",
                filterAfter.exclude(visibleField));
    }
}
