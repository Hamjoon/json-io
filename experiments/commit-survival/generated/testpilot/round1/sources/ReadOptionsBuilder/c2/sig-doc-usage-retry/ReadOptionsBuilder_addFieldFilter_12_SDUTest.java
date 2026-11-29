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
        // Arrange – create a builder and a mock FieldFilter
        ReadOptionsBuilder builder = new ReadOptionsBuilder();
        FieldFilter mockFilter = Mockito.mock(FieldFilter.class);

        // Act – add the filter and capture the returned builder for chaining verification
        ReadOptionsBuilder returned = builder.addFieldFilter(mockFilter);

        // Assert – the method returns the same builder (fluent API)
        assertSame("addFieldFilter should return the same builder instance for chaining", builder, returned);

        // Use reflection to locate the internal List that stores the filters.
        // The exact field name may differ between library versions, so we look for the first
        // List‑typed field declared in ReadOptionsBuilder.
        Field[] declared = ReadOptionsBuilder.class.getDeclaredFields();
        Field filterListField = null;
        for (Field f : declared) {
            if (List.class.isAssignableFrom(f.getType())) {
                filterListField = f;
                break;
            }
        }
        assertNotNull("Could not locate the internal List that holds field filters", filterListField);
        filterListField.setAccessible(true);

        @SuppressWarnings("unchecked")
        List<FieldFilter> filters = (List<FieldFilter>) filterListField.get(builder);

        // Verify that the internal list now contains the mock filter we added.
        assertNotNull("Internal fieldFilters list should not be null", filters);
        assertTrue("Internal fieldFilters list should contain the added filter", filters.contains(mockFilter));
    }
}
