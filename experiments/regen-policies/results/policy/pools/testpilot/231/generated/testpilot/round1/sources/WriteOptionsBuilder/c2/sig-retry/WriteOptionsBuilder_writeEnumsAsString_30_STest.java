package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptionsBuilder;
import com.cedarsoftware.io.WriteOptions;
import com.cedarsoftware.io.reflect.filters.FieldFilter;
import com.cedarsoftware.io.reflect.filters.field.EnumFieldFilter;
import org.junit.Test;

import java.util.List;

import static org.junit.Assert.*;

public class WriteOptionsBuilder_writeEnumsAsString_30_STest {

    @Test
    public void testWriteEnumsAsString() {
        // Arrange: obtain a fresh builder
        WriteOptionsBuilder builder = new WriteOptionsBuilder();

        // Act: enable enum‑as‑string handling and build the options
        WriteOptions options = builder.writeEnumsAsString()
                                      .build();

        // Assert: the resulting WriteOptions must contain an EnumFieldFilter
        List<FieldFilter> filters = options.getFieldFilters();
        assertNotNull("Field filters should not be null", filters);
        assertFalse("Field filters should not be empty", filters.isEmpty());

        boolean hasEnumFilter = filters.stream()
                .anyMatch(f -> f instanceof EnumFieldFilter);
        assertTrue("Field filters should contain an EnumFieldFilter", hasEnumFilter);
    }
}
