package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptionsBuilder;
import com.cedarsoftware.io.WriteOptions;
import com.cedarsoftware.io.reflect.Accessor;
import com.cedarsoftware.io.reflect.filters.FieldFilter;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests for {@link WriteOptionsBuilder#addExcludedField(Class, String)}.
 */
public class WriteOptionsBuilder_addExcludedField_38_STest {

    // Simple POJO used for the test
    public static class Sample {
        public String keep = "keep";
        public String exclude = "exclude";
    }

    @Test
    public void testAddExcludedField() {
        // Build WriteOptions with an excluded field
        WriteOptionsBuilder builder = WriteOptionsBuilder.builder()
                .addExcludedField(Sample.class, "exclude");
        WriteOptions options = builder.build();

        // Obtain the field filter that the builder created
        FieldFilter filter = options.getFieldFilter();
        assertNotNull("FieldFilter should not be null", filter);

        // Mock an Accessor representing the excluded field
        Accessor excludedAccessor = Mockito.mock(Accessor.class);
        Mockito.when(excludedAccessor.getName()).thenReturn("exclude");
        Mockito.when(excludedAccessor.getDeclaringClass()).thenReturn(Sample.class);

        // Mock an Accessor representing a non‑excluded field
        Accessor keepAccessor = Mockito.mock(Accessor.class);
        Mockito.when(keepAccessor.getName()).thenReturn("keep");
        Mockito.when(keepAccessor.getDeclaringClass()).thenReturn(Sample.class);

        // The filter must reject the excluded field
        assertFalse("Excluded field should be filtered out",
                filter.include(null, excludedAccessor));

        // The filter must accept other fields
        assertTrue("Non‑excluded field should be allowed",
                filter.include(null, keepAccessor));
    }
}
