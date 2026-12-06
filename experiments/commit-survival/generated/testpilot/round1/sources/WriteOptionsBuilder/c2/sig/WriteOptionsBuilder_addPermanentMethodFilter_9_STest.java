package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptionsBuilder;
import com.cedarsoftware.io.reflect.filters.method.MethodFilter;
import org.junit.Test;
import org.mockito.Mockito;

import java.lang.reflect.Field;
import java.util.List;
import java.util.Map;

import static org.junit.Assert.*;

public class WriteOptionsBuilder_addPermanentMethodFilter_9_STest {

    @Test
    public void testAddPermanentMethodFilter() throws Exception {
        // ----- arrange -------------------------------------------------------
        // create a mock MethodFilter that we can later verify is stored
        MethodFilter mockFilter = Mockito.mock(MethodFilter.class);
        String filterName = "myTestFilter";

        // ----- act -----------------------------------------------------------
        // register the mock as a permanent method filter
        WriteOptionsBuilder.addPermanentMethodFilter(filterName, mockFilter);

        // create a fresh builder – it should pick up the permanent filter automatically
        WriteOptionsBuilder builder = new WriteOptionsBuilder();

        // ----- assert ---------------------------------------------------------
        // 1. the builder's internal list of method filters must contain the mock
        Field methodFiltersField = WriteOptionsBuilder.class.getDeclaredField("methodFilters");
        methodFiltersField.setAccessible(true);
        @SuppressWarnings("unchecked")
        List<MethodFilter> methodFilters = (List<MethodFilter>) methodFiltersField.get(builder);
        assertTrue("Builder should contain the permanent method filter", methodFilters.contains(mockFilter));

        // 2. the static map that holds permanent filters must contain the entry we added
        Field permMapField = WriteOptionsBuilder.class.getDeclaredField("permanentMethodFilters");
        permMapField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<String, MethodFilter> permMap = (Map<String, MethodFilter>) permMapField.get(null);
        assertEquals("Permanent map should contain the filter under its name", mockFilter, permMap.get(filterName));

        // ----- cleanup -------------------------------------------------------
        // remove the test entry so it does not affect other tests
        permMap.remove(filterName);
    }
}
