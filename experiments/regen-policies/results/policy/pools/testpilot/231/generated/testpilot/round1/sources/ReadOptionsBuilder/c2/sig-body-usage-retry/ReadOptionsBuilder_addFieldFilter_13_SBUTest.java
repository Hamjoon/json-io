package com.cedarsoftware.io;

import com.cedarsoftware.io.ReadOptionsBuilder;
import com.cedarsoftware.io.reflect.filters.FieldFilter;
import org.junit.Test;
import java.lang.reflect.Field;
import java.util.List;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Fixed test for {@link ReadOptionsBuilder#addFieldFilter(FieldFilter)}.
 *
 * The original test assumed that the internal {@code fieldFilters} list was empty before
 * adding a filter, but {@code ReadOptionsBuilder} populates the list with default filters.
 * This version records the initial size, adds the mock filter, and then verifies that the
 * size increased by exactly one and that the mock filter is present.
 */
public class ReadOptionsBuilder_addFieldFilter_13_SBUTest {

    @Test
    public void testAddFieldFilter() throws Exception {
        // Arrange: create a builder and a mock FieldFilter
        ReadOptionsBuilder builder = new ReadOptionsBuilder();
        FieldFilter mockFilter = Mockito.mock(FieldFilter.class);

        // Use reflection to obtain the internal options object and the fieldFilters list
        Field optionsField = ReadOptionsBuilder.class.getDeclaredField("options");
        optionsField.setAccessible(true);
        Object options = optionsField.get(builder);

        Field filtersField = options.getClass().getDeclaredField("fieldFilters");
        filtersField.setAccessible(true);
        @SuppressWarnings("unchecked")
        List<FieldFilter> filters = (List<FieldFilter>) filtersField.get(options);

        // Record the initial size (there may be default filters already present)
        int initialSize = filters != null ? filters.size() : 0;

        // Act: add the filter to the builder
        builder.addFieldFilter(mockFilter);

        // Re‑read the list after the addition (the same list instance is used)
        @SuppressWarnings("unchecked")
        List<FieldFilter> updatedFilters = (List<FieldFilter>) filtersField.get(options);

        // Assert: the list should not be null
        assertNotNull("fieldFilters list should not be null", updatedFilters);

        // The size should have increased by exactly one
        assertEquals("fieldFilters list size should increase by one after adding a filter",
                initialSize + 1, updatedFilters.size());

        // The list must contain the mock filter we added
        assertTrue("fieldFilters list should contain the added filter", updatedFilters.contains(mockFilter));
    }
}
