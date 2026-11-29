package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptionsBuilder;
import com.cedarsoftware.io.reflect.filters.FieldFilter;
import com.cedarsoftware.io.WriteOptions;
import org.junit.Test;

import java.lang.reflect.Field;
import java.util.Map;

import static org.junit.Assert.*;

public class WriteOptionsBuilder_addFieldFilter_48_SDTest {

    @Test
    public void testAddFieldFilter() throws Exception {
        // Arrange: create a fresh builder and a simple FieldFilter that never filters out a field
        WriteOptionsBuilder builder = new WriteOptionsBuilder();

        // Use an anonymous class to avoid lambda‑signature mismatches across library versions
        FieldFilter filter = new FieldFilter() {
            @Override
            public boolean filter(Field field, Object value, WriteOptions options) {
                // never exclude the field
                return false;
            }
        };

        // Act: add the filter and capture the returned builder for chaining verification
        WriteOptionsBuilder returned = builder.addFieldFilter("myTestFilter", filter);

        // Assert: the returned builder is the same instance (method chaining)
        assertSame("addFieldFilter should return the same builder instance for chaining", builder, returned);

        // Use reflection to inspect the private field that stores the filter map
        Field mapField = WriteOptionsBuilder.class.getDeclaredField("fieldFilters");
        mapField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<String, FieldFilter> filterMap = (Map<String, FieldFilter>) mapField.get(builder);

        // Verify that the map now contains the filter under the correct name
        assertNotNull("Internal filter map should not be null after adding a filter", filterMap);
        assertTrue("Filter map should contain the added filter name", filterMap.containsKey("myTestFilter"));
        assertSame("The stored filter should be the same instance that was added", filter, filterMap.get("myTestFilter"));
    }
}
