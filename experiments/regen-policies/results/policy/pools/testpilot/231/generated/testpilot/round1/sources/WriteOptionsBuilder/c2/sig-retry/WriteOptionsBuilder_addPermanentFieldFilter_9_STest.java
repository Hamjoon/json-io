package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptionsBuilder;
import com.cedarsoftware.io.reflect.filters.FieldFilter;
import org.junit.Test;
import static org.junit.Assert.*;

import java.lang.reflect.Field;
import java.util.Map;

public class WriteOptionsBuilder_addPermanentFieldFilter_9_STest {

    @Test
    public void testAddPermanentFieldFilter() throws Exception {
        // Arrange – create a simple FieldFilter that excludes a field named "secret"
        FieldFilter filter = new FieldFilter() {
            @Override
            public boolean accept(Field field, Object target) {
                return !"secret".equals(field.getName());
            }
        };

        // Act – register the filter as a permanent filter
        WriteOptionsBuilder.addPermanentFieldFilter("myTestFilter", filter);

        // Use reflection to obtain the private static map that holds permanent filters
        Field mapField = WriteOptionsBuilder.class.getDeclaredField("permanentFieldFilters");
        mapField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<String, FieldFilter> permanentFilters = (Map<String, FieldFilter>) mapField.get(null);

        // Assert – the map contains the newly added filter and the stored instance matches
        assertNotNull("The permanent field filter map should not be null", permanentFilters);
        assertTrue("The map should contain the added filter under the given name",
                permanentFilters.containsKey("myTestFilter"));
        assertSame("The stored filter should be the same instance that was added",
                filter, permanentFilters.get("myTestFilter"));

        // Cleanup – remove the test entry so it does not affect other tests
        permanentFilters.remove("myTestFilter");
    }
}
