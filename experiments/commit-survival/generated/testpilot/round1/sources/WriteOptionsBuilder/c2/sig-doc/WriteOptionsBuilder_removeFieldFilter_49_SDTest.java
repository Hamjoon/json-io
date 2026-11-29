package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptionsBuilder;
import com.cedarsoftware.io.WriteOptions;
import com.cedarsoftware.io.reflect.filters.FieldFilter;
import org.junit.Test;
import org.mockito.Mockito;

import static org.junit.Assert.*;

public class WriteOptionsBuilder_removeFieldFilter_49_SDTest {

    @Test
    public void testRemoveFieldFilter() {
        // Arrange – create a builder and a mock field filter
        WriteOptionsBuilder builder = new WriteOptionsBuilder();
        FieldFilter mockFilter = Mockito.mock(FieldFilter.class);

        // Act – add the filter with a name, verify it is present
        builder.addFieldFilter("myTestFilter", mockFilter);
        WriteOptions optionsWithFilter = builder.build();
        assertTrue("Filter should be present after adding", optionsWithFilter.getFieldFilters().contains(mockFilter));

        // Act – remove the filter by name
        builder.removeFieldFilter("myTestFilter");
        WriteOptions optionsAfterRemoval = builder.build();

        // Assert – the filter should no longer be present
        assertFalse("Filter should be removed after calling removeFieldFilter", optionsAfterRemoval.getFieldFilters().contains(mockFilter));

        // Additional sanity check – removing a non‑existent filter does not affect the list
        builder.removeFieldFilter("nonExistentFilter");
        WriteOptions optionsAfterNoOp = builder.build();
        assertFalse("List should still be empty after trying to remove a non‑existent filter",
                optionsAfterNoOp.getFieldFilters().contains(mockFilter));
    }
}
