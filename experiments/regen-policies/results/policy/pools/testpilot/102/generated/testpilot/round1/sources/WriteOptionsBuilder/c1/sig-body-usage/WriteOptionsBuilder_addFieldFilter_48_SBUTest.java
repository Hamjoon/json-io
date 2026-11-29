package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptionsBuilder;
import com.cedarsoftware.io.WriteOptions;
import com.cedarsoftware.io.reflect.filters.FieldFilter;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests for {@link WriteOptionsBuilder#addFieldFilter(String, FieldFilter)}.
 */
public class WriteOptionsBuilder_addFieldFilter_48_SBUTest {

    @Test
    public void testAddFieldFilter() {
        // Arrange – create a builder and a mock FieldFilter
        WriteOptionsBuilder builder = new WriteOptionsBuilder();
        FieldFilter mockFilter = Mockito.mock(FieldFilter.class);

        // Act – add the filter under a specific name
        builder.addFieldFilter("my-filter", mockFilter);

        // Retrieve the built options (the builder exposes the options via getOptions())
        WriteOptions options = builder.getOptions();

        // Assert – the options object is not null
        assertNotNull("WriteOptions should not be null after building", options);

        // The internal map of field filters must contain the entry we added
        assertTrue("Field filter map should contain the key 'my-filter'",
                options.fieldFilters.containsKey("my-filter"));
        assertSame("The stored filter must be the same instance that was added",
                mockFilter, options.fieldFilters.get("my-filter"));
    }
}
