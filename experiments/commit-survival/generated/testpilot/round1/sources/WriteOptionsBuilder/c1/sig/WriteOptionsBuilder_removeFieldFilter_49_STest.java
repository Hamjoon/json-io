package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptionsBuilder;
import com.cedarsoftware.io.WriteOptions;
import com.cedarsoftware.io.reflect.filters.field.EnumFieldFilter;
import org.junit.Test;

import static org.junit.Assert.*;

public class WriteOptionsBuilder_removeFieldFilter_49_STest {

    @Test
    public void testRemoveFieldFilter() {
        // Arrange – create a builder and register a field filter
        WriteOptionsBuilder builder = new WriteOptionsBuilder();
        String filterName = "myEnumFilter";
        builder.addFieldFilter(filterName, new EnumFieldFilter());

        // Act – verify the filter is present
        WriteOptions beforeRemoval = builder.build();
        assertTrue("Filter should be present after addition",
                beforeRemoval.getFieldFilters().containsKey(filterName));

        // Act – remove the filter
        builder.removeFieldFilter(filterName);

        // Assert – the filter must no longer be present
        WriteOptions afterRemoval = builder.build();
        assertFalse("Filter should be removed after calling removeFieldFilter",
                afterRemoval.getFieldFilters().containsKey(filterName));
    }
}
