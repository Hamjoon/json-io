package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptionsBuilder;
import com.cedarsoftware.io.WriteOptions;
import com.cedarsoftware.io.reflect.filters.field.EnumFieldFilter;
import com.cedarsoftware.io.reflect.filters.field.StaticFieldFilter;
import com.cedarsoftware.io.reflect.filters.FieldFilter;
import org.junit.Test;
import org.mockito.Mockito;

import java.lang.reflect.Field;
import java.util.Map;

import static org.junit.Assert.*;

public class WriteOptionsBuilder_addFieldFilter_48_SBDTest {

    @Test
    public void testAddFieldFilter() throws Exception {
        // Arrange – create a builder and a mock FieldFilter
        WriteOptionsBuilder builder = new WriteOptionsBuilder();
        FieldFilter mockFilter = Mockito.mock(FieldFilter.class);

        // Act – add the filter and build the options
        builder.addFieldFilter("myTestFilter", mockFilter);
        WriteOptions options = builder.build();

        // Assert – the internal fieldFilters map contains the entry we added
        // (use reflection because WriteOptions does not expose the map directly)
        Field fieldFiltersField = options.getClass().getDeclaredField("fieldFilters");
        fieldFiltersField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<String, FieldFilter> fieldFilters = (Map<String, FieldFilter>) fieldFiltersField.get(options);

        assertNotNull("fieldFilters map should not be null", fieldFilters);
        assertTrue("fieldFilters should contain the added filter name",
                fieldFilters.containsKey("myTestFilter"));
        assertSame("The stored filter should be the same instance that was added",
                mockFilter, fieldFilters.get("myTestFilter"));
    }
}
