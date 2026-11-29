package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptionsBuilder;
import com.cedarsoftware.io.WriteOptions;
import com.cedarsoftware.io.reflect.filters.FieldFilter;
import org.junit.Test;
import org.mockito.Mockito;

import java.lang.reflect.Field;
import java.util.Map;

import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;
import static org.junit.Assert.*;

public class WriteOptionsBuilder_addFieldFilter_50_SDTest {

    @Test
    public void testAddFieldFilter() throws Exception {
        // Arrange – create a builder and a mock FieldFilter
        WriteOptionsBuilder builder = new WriteOptionsBuilder();
        FieldFilter mockFilter = Mockito.mock(FieldFilter.class);

        // Act – add the filter under a specific name
        builder.addFieldFilter("myTestFilter", mockFilter);

        // Build the WriteOptions instance – the actual field‑filter map lives there
        WriteOptions options = builder.build();

        // Use reflection to obtain the private map from WriteOptions
        Field field = WriteOptions.class.getDeclaredField("fieldFilters");
        field.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<String, FieldFilter> filterMap = (Map<String, FieldFilter>) field.get(options);

        // Assert – the internal field‑filter map contains the entry we added
        assertNotNull("fieldFilters map should not be null", filterMap);
        assertThat("fieldFilters map should contain the added filter",
                filterMap, hasEntry(equalTo("myTestFilter"), sameInstance(mockFilter)));
    }
}
