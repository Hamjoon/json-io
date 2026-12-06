package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptionsBuilder;
import com.cedarsoftware.io.WriteOptions;
import com.cedarsoftware.io.reflect.filters.FieldFilter;
import org.junit.Test;

import java.lang.reflect.Field;
import java.util.Map;

import static org.junit.Assert.*;

public class WriteOptionsBuilder_removeFieldFilter_51_SDTest {

    @Test
    public void testRemoveFieldFilter() throws Exception {
        // Create a builder and add a named field filter
        WriteOptionsBuilder builder = new WriteOptionsBuilder();

        // Simple filter that excludes any field named "secret"
        // The current FieldFilter interface expects three parameters:
        //   Field field, Object target, WriteOptions options
        FieldFilter secretFilter = (field, target, options) -> !"secret".equals(field.getName());

        // Add the filter with a name
        builder.addFieldFilter("secretFilter", secretFilter);

        // ---- Verify that the filter was added ----
        // The builder keeps named filters in a private Map<String,FieldFilter>.
        // Use reflection to obtain that map and assert the presence of our filter.
        Field mapField = WriteOptionsBuilder.class.getDeclaredField("namedFieldFilters");
        mapField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<String, FieldFilter> namedFilters = (Map<String, FieldFilter>) mapField.get(builder);
        assertNotNull("namedFieldFilters map should not be null", namedFilters);
        assertTrue("namedFieldFilters should contain the added filter",
                namedFilters.containsKey("secretFilter"));
        assertSame("The stored filter should be the same instance we added",
                secretFilter, namedFilters.get("secretFilter"));

        // ---- Remove the filter by name ----
        builder.removeFieldFilter("secretFilter");

        // Verify that the filter is no longer present in the internal map
        assertFalse("namedFieldFilters should no longer contain the removed filter",
                namedFilters.containsKey("secretFilter"));
    }
}
