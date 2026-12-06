package com.cedarsoftware.io;

import com.cedarsoftware.io.ReadOptionsBuilder;
import com.cedarsoftware.io.reflect.filters.FieldFilter;
import org.junit.Test;
import org.mockito.Mockito;

import java.lang.reflect.Field;
import java.util.List;

import static org.junit.Assert.*;

public class ReadOptionsBuilder_addFieldFilter_12_SDUTest {

    @Test
    public void testAddFieldFilter() throws Exception {
        // Arrange: create a builder and a mock FieldFilter
        ReadOptionsBuilder builder = new ReadOptionsBuilder();
        FieldFilter mockFilter = Mockito.mock(FieldFilter.class);

        // Act: add the mock filter to the builder
        builder.addFieldFilter(mockFilter);

        // -----------------------------------------------------------------
        // The internal representation of field filters changed in recent
        // versions of json‑io.  The builder no longer holds a direct
        // `fieldFilters` list; instead it delegates to an internal
        // `ReadOptions` instance (named `options`).  We therefore obtain the
        // list via reflection in two steps:
        //   1. Get the private `options` field from the builder.
        //   2. From that `ReadOptions` instance retrieve its `fieldFilters`
        //      list.
        // -----------------------------------------------------------------

        // 1. Access the private `options` field inside the builder
        Field optionsField = ReadOptionsBuilder.class.getDeclaredField("options");
        optionsField.setAccessible(true);
        Object readOptions = optionsField.get(builder);

        // 2. Access the private `fieldFilters` list inside the ReadOptions object
        Field filtersField = readOptions.getClass().getDeclaredField("fieldFilters");
        filtersField.setAccessible(true);
        @SuppressWarnings("unchecked")
        List<FieldFilter> filters = (List<FieldFilter>) filtersField.get(readOptions);

        // Assert: the internal list of field filters now contains the mock filter
        assertNotNull("Field filter list should not be null", filters);
        assertEquals("Exactly one filter should have been added", 1, filters.size());
        assertSame("The added filter should be the same instance as the mock",
                mockFilter, filters.get(0));
    }
}
