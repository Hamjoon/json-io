package com.cedarsoftware.io;

import com.cedarsoftware.io.ReadOptionsBuilder;
import com.cedarsoftware.io.reflect.filters.FieldFilter;
import org.junit.Test;
import org.mockito.Mockito;

import java.lang.reflect.Field;
import java.util.List;

import static org.junit.Assert.*;

public class ReadOptionsBuilder_addFieldFilter_13_SDUTest {

    @Test
    public void testAddFieldFilter() throws Exception {
        // Arrange: create a builder and a mock FieldFilter
        ReadOptionsBuilder builder = new ReadOptionsBuilder();
        FieldFilter mockFilter = Mockito.mock(FieldFilter.class);

        // Act: add the filter and capture the returned builder
        ReadOptionsBuilder returned = builder.addFieldFilter(mockFilter);

        // Assert: the method should return the same builder (for chaining)
        assertSame("addFieldFilter should return the same builder instance", builder, returned);

        // Use reflection to locate the private List that stores the filters.
        // The exact field name may differ between library versions, so we search
        // for any List<FieldFilter> field.
        List<FieldFilter> filters = null;
        for (Field f : ReadOptionsBuilder.class.getDeclaredFields()) {
            if (List.class.isAssignableFrom(f.getType())) {
                f.setAccessible(true);
                Object value = f.get(builder);
                if (value instanceof List) {
                    List<?> list = (List<?>) value;
                    // Heuristic: if the list is empty we cannot be sure, but after
                    // adding a filter it should contain at least one element of type FieldFilter.
                    if (!list.isEmpty() && list.get(0) instanceof FieldFilter) {
                        @SuppressWarnings("unchecked")
                        List<FieldFilter> casted = (List<FieldFilter>) list;
                        filters = casted;
                        break;
                    }
                }
            }
        }

        // Verify that we successfully located the internal filter list.
        assertNotNull("Could not locate the internal field filter list via reflection", filters);

        // Verify that the internal list now contains exactly the mock filter.
        assertNotNull("Internal filter list should not be null", filters);
        assertEquals("There should be exactly one filter after addition", 1, filters.size());
        assertSame("The stored filter should be the one that was added", mockFilter, filters.get(0));
    }
}
