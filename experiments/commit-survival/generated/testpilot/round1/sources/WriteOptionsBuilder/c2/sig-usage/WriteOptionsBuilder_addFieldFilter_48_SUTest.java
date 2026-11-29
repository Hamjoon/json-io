package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptionsBuilder;
import com.cedarsoftware.io.reflect.filters.FieldFilter;
import org.junit.Test;
import org.mockito.Mockito;

import java.lang.reflect.Field;
import java.util.Map;

import static org.junit.Assert.*;

public class WriteOptionsBuilder_addFieldFilter_48_SUTest {

    @Test
    public void testAddFieldFilter() throws Exception {
        // Arrange – create a builder and a mock FieldFilter
        WriteOptionsBuilder builder = new WriteOptionsBuilder();
        FieldFilter mockFilter = Mockito.mock(FieldFilter.class);
        String filterName = "myTestFilter";

        // Act – add the filter to the builder
        builder.addFieldFilter(filterName, mockFilter);

        // Assert – the builder must now contain the filter under the given name.
        // The internal map is private; we reach it via reflection.
        Field mapField = WriteOptionsBuilder.class.getDeclaredField("fieldFilters");
        mapField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<String, FieldFilter> fieldFilters = (Map<String, FieldFilter>) mapField.get(builder);

        assertNotNull("fieldFilters map should have been created", fieldFilters);
        assertTrue("fieldFilters should contain the added filter name", fieldFilters.containsKey(filterName));
        assertSame("fieldFilters should contain the exact filter instance that was added",
                mockFilter, fieldFilters.get(filterName));
    }
}
