package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptionsBuilder;
import com.cedarsoftware.io.reflect.filters.MethodFilter;
import org.junit.Test;
import org.mockito.Mockito;

import java.lang.reflect.Field;
import java.util.Map;

import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;
import static org.junit.Assert.*;

public class WriteOptionsBuilder_addPermanentMethodFilter_9_SBDTest {

    @Test
    public void testAddPermanentMethodFilter() throws Exception {
        // Obtain the private static map that holds the permanent method filters
        Field mapField = WriteOptionsBuilder.class.getDeclaredField("BASE_METHOD_FILTERS");
        mapField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<String, MethodFilter> baseMethodFilters = (Map<String, MethodFilter>) mapField.get(null);

        // Ensure a clean state before the test
        baseMethodFilters.clear();

        // Create a mock MethodFilter
        MethodFilter mockFilter = Mockito.mock(MethodFilter.class);

        // Add the permanent filter
        WriteOptionsBuilder.addPermanentMethodFilter("myTestFilter", mockFilter);

        // Verify that the map now contains the entry we added
        assertThat("BASE_METHOD_FILTERS should contain the added filter",
                baseMethodFilters, hasEntry(equalTo("myTestFilter"), sameInstance(mockFilter)));

        // Adding another filter with a different name should not affect the existing entry
        MethodFilter anotherMock = Mockito.mock(MethodFilter.class);
        WriteOptionsBuilder.addPermanentMethodFilter("anotherFilter", anotherMock);
        assertThat(baseMethodFilters, allOf(
                hasEntry(equalTo("myTestFilter"), sameInstance(mockFilter)),
                hasEntry(equalTo("anotherFilter"), sameInstance(anotherMock))
        ));

        // Clean up after ourselves to avoid side‑effects for other tests
        baseMethodFilters.clear();
    }
}
