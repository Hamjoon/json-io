package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptionsBuilder;
import com.cedarsoftware.io.reflect.filters.FieldFilter;
import org.junit.Test;
import org.mockito.Mockito;

import java.lang.reflect.Field;
import java.util.Map;

import static org.junit.Assert.*;

public class WriteOptionsBuilder_addFieldFilter_48_STest {

    @Test
    public void testAddFieldFilter() {
        // Arrange: create a builder and a mock FieldFilter
        WriteOptionsBuilder builder = new WriteOptionsBuilder();
        FieldFilter mockFilter = Mockito.mock(FieldFilter.class);

        // Act: add the filter to the builder
        WriteOptionsBuilder returned = builder.addFieldFilter("myFilter", mockFilter);

        // Assert: the builder returns itself (fluent API)
        assertSame("addFieldFilter should return the same builder instance", builder, returned);

        // Use reflection to inspect the private field that stores the filters
        try {
            Field field = WriteOptionsBuilder.class.getDeclaredField("fieldFilters");
            field.setAccessible(true);
            @SuppressWarnings("unchecked")
            Map<String, FieldFilter> filterMap = (Map<String, FieldFilter>) field.get(builder);

            assertNotNull("Internal filter map should not be null", filterMap);
            assertEquals("Filter map should contain exactly one entry", 1, filterMap.size());
            assertTrue("Filter map should contain the key 'myFilter'", filterMap.containsKey("myFilter"));
            assertSame("Stored filter should be the same instance that was added",
                    mockFilter, filterMap.get("myFilter"));
        } catch (NoSuchFieldException | IllegalAccessException e) {
            fail("Reflection failed while accessing fieldFilters: " + e);
        }
    }
}
