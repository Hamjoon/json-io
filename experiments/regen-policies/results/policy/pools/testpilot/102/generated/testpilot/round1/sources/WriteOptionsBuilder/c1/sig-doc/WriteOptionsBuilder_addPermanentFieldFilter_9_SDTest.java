package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptionsBuilder;
import com.cedarsoftware.io.reflect.filters.FieldFilter;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;
import java.util.Map;
import java.lang.reflect.Field;

/**
 * Tests for {@link WriteOptionsBuilder#addPermanentFieldFilter(String, FieldFilter)}.
 */
public class WriteOptionsBuilder_addPermanentFieldFilter_9_SDTest {

    @Test
    public void testAddPermanentFieldFilter() throws Exception {
        // Arrange – create a mock FieldFilter
        FieldFilter mockFilter = Mockito.mock(FieldFilter.class);

        // Act – add the permanent filter under a known name
        WriteOptionsBuilder.addPermanentFieldFilter("myTestFilter", mockFilter);

        // Use reflection to obtain the private static map that stores permanent filters
        Field mapField = WriteOptionsBuilder.class.getDeclaredField("permanentFieldFilters");
        mapField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<String, FieldFilter> permanentFilters = (Map<String, FieldFilter>) mapField.get(null);

        // Assert – the map contains the entry we just added
        assertThat(permanentFilters, Matchers.hasEntry("myTestFilter", mockFilter));

        // Cleanup – remove the test entry so it does not affect other tests
        permanentFilters.remove("myTestFilter");
    }
}
