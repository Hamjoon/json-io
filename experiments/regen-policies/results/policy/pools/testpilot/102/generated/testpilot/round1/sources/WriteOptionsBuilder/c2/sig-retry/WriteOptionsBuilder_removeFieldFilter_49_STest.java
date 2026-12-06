package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptionsBuilder;
import com.cedarsoftware.io.reflect.filters.FieldFilter;
import com.cedarsoftware.io.WriteOptions;
import org.junit.Test;

import java.lang.reflect.Field;
import java.util.Map;

import static org.junit.Assert.*;

public class WriteOptionsBuilder_removeFieldFilter_49_STest {

    @Test
    public void testRemoveFieldFilter() throws Exception {
        // Arrange – create a builder and add a named field filter
        WriteOptionsBuilder builder = new WriteOptionsBuilder();

        // Use an anonymous class as a dummy FieldFilter (the filter logic is irrelevant for this test)
        FieldFilter dummyFilter = new FieldFilter() {
            @Override
            public boolean accept(Field field, Object value, WriteOptions options) {
                return true;
            }
        };

        // The WriteOptionsBuilder API provides addFieldFilter(String, FieldFilter)
        builder.addFieldFilter("myTestFilter", dummyFilter);

        // Verify that the filter was added (using reflection to inspect the private map)
        Field mapField = WriteOptionsBuilder.class.getDeclaredField("fieldFilters");
        mapField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<String, FieldFilter> filterMap = (Map<String, FieldFilter>) mapField.get(builder);
        assertTrue("Filter map should contain the added filter", filterMap.containsKey("myTestFilter"));
        assertEquals("Stored filter should be the same instance that was added", dummyFilter, filterMap.get("myTestFilter"));

        // Act – remove the filter by name
        builder.removeFieldFilter("myTestFilter");

        // Assert – the filter map no longer contains the removed filter
        assertFalse("Filter map should no longer contain the removed filter", filterMap.containsKey("myTestFilter"));

        // Also verify that removing a non‑existent filter does not throw and leaves the map unchanged
        builder.removeFieldFilter("nonExistentFilter"); // should be a no‑op
        // map should still be empty
        assertTrue("Filter map should remain empty after attempting to remove a non‑existent filter", filterMap.isEmpty());
    }
}
