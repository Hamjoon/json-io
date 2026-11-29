package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptionsBuilder;
import com.cedarsoftware.io.reflect.filters.MethodFilter;
import org.junit.Test;
import org.mockito.Mockito;

import java.lang.reflect.Field;
import java.util.Map;

import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;
import static org.junit.Assert.assertNotNull;

public class WriteOptionsBuilder_addPermanentMethodFilter_10_SBDTest {

    @Test
    public void testAddPermanentMethodFilter() throws Exception {
        // Arrange: create a mock MethodFilter
        MethodFilter mockFilter = Mockito.mock(MethodFilter.class);
        String filterName = "myTestFilter";

        // Act: add the permanent filter
        WriteOptionsBuilder.addPermanentMethodFilter(filterName, mockFilter);

        // Use reflection to obtain the private static map that stores the filters
        Field baseFiltersField = WriteOptionsBuilder.class.getDeclaredField("BASE_METHOD_FILTERS");
        baseFiltersField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<String, MethodFilter> baseFilters = (Map<String, MethodFilter>) baseFiltersField.get(null);

        try {
            // Assert: the map contains the newly added filter under the correct name
            assertThat("BASE_METHOD_FILTERS should contain the added filter",
                    baseFilters, hasEntry(equalTo(filterName), sameInstance(mockFilter)));

            // Additionally, verify that a newly created WriteOptionsBuilder instance
            // inherits this permanent filter (the builder copies the static map on construction)
            WriteOptionsBuilder builder = new WriteOptionsBuilder();

            // The builder keeps its own copy; locate the internal map via reflection.
            // The exact field name may differ between library versions, so we search
            // for a Map field whose name contains "filter".
            Field builderFiltersField = null;
            for (Field f : WriteOptionsBuilder.class.getDeclaredFields()) {
                if (Map.class.isAssignableFrom(f.getType())
                        && f.getName().toLowerCase().contains("filter")) {
                    builderFiltersField = f;
                    break;
                }
            }
            assertNotNull("Could not locate the builder's method‑filter map via reflection", builderFiltersField);
            builderFiltersField.setAccessible(true);
            @SuppressWarnings("unchecked")
            Map<String, MethodFilter> builderFilters = (Map<String, MethodFilter>) builderFiltersField.get(builder);

            assertThat("New WriteOptionsBuilder should contain the permanent filter",
                    builderFilters, hasEntry(equalTo(filterName), sameInstance(mockFilter)));
        } finally {
            // Clean up: remove the test entry so it does not affect other tests
            baseFilters.remove(filterName);
        }
    }
}
