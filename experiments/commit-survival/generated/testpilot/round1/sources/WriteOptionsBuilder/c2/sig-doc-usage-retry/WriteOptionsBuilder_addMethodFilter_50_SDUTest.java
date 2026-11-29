package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptionsBuilder;
import com.cedarsoftware.io.reflect.filters.MethodFilter;
import org.junit.Test;
import org.mockito.Mockito;

import java.lang.reflect.Field;
import java.util.Map;

import static org.junit.Assert.*;

public class WriteOptionsBuilder_addMethodFilter_50_SDUTest {

    @Test
    public void testAddMethodFilter() throws Exception {
        // Arrange: create a fresh builder and a mock MethodFilter
        WriteOptionsBuilder builder = new WriteOptionsBuilder();
        MethodFilter mockFilter = Mockito.mock(MethodFilter.class);

        // Act: add the filter and capture the returned builder (should be the same instance)
        WriteOptionsBuilder returned = builder.addMethodFilter("myFilter", mockFilter);

        // Assert: the builder returns itself for chaining
        assertSame("addMethodFilter should return the same builder instance", builder, returned);

        // Build the WriteOptions instance that actually holds the filters
        WriteOptions options = builder.build();

        // Use reflection to inspect the private 'methodFilters' map inside WriteOptions
        Field field = WriteOptions.class.getDeclaredField("methodFilters");
        field.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<String, MethodFilter> methodFilters = (Map<String, MethodFilter>) field.get(options);

        // Verify that the map now contains exactly one entry with the correct key and value
        assertNotNull("methodFilters map should not be null", methodFilters);
        assertEquals("methodFilters map should contain exactly one entry", 1, methodFilters.size());
        assertTrue("methodFilters map should contain the key 'myFilter'", methodFilters.containsKey("myFilter"));
        assertSame("The stored filter should be the same instance that was added",
                mockFilter, methodFilters.get("myFilter"));
    }
}
