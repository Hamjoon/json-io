package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptionsBuilder;
import com.cedarsoftware.io.reflect.filters.MethodFilter;
import org.junit.Test;
import org.mockito.Mockito;
import java.lang.reflect.Field;
import java.util.Map;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class WriteOptionsBuilder_addPermanentMethodFilter_10_STest {

    @Test
    public void testAddPermanentMethodFilter() throws Exception {
        // Arrange – create two distinct mock MethodFilters
        MethodFilter firstFilter = Mockito.mock(MethodFilter.class);
        MethodFilter secondFilter = Mockito.mock(MethodFilter.class);
        String filterName = "myTestFilter";

        // Act – add the first filter
        WriteOptionsBuilder.addPermanentMethodFilter(filterName, firstFilter);

        // Use reflection to obtain the internal static map that stores permanent filters
        Field mapField = WriteOptionsBuilder.class.getDeclaredField("permanentMethodFilters");
        mapField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<String, MethodFilter> permanentFilters = (Map<String, MethodFilter>) mapField.get(null);

        // Assert – the map contains the first filter under the given name
        assertThat(permanentFilters, hasKey(filterName));
        assertSame("The stored filter should be the first one added", firstFilter, permanentFilters.get(filterName));
        assertEquals("Only one filter should be present", 1, permanentFilters.size());

        // Act – add a second filter with the same name (should replace the first)
        WriteOptionsBuilder.addPermanentMethodFilter(filterName, secondFilter);

        // Assert – the map still has a single entry, now pointing to the second filter
        assertThat(permanentFilters, hasKey(filterName));
        assertSame("The stored filter should be replaced by the second one", secondFilter, permanentFilters.get(filterName));
        assertEquals("Replacing should not increase the map size", 1, permanentFilters.size());

        // Clean‑up – remove the test entry so other tests are not affected
        permanentFilters.remove(filterName);
    }
}
