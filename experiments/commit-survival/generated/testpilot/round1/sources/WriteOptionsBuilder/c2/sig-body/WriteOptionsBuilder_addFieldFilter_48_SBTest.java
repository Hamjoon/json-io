package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptionsBuilder;
import com.cedarsoftware.io.reflect.filters.FieldFilter;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

import org.mockito.Mockito;

import java.lang.reflect.Field;
import java.util.Map;

/**
 * Tests for {@link WriteOptionsBuilder#addFieldFilter(String, FieldFilter)}.
 */
public class WriteOptionsBuilder_addFieldFilter_48_SBTest {

    @Test
    public void testAddFieldFilter() throws Exception {
        // Arrange: create a builder and a mock field filter
        WriteOptionsBuilder builder = new WriteOptionsBuilder();
        FieldFilter mockFilter = Mockito.mock(FieldFilter.class);
        String filterName = "myTestFilter";

        // Act: add the filter
        WriteOptionsBuilder returned = builder.addFieldFilter(filterName, mockFilter);

        // Assert: the builder returns itself (fluent API)
        assertSame("addFieldFilter should return the same builder instance", builder, returned);

        // Use reflection to inspect the private 'options' field inside the builder
        Field optionsField = WriteOptionsBuilder.class.getDeclaredField("options");
        optionsField.setAccessible(true);
        Object options = optionsField.get(builder);

        // The options object should have a private Map<String, FieldFilter> called 'fieldFilters'
        Field mapField = options.getClass().getDeclaredField("fieldFilters");
        mapField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<String, FieldFilter> fieldFilters = (Map<String, FieldFilter>) mapField.get(options);

        // Verify that the map contains the filter we added
        assertThat("fieldFilters map should contain the added filter name",
                fieldFilters.keySet(), hasItem(filterName));
        assertSame("The stored filter should be the same instance that was added",
                mockFilter, fieldFilters.get(filterName));
    }
}
