package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptionsBuilder;
import com.cedarsoftware.io.reflect.filters.FieldFilter;
import org.junit.Test;
import org.mockito.Mockito;

import java.lang.reflect.Field;
import java.util.Map;

import static org.junit.Assert.*;

public class WriteOptionsBuilder_addFieldFilter_50_SUTest {

    @Test
    public void testAddFieldFilter() throws Exception {
        // Arrange – create a builder and two mock filters
        WriteOptionsBuilder builder = new WriteOptionsBuilder();
        FieldFilter filter1 = Mockito.mock(FieldFilter.class);
        FieldFilter filter2 = Mockito.mock(FieldFilter.class);

        // Act – add the first filter
        WriteOptionsBuilder returned = builder.addFieldFilter("myFilter", filter1);
        // Verify fluent API (the same builder instance is returned)
        assertSame("addFieldFilter should return the same builder instance", builder, returned);

        // Use reflection to obtain the internal map that stores the filters
        Field mapField = WriteOptionsBuilder.class.getDeclaredField("fieldFilters");
        mapField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<String, FieldFilter> filterMap = (Map<String, FieldFilter>) mapField.get(builder);

        // Assert – the map contains the filter under the given name
        assertNotNull("Internal fieldFilters map should not be null", filterMap);
        assertEquals("Map should contain exactly one entry after first addition", 1, filterMap.size());
        assertSame("Stored filter should be the same instance that was added", filter1, filterMap.get("myFilter"));

        // Act – add a second filter with the same name (should replace the previous one)
        builder.addFieldFilter("myFilter", filter2);

        // Assert – the map still has one entry but now points to filter2
        assertEquals("Map should still contain exactly one entry after replacement", 1, filterMap.size());
        assertSame("Stored filter should be replaced with the new instance", filter2, filterMap.get("myFilter"));
    }
}
