package com.cedarsoftware.io;

import com.cedarsoftware.io.ReadOptionsBuilder;
import com.cedarsoftware.io.ReadOptions;
import com.cedarsoftware.io.reflect.filters.FieldFilter;
import org.junit.Test;
import org.mockito.Mockito;

import java.util.List;

import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.hasItem;
import static org.junit.Assert.assertNotNull;

public class ReadOptionsBuilder_addFieldFilter_12_SBDUTest {

    @Test
    public void testAddFieldFilter() throws Exception {
        // Arrange – create a builder and a mock FieldFilter
        ReadOptionsBuilder builder = new ReadOptionsBuilder();
        FieldFilter mockFilter = Mockito.mock(FieldFilter.class);

        // Act – add the filter to the builder
        builder.addFieldFilter(mockFilter);

        // Build the ReadOptions instance that the builder creates
        ReadOptions options = builder.build();

        // Verify that the options object is not null
        assertNotNull("ReadOptions should be built", options);

        // Obtain the list of field filters via the public accessor (or fallback to reflection)
        List<FieldFilter> fieldFilters;
        try {
            // Prefer the public getter if it exists
            fieldFilters = options.getFieldFilters();
        } catch (NoSuchMethodError | NoSuchMethodException e) {
            // Fallback: use reflection to locate any List<FieldFilter> field
            fieldFilters = null;
            for (java.lang.reflect.Field f : ReadOptions.class.getDeclaredFields()) {
                if (List.class.isAssignableFrom(f.getType())) {
                    f.setAccessible(true);
                    @SuppressWarnings("unchecked")
                    List<FieldFilter> candidate = (List<FieldFilter>) f.get(options);
                    // Heuristic: assume the first List<FieldFilter> we find is the correct one
                    fieldFilters = candidate;
                    break;
                }
            }
            if (fieldFilters == null) {
                throw new IllegalStateException("Unable to locate field filter list in ReadOptions");
            }
        }

        // Assert – the list contains the filter we added
        assertThat("Field filter list should contain the added filter", fieldFilters, hasItem(mockFilter));
    }
}
