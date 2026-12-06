package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptionsBuilder;
import com.cedarsoftware.io.reflect.filters.FieldFilter;
import org.junit.Test;
import org.mockito.Mockito;

import java.lang.reflect.Field;
import java.util.Map;

import static org.junit.Assert.*;

public class WriteOptionsBuilder_addFieldFilter_50_SBTest {

    @Test
    public void testAddFieldFilter() throws Exception {
        // Arrange – create a mock FieldFilter and a fresh builder
        FieldFilter mockFilter = Mockito.mock(FieldFilter.class);
        WriteOptionsBuilder builder = new WriteOptionsBuilder();

        // Act – add the filter and capture the returned builder
        WriteOptionsBuilder returned = builder.addFieldFilter("myFilter", mockFilter);

        // Assert – the builder should be fluent (return itself)
        assertSame("addFieldFilter should return the same builder instance", builder, returned);

        // Use reflection to reach the private WriteOptions instance inside the builder
        Field optionsField = WriteOptionsBuilder.class.getDeclaredField("options");
        optionsField.setAccessible(true);
        Object writeOptions = optionsField.get(builder);

        // The WriteOptions class holds a Map<String, FieldFilter> called fieldFilters
        Field fieldFiltersField = writeOptions.getClass().getDeclaredField("fieldFilters");
        fieldFiltersField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<String, FieldFilter> fieldFilters = (Map<String, FieldFilter>) fieldFiltersField.get(writeOptions);

        // Verify that the map contains the filter under the correct name
        assertTrue("fieldFilters map should contain the added filter name", fieldFilters.containsKey("myFilter"));
        assertSame("fieldFilters map should contain the exact filter instance that was added",
                mockFilter, fieldFilters.get("myFilter"));
    }
}
