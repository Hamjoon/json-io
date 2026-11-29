package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptionsBuilder;
import com.cedarsoftware.io.reflect.filters.FieldFilter;
import org.junit.Test;
import org.mockito.Mockito;

import java.lang.reflect.Field;
import java.util.Map;

import static org.junit.Assert.*;

public class WriteOptionsBuilder_addFieldFilter_48_SBUTest {

    @Test
    public void testAddFieldFilter() throws Exception {
        // Arrange – create a builder and a mock FieldFilter
        WriteOptionsBuilder builder = new WriteOptionsBuilder();
        FieldFilter mockFilter = Mockito.mock(FieldFilter.class);

        // Act – add the filter under a specific name
        builder.addFieldFilter("myTestFilter", mockFilter);

        // Use reflection to reach the internal WriteOptions instance
        Field optionsField = WriteOptionsBuilder.class.getDeclaredField("options");
        optionsField.setAccessible(true);
        Object options = optionsField.get(builder);

        // Use reflection again to obtain the fieldFilters map from WriteOptions
        Field fieldFiltersField = options.getClass().getDeclaredField("fieldFilters");
        fieldFiltersField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<String, FieldFilter> fieldFilters = (Map<String, FieldFilter>) fieldFiltersField.get(options);

        // Assert – the map contains exactly the filter we added
        assertNotNull("fieldFilters map should not be null", fieldFilters);
        assertEquals("fieldFilters map should contain exactly one entry", 1, fieldFilters.size());
        assertTrue("fieldFilters map should contain the key 'myTestFilter'", fieldFilters.containsKey("myTestFilter"));
        assertSame("The stored filter should be the same instance that was added",
                mockFilter, fieldFilters.get("myTestFilter"));
    }
}
