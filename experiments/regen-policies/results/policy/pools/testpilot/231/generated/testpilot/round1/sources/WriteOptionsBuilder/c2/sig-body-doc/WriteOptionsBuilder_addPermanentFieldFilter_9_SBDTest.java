package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptionsBuilder;
import com.cedarsoftware.io.reflect.filters.FieldFilter;
import org.junit.Test;
import org.mockito.Mockito;

import java.lang.reflect.Field;
import java.util.Map;

import static org.junit.Assert.*;

public class WriteOptionsBuilder_addPermanentFieldFilter_9_SBDTest {

    @Test
    public void testAddPermanentFieldFilter() throws Exception {
        // Arrange
        String filterName = "unitTestPermanentFilter";
        FieldFilter mockFilter = Mockito.mock(FieldFilter.class);

        // Act
        WriteOptionsBuilder.addPermanentFieldFilter(filterName, mockFilter);

        // Use reflection to obtain the internal map that stores permanent filters.
        Field mapField = WriteOptionsBuilder.class.getDeclaredField("BASE_FIELD_FILTERS");
        mapField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<String, FieldFilter> baseFieldFilters = (Map<String, FieldFilter>) mapField.get(null);

        try {
            // Assert
            assertNotNull("BASE_FIELD_FILTERS map should not be null", baseFieldFilters);
            assertTrue("BASE_FIELD_FILTERS should contain the added filter name",
                    baseFieldFilters.containsKey(filterName));
            assertSame("The stored filter should be the same instance that was added",
                    mockFilter, baseFieldFilters.get(filterName));
        } finally {
            // Clean up to avoid side‑effects on other tests
            baseFieldFilters.remove(filterName);
        }
    }
}
