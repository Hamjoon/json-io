package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptionsBuilder;
import com.cedarsoftware.io.reflect.filters.field.FieldFilter;
import com.cedarsoftware.io.reflect.filters.field.StaticFieldFilter;
import org.junit.Test;

import java.lang.reflect.Field;
import java.util.Map;

import static org.junit.Assert.*;

public class WriteOptionsBuilder_removeFieldFilter_49_SDTest {

    @Test
    public void testRemoveFieldFilter() throws Exception {
        // Arrange – create a builder and add a named field filter
        WriteOptionsBuilder builder = new WriteOptionsBuilder();
        String filterName = "myStaticFilter";
        builder.addFieldFilter(filterName, new StaticFieldFilter());

        // Use reflection to obtain the internal map that stores named field filters
        Field mapField = WriteOptionsBuilder.class.getDeclaredField("fieldFilters");
        mapField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<String, FieldFilter> filterMap = (Map<String, FieldFilter>) mapField.get(builder);

        // Verify the filter was added
        assertTrue("Filter map should contain the added filter before removal",
                filterMap.containsKey(filterName));

        // Act – remove the filter by name
        builder.removeFieldFilter(filterName);

        // Assert – the filter map no longer contains the filter
        assertFalse("Filter map should not contain the filter after removal",
                filterMap.containsKey(filterName));
    }
}
