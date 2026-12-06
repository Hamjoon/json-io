package com.cedarsoftware.io;

import com.cedarsoftware.io.reflect.filters.MethodFilter;
import org.junit.Test;
import org.mockito.Mockito;

import java.lang.reflect.Field;
import java.util.Map;

import static org.junit.Assert.*;

public class WriteOptionsBuilder_addPermanentMethodFilter_9_SDTest {

    @Test
    public void testAddPermanentMethodFilter() throws Exception {
        // Arrange – create a mock MethodFilter
        MethodFilter mockFilter = Mockito.mock(MethodFilter.class);

        // Act – add the permanent filter and build a WriteOptions instance
        WriteOptionsBuilder.addPermanentMethodFilter("myTestFilter", mockFilter);
        // The current version of WriteOptionsBuilder does not expose a `builder()` method.
        // Instead a `newBuilder()` static factory method is provided.
        WriteOptions options = WriteOptionsBuilder.newBuilder().build();

        // Assert – the WriteOptions instance must contain the filter we added
        // The WriteOptions class stores its method filters in a private field named "methodFilters"
        Field methodFiltersField = WriteOptions.class.getDeclaredField("methodFilters");
        methodFiltersField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<String, MethodFilter> methodFilters = (Map<String, MethodFilter>) methodFiltersField.get(options);

        assertNotNull("Method filters map should not be null", methodFilters);
        assertTrue("Method filters should contain the added filter name",
                methodFilters.containsKey("myTestFilter"));
        assertSame("The stored filter should be the same instance that was added",
                mockFilter, methodFilters.get("myTestFilter"));

        // Clean‑up – remove the permanent filter so it does not affect other tests
        // The permanent filters are stored in a private static field of WriteOptionsBuilder
        Field permanentField = WriteOptionsBuilder.class.getDeclaredField("permanentMethodFilters");
        permanentField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<String, MethodFilter> permanentFilters = (Map<String, MethodFilter>) permanentField.get(null);
        permanentFilters.remove("myTestFilter");
    }
}
