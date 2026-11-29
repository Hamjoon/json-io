package com.cedarsoftware.io;

import com.cedarsoftware.io.ReadOptionsBuilder;
import com.cedarsoftware.io.reflect.filters.FieldFilter;
import org.junit.Test;
import org.mockito.Mockito;

import java.lang.reflect.Field;
import java.util.List;

import static org.junit.Assert.*;

public class ReadOptionsBuilder_addFieldFilter_13_SBDUTest {

    @Test
    public void testAddFieldFilter() throws Exception {
        // Arrange: create a builder and a mock FieldFilter
        ReadOptionsBuilder builder = new ReadOptionsBuilder();
        FieldFilter mockFilter = Mockito.mock(FieldFilter.class);

        // Act: add the filter and capture the returned builder for chaining verification
        ReadOptionsBuilder returned = builder.addFieldFilter(mockFilter);

        // Assert: the returned builder is the same instance (fluent API)
        assertSame("addFieldFilter should return the same builder instance", builder, returned);

        // Use reflection to reach the private 'options' field inside ReadOptionsBuilder
        Field optionsField = ReadOptionsBuilder.class.getDeclaredField("options");
        optionsField.setAccessible(true);
        Object options = optionsField.get(builder);

        // The 'options' object should have a List<FieldFilter> called 'fieldFilters'
        Field filtersField = options.getClass().getDeclaredField("fieldFilters");
        filtersField.setAccessible(true);
        @SuppressWarnings("unchecked")
        List<FieldFilter> filters = (List<FieldFilter>) filtersField.get(options);

        // Verify that the filter we added is present in the list
        assertNotNull("fieldFilters list should not be null", filters);
        assertTrue("fieldFilters should contain the added filter", filters.contains(mockFilter));
    }
}
