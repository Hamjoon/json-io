package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptionsBuilder;
import com.cedarsoftware.io.WriteOptions;
import com.cedarsoftware.io.reflect.filters.MethodFilter;
import org.junit.Test;
import org.mockito.Mockito;

import java.util.List;

import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;
import static org.junit.Assert.assertFalse;

/**
 * Tests for {@link WriteOptionsBuilder#removeMethodFilter(String)}.
 */
public class WriteOptionsBuilder_removeMethodFilter_52_SDTest {

    @Test
    public void testRemoveMethodFilter() {
        // Arrange – create a builder and add a named method filter
        WriteOptionsBuilder builder = new WriteOptionsBuilder();

        // a mock MethodFilter so we can verify its presence/absence later
        MethodFilter mockFilter = Mockito.mock(MethodFilter.class);
        String filterName = "myTestFilter";

        // add the filter with a name
        builder.addMethodFilter(filterName, mockFilter);

        // sanity‑check that the filter is present before removal
        WriteOptions beforeRemoval = builder.build();
        List<MethodFilter> beforeList = beforeRemoval.getMethodFilters();
        assertThat("Filter list should contain the added filter before removal",
                beforeList, hasItem(mockFilter));

        // Act – remove the filter by name
        builder.removeMethodFilter(filterName);

        // Assert – the filter should no longer be present
        WriteOptions afterRemoval = builder.build();
        List<MethodFilter> afterList = afterRemoval.getMethodFilters();

        // The exact mock instance should be gone
        assertFalse("Filter list should not contain the removed filter",
                afterList.contains(mockFilter));

        // The list should be empty (no other filters were added)
        assertThat("Filter list should be empty after removal", afterList, is(empty()));
    }
}
