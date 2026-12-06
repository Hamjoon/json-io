package com.cedarsoftware.io;

import com.cedarsoftware.io.ReadOptionsBuilder;
import com.cedarsoftware.io.reflect.filters.FieldFilter;
import org.junit.Test;
import org.mockito.Mockito;

import java.lang.reflect.Field;
import java.util.List;

import static org.junit.Assert.*;

public class ReadOptionsBuilder_addFieldFilter_12_SBTest {

    @Test
    public void testAddFieldFilter() {
        // Arrange: create a builder and a mock filter
        ReadOptionsBuilder builder = new ReadOptionsBuilder();
        FieldFilter mockFilter = Mockito.mock(FieldFilter.class);

        // Act: add the filter and capture the returned builder (fluent API)
        ReadOptionsBuilder returnedBuilder = builder.addFieldFilter(mockFilter);

        // Assert: the method returns the same builder instance
        assertSame("addFieldFilter should return the same builder for chaining", builder, returnedBuilder);

        // Build the ReadOptions instance to inspect its internal state
        Object readOptions = builder.build();   // the concrete type is ReadOptions, but we keep it generic

        // Use reflection to obtain the private 'fieldFilters' list from the built options
        try {
            Field field = readOptions.getClass().getDeclaredField("fieldFilters");
            field.setAccessible(true);
            @SuppressWarnings("unchecked")
            List<FieldFilter> filters = (List<FieldFilter>) field.get(readOptions);

            // Verify that the list contains exactly the filter we added
            assertNotNull("fieldFilters list should not be null", filters);
            assertEquals("fieldFilters list should contain exactly one filter", 1, filters.size());
            assertSame("The stored filter should be the same instance that was added", mockFilter, filters.get(0));
        } catch (NoSuchFieldException | IllegalAccessException e) {
            fail("Unable to access fieldFilters via reflection: " + e);
        }
    }
}
