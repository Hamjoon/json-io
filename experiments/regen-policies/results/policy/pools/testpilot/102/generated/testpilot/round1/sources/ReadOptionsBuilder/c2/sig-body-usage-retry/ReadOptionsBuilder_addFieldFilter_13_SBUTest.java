package com.cedarsoftware.io;

import com.cedarsoftware.io.ReadOptionsBuilder;
import com.cedarsoftware.io.reflect.filters.FieldFilter;
import org.junit.Test;
import org.mockito.Mockito;

import java.lang.reflect.Field;
import java.util.List;

import static org.junit.Assert.*;

public class ReadOptionsBuilder_addFieldFilter_13_SBUTest {

    @Test
    public void testAddFieldFilter() throws Exception {
        // Arrange: create a builder and a mock filter
        ReadOptionsBuilder builder = new ReadOptionsBuilder();
        FieldFilter mockFilter = Mockito.mock(FieldFilter.class);

        // Act: add the filter and capture the returned builder
        ReadOptionsBuilder returned = builder.addFieldFilter(mockFilter);

        // Assert: the returned builder is the same instance (fluent API)
        assertSame("addFieldFilter should return the same builder instance", builder, returned);

        // Use reflection to reach the private 'options' field inside the builder
        Field optionsField = ReadOptionsBuilder.class.getDeclaredField("options");
        optionsField.setAccessible(true);
        Object readOptions = optionsField.get(builder); // instance of com.cedarsoftware.io.ReadOptions

        // Now get the private 'fieldFilters' list from the ReadOptions instance
        Field filtersField = readOptions.getClass().getDeclaredField("fieldFilters");
        filtersField.setAccessible(true);
        @SuppressWarnings("unchecked")
        List<FieldFilter> filters = (List<FieldFilter>) filtersField.get(readOptions);

        // Verify that the filter list is not null and contains the mock we added
        assertNotNull("fieldFilters list should not be null", filters);
        assertTrue("fieldFilters list should contain the added filter", filters.contains(mockFilter));

        // Additionally, ensure that the mock appears exactly once (no duplicate additions)
        long occurrences = filters.stream().filter(f -> f == mockFilter).count();
        assertEquals("The added filter should appear exactly once in the list", 1, occurrences);
    }
}
