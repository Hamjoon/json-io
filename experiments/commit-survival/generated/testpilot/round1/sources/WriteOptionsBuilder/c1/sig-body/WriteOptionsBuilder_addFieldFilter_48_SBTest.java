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
        // Arrange
        WriteOptionsBuilder builder = new WriteOptionsBuilder();
        FieldFilter mockFilter = Mockito.mock(FieldFilter.class);
        String filterName = "myTestFilter";

        // Act
        WriteOptionsBuilder returned = builder.addFieldFilter(filterName, mockFilter);

        // Assert that the builder returns itself (fluent API)
        assertSame("addFieldFilter should return the same builder instance", builder, returned);

        // Use reflection to inspect the internal options.fieldFilters map
        Field optionsField = WriteOptionsBuilder.class.getDeclaredField("options");
        optionsField.setAccessible(true);
        Object optionsObj = optionsField.get(builder);

        // The Options class is an inner class of WriteOptionsBuilder (or a separate class);
        // we locate its fieldFilters map via reflection.
        Field fieldFiltersField = optionsObj.getClass().getDeclaredField("fieldFilters");
        fieldFiltersField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<String, FieldFilter> fieldFilters = (Map<String, FieldFilter>) fieldFiltersField.get(optionsObj);

        // Verify that the filter was stored under the correct name
        assertTrue("fieldFilters map should contain the added filter name", fieldFilters.containsKey(filterName));
        assertEquals("Stored filter should be the same instance that was added", mockFilter, fieldFilters.get(filterName));
    }
}
