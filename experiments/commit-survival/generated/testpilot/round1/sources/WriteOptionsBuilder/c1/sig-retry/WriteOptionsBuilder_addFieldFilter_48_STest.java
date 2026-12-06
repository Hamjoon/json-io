package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptionsBuilder;
import com.cedarsoftware.io.reflect.filters.FieldFilter;
import org.junit.Test;

import java.lang.reflect.Field;
import java.util.Map;

import static org.junit.Assert.*;

public class WriteOptionsBuilder_addFieldFilter_48_STest {

    @Test
    public void testAddFieldFilter() throws Exception {
        // Arrange: create a builder and a simple FieldFilter that rejects everything
        WriteOptionsBuilder builder = new WriteOptionsBuilder();

        // The actual FieldFilter interface in the library expects three parameters:
        // (Field field, Object target, WriteOptions options).  We only need to
        // return false, so we ignore the parameters we don't use.
        FieldFilter rejectAllFilter = (field, target, options) -> false;

        // Act: add the filter with a name and capture the returned builder
        WriteOptionsBuilder returnedBuilder = builder.addFieldFilter("rejectAll", rejectAllFilter);

        // Assert: the returned builder is the same instance (fluent API)
        assertSame("addFieldFilter should return the same builder instance", builder, returnedBuilder);

        // Use reflection to access the private map that stores field filters
        Field mapField = WriteOptionsBuilder.class.getDeclaredField("fieldFilters");
        mapField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<String, FieldFilter> fieldFilters = (Map<String, FieldFilter>) mapField.get(builder);

        // Verify that the filter was stored under the correct name and is the same instance
        assertNotNull("fieldFilters map should not be null", fieldFilters);
        assertTrue("fieldFilters should contain the key 'rejectAll'", fieldFilters.containsKey("rejectAll"));
        assertSame("The stored filter should be the same instance that was added",
                rejectAllFilter, fieldFilters.get("rejectAll"));
    }
}
