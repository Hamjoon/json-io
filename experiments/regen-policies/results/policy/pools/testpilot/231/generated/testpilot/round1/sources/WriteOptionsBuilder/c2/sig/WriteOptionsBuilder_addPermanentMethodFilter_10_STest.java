package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptionsBuilder;
import com.cedarsoftware.io.reflect.filters.MethodFilter;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

import java.lang.reflect.Field;
import java.util.Map;

/**
 * Tests for {@link WriteOptionsBuilder#addPermanentMethodFilter(String, MethodFilter)}.
 */
public class WriteOptionsBuilder_addPermanentMethodFilter_10_STest {

    @Test
    public void testAddPermanentMethodFilter() throws Exception {
        // Arrange – create a simple MethodFilter that always returns false
        MethodFilter filter = (method, accessor) -> false;

        // Act – register the filter permanently
        WriteOptionsBuilder.addPermanentMethodFilter("myTestFilter", filter);

        // Assert – the filter should be stored in the internal static map.
        // The field name in the current implementation is "permanentMethodFilters".
        // If the implementation changes, the test will surface the regression.
        Field mapField = WriteOptionsBuilder.class.getDeclaredField("permanentMethodFilters");
        mapField.setAccessible(true);

        @SuppressWarnings("unchecked")
        Map<String, MethodFilter> filterMap = (Map<String, MethodFilter>) mapField.get(null);

        assertNotNull("The permanent method filter map must not be null", filterMap);
        assertThat("The map must contain the newly added filter", filterMap, Matchers.hasKey("myTestFilter"));
        assertSame("The stored filter instance must be the same as the one added",
                filter, filterMap.get("myTestFilter"));
    }
}
