package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptionsBuilder;
import com.cedarsoftware.io.reflect.filters.FieldFilter;
import org.junit.Test;
import org.mockito.Mockito;
import java.lang.reflect.Field;
import java.util.Map;
import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;
import static org.hamcrest.MatcherAssert.assertThat;

/**
 * Tests for {@link WriteOptionsBuilder#addFieldFilter(String, FieldFilter)}.
 */
public class WriteOptionsBuilder_addFieldFilter_48_STest {

    @Test
    public void testAddFieldFilter() throws Exception {
        // Arrange: create a builder and a mock FieldFilter
        WriteOptionsBuilder builder = new WriteOptionsBuilder();
        FieldFilter mockFilter = Mockito.mock(FieldFilter.class);

        // Act: add the filter
        WriteOptionsBuilder returned = builder.addFieldFilter("myFilter", mockFilter);

        // Assert: the method returns the same builder (fluent API)
        assertSame("addFieldFilter should return the same builder instance", builder, returned);

        // Use reflection to locate the internal map that stores field filters.
        // The exact field name is not part of the public API, so we search for a Map field
        // whose name contains "field".
        Field mapField = null;
        for (Field f : WriteOptionsBuilder.class.getDeclaredFields()) {
            if (Map.class.isAssignableFrom(f.getType()) && f.getName().toLowerCase().contains("field")) {
                mapField = f;
                break;
            }
        }
        assertNotNull("Unable to locate the internal field‑filter map via reflection", mapField);
        mapField.setAccessible(true);

        @SuppressWarnings("unchecked")
        Map<String, FieldFilter> fieldFilterMap = (Map<String, FieldFilter>) mapField.get(builder);

        // Verify that the map now contains the filter under the given name
        assertThat("Field filter map should contain the added filter",
                fieldFilterMap, hasEntry("myFilter", mockFilter));
    }
}
