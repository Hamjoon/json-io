package com.cedarsoftware.io;

import com.cedarsoftware.io.ReadOptionsBuilder;
import com.cedarsoftware.io.ReadOptions;
import com.cedarsoftware.io.reflect.filters.FieldFilter;
import com.cedarsoftware.io.MetaUtils;
import org.junit.Test;
import org.mockito.Mockito;

import java.util.List;

import static org.junit.Assert.*;

public class ReadOptionsBuilder_addFieldFilter_12_SBTest {

    @Test
    public void testAddFieldFilter() {
        // Arrange: create a builder and a mock FieldFilter
        ReadOptionsBuilder builder = new ReadOptionsBuilder();
        FieldFilter mockFilter = Mockito.mock(FieldFilter.class);

        // Act: add the filter and build the options
        builder.addFieldFilter(mockFilter);
        ReadOptions options = builder.build();

        // Use MetaUtils (a utility class in the library) to access the private fieldFilters list
        @SuppressWarnings("unchecked")
        List<FieldFilter> fieldFilters = (List<FieldFilter>) MetaUtils.getFieldValue(options, "fieldFilters");

        // Assert: the list should contain exactly the filter we added
        assertNotNull("fieldFilters list should not be null", fieldFilters);
        assertEquals("fieldFilters list should contain exactly one element", 1, fieldFilters.size());
        assertSame("The stored filter should be the same instance that was added", mockFilter, fieldFilters.get(0));
    }
}
