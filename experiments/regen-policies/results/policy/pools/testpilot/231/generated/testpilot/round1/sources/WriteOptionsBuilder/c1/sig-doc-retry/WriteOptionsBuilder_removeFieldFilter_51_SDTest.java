package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptionsBuilder;
import com.cedarsoftware.io.reflect.filters.FieldFilter;
import org.junit.Test;

import java.lang.reflect.Field;
import java.util.List;
import java.util.Map;

import static org.junit.Assert.*;

public class WriteOptionsBuilder_removeFieldFilter_51_SDTest {

    @Test
    public void testRemoveFieldFilter() throws Exception {
        // Arrange – create a builder and a named field filter
        WriteOptionsBuilder builder = new WriteOptionsBuilder();

        FieldFilter dummyFilter = new FieldFilter() {
            @Override
            public boolean filter(Field field) {
                // simple filter that always includes the field
                return true;
            }
        };

        // Add the filter with a specific name
        builder.addFieldFilter("myTestFilter", dummyFilter);

        // Use reflection to obtain the internal map that holds named filters
        Field namedMapField = WriteOptionsBuilder.class.getDeclaredField("namedFieldFilters");
        namedMapField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<String, FieldFilter> namedFilters = (Map<String, FieldFilter>) namedMapField.get(builder);
        assertNotNull("namedFieldFilters map should exist", namedFilters);
        assertTrue("namedFieldFilters should contain the added filter",
                namedFilters.containsKey("myTestFilter"));
        assertSame("The stored filter should be the same instance we added",
                dummyFilter, namedFilters.get("myTestFilter"));

        // Also capture the overall field filter list size before removal
        Field listField = WriteOptionsBuilder.class.getDeclaredField("fieldFilters");
        listField.setAccessible(true);
        @SuppressWarnings("unchecked")
        List<FieldFilter> filterList = (List<FieldFilter>) listField.get(builder);
        int sizeBefore = filterList.size();

        // Act – remove the filter by name
        builder.removeFieldFilter("myTestFilter");

        // Assert – the named map no longer contains the filter
        assertFalse("namedFieldFilters should no longer contain the removed filter",
                namedFilters.containsKey("myTestFilter"));

        // Assert – the overall filter list size decreased by one
        int sizeAfter = filterList.size();
        assertEquals("fieldFilters list size should decrease by one after removal",
                sizeBefore - 1, sizeAfter);
    }
}
