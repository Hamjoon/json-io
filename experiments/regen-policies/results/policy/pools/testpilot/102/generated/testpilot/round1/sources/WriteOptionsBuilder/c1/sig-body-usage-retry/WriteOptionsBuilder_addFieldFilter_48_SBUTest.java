package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptionsBuilder;
import com.cedarsoftware.io.WriteOptions;
import com.cedarsoftware.io.reflect.filters.FieldFilter;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;
import java.util.Map;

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

        // Build the WriteOptions instance (the builder exposes a build() method)
        WriteOptions options = builder.build();

        // Assert – the options object is not null
        assertNotNull("WriteOptions should not be null after building", options);

        // Retrieve the internal map of field filters via the public accessor
        Map<String, FieldFilter> fieldFilters = options.getFieldFilters();

        // The internal map of field filters must contain the entry we added
        assertTrue("Field filter map should contain the key 'my-filter'",
                fieldFilters.containsKey("my-filter"));
        assertSame("The stored filter must be the same instance that was added",
                mockFilter, fieldFilters.get("my-filter"));
    }
}
