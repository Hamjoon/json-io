package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptionsBuilder;
import com.cedarsoftware.io.reflect.filters.field.EnumFieldFilter;
import com.cedarsoftware.io.reflect.filters.field.StaticFieldFilter;
import com.cedarsoftware.io.reflect.filters.FieldFilter;
import org.junit.Test;

import java.lang.reflect.Field;
import java.util.Map;

import static org.junit.Assert.*;

public class WriteOptionsBuilder_addFieldFilter_50_SDUTest {

    @Test
    public void testAddFieldFilter() throws Exception {
        // Arrange – create a builder and a simple FieldFilter implementation
        WriteOptionsBuilder builder = new WriteOptionsBuilder();
        FieldFilter dummyFilter = new FieldFilter() {
            @Override
            public boolean shouldExclude(java.lang.reflect.Field f) {
                // never exclude – the logic is irrelevant for this test
                return false;
            }
        };

        // Act – add the filter under a known name
        builder.addFieldFilter("dummy-filter", dummyFilter);

        // Assert – the internal map of field filters now contains the entry.
        // The map is a private field called "fieldFilters" inside WriteOptionsBuilder.
        Field mapField = WriteOptionsBuilder.class.getDeclaredField("fieldFilters");
        mapField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<String, FieldFilter> filterMap = (Map<String, FieldFilter>) mapField.get(builder);

        assertNotNull("The fieldFilters map should have been created", filterMap);
        assertTrue("The map should contain the added filter name", filterMap.containsKey("dummy-filter"));
        assertSame("The stored filter should be the same instance that was added",
                dummyFilter, filterMap.get("dummy-filter"));
    }
}
