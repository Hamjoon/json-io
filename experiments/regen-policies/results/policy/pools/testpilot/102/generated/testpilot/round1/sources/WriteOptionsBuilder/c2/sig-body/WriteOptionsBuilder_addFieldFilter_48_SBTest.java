package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptionsBuilder;
import com.cedarsoftware.io.reflect.filters.FieldFilter;
import org.junit.Test;
import org.mockito.Mockito;

import java.lang.reflect.Field;
import java.util.Map;

import static org.junit.Assert.*;

public class WriteOptionsBuilder_addFieldFilter_48_SBTest {

    @Test
    public void testAddFieldFilter() throws Exception {
        // Arrange – create a builder and a mock FieldFilter
        WriteOptionsBuilder builder = new WriteOptionsBuilder();
        FieldFilter mockFilter = Mockito.mock(FieldFilter.class);
        String filterName = "myTestFilter";

        // Act – add the filter and capture the returned builder
        WriteOptionsBuilder returned = builder.addFieldFilter(filterName, mockFilter);

        // Assert – the method should be fluent (return the same builder)
        assertSame("addFieldFilter should return the same builder instance", builder, returned);

        // Use reflection to reach the private WriteOptions instance inside the builder
        Field optionsField = WriteOptionsBuilder.class.getDeclaredField("options");
        optionsField.setAccessible(true);
        Object writeOptions = optionsField.get(builder);

        // Use reflection again to get the private fieldFilters map inside WriteOptions
        Field fieldFiltersField = writeOptions.getClass().getDeclaredField("fieldFilters");
        fieldFiltersField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<String, FieldFilter> fieldFilters = (Map<String, FieldFilter>) fieldFiltersField.get(writeOptions);

        // Verify that the map contains the filter we added under the correct name
        assertNotNull("fieldFilters map should not be null", fieldFilters);
        assertTrue("fieldFilters should contain the added filter name", fieldFilters.containsKey(filterName));
        assertSame("The stored filter should be the same instance that was added",
                mockFilter, fieldFilters.get(filterName));
    }
}
