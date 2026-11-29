package com.cedarsoftware.io;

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
        FieldFilter firstFilter = Mockito.mock(FieldFilter.class);
        FieldFilter secondFilter = Mockito.mock(FieldFilter.class);

        // Act – add a filter, then add another filter with the same name
        builder.addFieldFilter("myFilter", firstFilter);
        builder.addFieldFilter("myFilter", secondFilter); // should replace the first one

        // Use reflection to reach the private 'options' field inside WriteOptionsBuilder
        Field optionsField = WriteOptionsBuilder.class.getDeclaredField("options");
        optionsField.setAccessible(true);
        Object options = optionsField.get(builder);

        // Inside the options object, retrieve the 'fieldFilters' map
        Field mapField = options.getClass().getDeclaredField("fieldFilters");
        mapField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<String, FieldFilter> fieldFilters = (Map<String, FieldFilter>) mapField.get(options);

        // Assert – the map contains the key and the stored filter is the second one (overwrites the first)
        assertNotNull("fieldFilters map should not be null", fieldFilters);
        assertTrue("Map should contain the key 'myFilter'", fieldFilters.containsKey("myFilter"));
        assertSame("The stored filter should be the second one (overwrites the first)",
                secondFilter, fieldFilters.get("myFilter"));
        // The map may contain other default filters; we only care that our key points to the latest filter.
    }
}
