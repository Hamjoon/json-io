package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptionsBuilder;
import com.cedarsoftware.io.WriteOptions;
import com.cedarsoftware.io.reflect.filters.FieldFilter;
import org.junit.Test;
import org.mockito.Mockito;

import java.util.Map;

import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;
import static org.hamcrest.MatcherAssert.assertThat;

/**
 * Tests for {@link WriteOptionsBuilder#addFieldFilter(String, FieldFilter)}.
 */
public class WriteOptionsBuilder_addFieldFilter_48_SDTest {

    @Test
    public void testAddFieldFilter() {
        // Arrange – create a builder and a mock FieldFilter
        WriteOptionsBuilder builder = new WriteOptionsBuilder();
        FieldFilter mockFilter = Mockito.mock(FieldFilter.class);

        // Act – add the filter and build the WriteOptions instance
        builder.addFieldFilter("myFilter", mockFilter);
        WriteOptions options = builder.build();

        // Assert – the options contain the filter under the supplied name
        assertNotNull("WriteOptions should not be null", options);
        Map<String, FieldFilter> filterMap = options.getFieldFilters();
        assertNotNull("Field filter map should not be null", filterMap);
        assertThat("Filter map should contain the added filter name", filterMap, hasKey("myFilter"));
        assertSame("The stored filter must be the same instance that was added",
                mockFilter, filterMap.get("myFilter"));
    }
}
