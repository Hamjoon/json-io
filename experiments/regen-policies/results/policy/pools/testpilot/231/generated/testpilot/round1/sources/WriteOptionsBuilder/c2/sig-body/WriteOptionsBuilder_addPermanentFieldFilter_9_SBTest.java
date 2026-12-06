package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptionsBuilder;
import com.cedarsoftware.io.reflect.filters.FieldFilter;
import org.junit.Test;
import org.mockito.Mockito;

import java.lang.reflect.Field;
import java.util.Map;

import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;
import static org.junit.Assert.*;

public class WriteOptionsBuilder_addPermanentFieldFilter_9_SBTest {

    @Test
    public void testAddPermanentFieldFilter() throws Exception {
        // Arrange: obtain the private static map that stores permanent field filters
        Field mapField = WriteOptionsBuilder.class.getDeclaredField("BASE_FIELD_FILTERS");
        mapField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<String, FieldFilter> baseFieldFilters = (Map<String, FieldFilter>) mapField.get(null);

        // Ensure a clean state for the test key
        String testKey = "myTestFilter";
        baseFieldFilters.remove(testKey);

        // Verify the key is not present before the call
        assertFalse("Pre‑condition failed: map already contains the test key", baseFieldFilters.containsKey(testKey));

        // Create a mock FieldFilter
        FieldFilter mockFilter = Mockito.mock(FieldFilter.class);

        // Act: add the permanent field filter
        WriteOptionsBuilder.addPermanentFieldFilter(testKey, mockFilter);

        // Assert: the map now contains the entry
        assertTrue("Map should contain the newly added key", baseFieldFilters.containsKey(testKey));
        assertThat(baseFieldFilters, hasEntry(equalTo(testKey), sameInstance(mockFilter)));

        // Clean‑up: remove the test entry so other tests are not affected
        baseFieldFilters.remove(testKey);
    }
}
