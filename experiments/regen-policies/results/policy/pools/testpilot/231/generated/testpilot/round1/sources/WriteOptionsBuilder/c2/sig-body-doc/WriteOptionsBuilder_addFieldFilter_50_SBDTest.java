package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptionsBuilder;
import com.cedarsoftware.io.reflect.filters.FieldFilter;
import org.junit.Test;
import org.mockito.Mockito;

import java.lang.reflect.Field;
import java.util.Map;

import static org.junit.Assert.*;

public class WriteOptionsBuilder_addFieldFilter_50_SBDTest {

    @Test
    public void testAddFieldFilter() throws Exception {
        // Arrange
        WriteOptionsBuilder builder = new WriteOptionsBuilder();
        FieldFilter mockFilter = Mockito.mock(FieldFilter.class);
        String filterName = "myFilter";

        // Act
        WriteOptionsBuilder returned = builder.addFieldFilter(filterName, mockFilter);

        // Assert that the builder returns itself for chaining
        assertSame("addFieldFilter should return the same builder instance", builder, returned);

        // Use reflection to access the private 'options' field inside WriteOptionsBuilder
        Field optionsField = WriteOptionsBuilder.class.getDeclaredField("options");
        optionsField.setAccessible(true);
        Object optionsObj = optionsField.get(builder);

        // The Options class (inner class) holds a Map<String, FieldFilter> called 'fieldFilters'
        Field fieldFiltersField = optionsObj.getClass().getDeclaredField("fieldFilters");
        fieldFiltersField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<String, FieldFilter> fieldFilters = (Map<String, FieldFilter>) fieldFiltersField.get(optionsObj);

        // Verify that the filter was added correctly
        assertTrue("fieldFilters map should contain the added filter name", fieldFilters.containsKey(filterName));
        assertSame("fieldFilters map should contain the exact filter instance added", mockFilter, fieldFilters.get(filterName));
    }
}
