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

        // Act: add the filter and capture the returned builder (for chaining)
        ReadOptionsBuilder returned = builder.addFieldFilter(mockFilter);

        // Assert: the returned builder is the same instance (fluent API)
        assertSame("addFieldFilter should return the same builder instance", builder, returned);

        // -----------------------------------------------------------------
        // Use reflection to locate the private collection that stores the
        // field filters.  The exact field name may differ between library
        // versions, so we search for the first List‑typed field that, after
        // the filter is added, contains the mock filter we supplied.
        // -----------------------------------------------------------------
        Field filtersField = null;
        for (Field f : ReadOptionsBuilder.class.getDeclaredFields()) {
            if (List.class.isAssignableFrom(f.getType())) {
                f.setAccessible(true);
                Object value = f.get(builder);
                if (value instanceof List) {
                    @SuppressWarnings("unchecked")
                    List<Object> list = (List<Object>) value;
                    // If the list already contains the mock filter we added,
                    // we have found the correct field.
                    if (list.contains(mockFilter)) {
                        filtersField = f;
                        break;
                    }
                }
            }
        }

        assertNotNull("Could not locate the internal field that stores field filters", filtersField);

        @SuppressWarnings("unchecked")
        List<FieldFilter> filters = (List<FieldFilter>) filtersField.get(builder);

        // Verify that the list now contains exactly the mock filter we added
        assertNotNull("Internal filter list should not be null after adding a filter", filters);
        assertEquals("There should be exactly one filter in the list", 1, filters.size());
        assertSame("The filter stored should be the same instance that was added",
                mockFilter, filters.get(0));
    }
}
