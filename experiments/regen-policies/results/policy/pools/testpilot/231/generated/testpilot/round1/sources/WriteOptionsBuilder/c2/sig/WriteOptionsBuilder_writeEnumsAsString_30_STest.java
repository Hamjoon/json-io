package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptionsBuilder;
import com.cedarsoftware.io.WriteOptions;
import com.cedarsoftware.io.reflect.filters.FieldFilter;
import com.cedarsoftware.io.reflect.filters.field.EnumFieldFilter;
import org.junit.Test;
import static org.junit.Assert.*;

public class WriteOptionsBuilder_writeEnumsAsString_30_STest {

    @Test
    public void testWriteEnumsAsString() {
        // Arrange: obtain a fresh builder
        WriteOptionsBuilder builder = WriteOptionsBuilder.builder();

        // Act: enable enum‑as‑string handling and build the options
        WriteOptions options = builder.writeEnumsAsString()
                                      .build();

        // Assert: the resulting WriteOptions must contain an EnumFieldFilter
        FieldFilter filter = options.getFieldFilter();
        assertNotNull("Field filter should not be null", filter);
        assertTrue("Field filter should be an instance of EnumFieldFilter",
                   filter instanceof EnumFieldFilter);
    }
}
