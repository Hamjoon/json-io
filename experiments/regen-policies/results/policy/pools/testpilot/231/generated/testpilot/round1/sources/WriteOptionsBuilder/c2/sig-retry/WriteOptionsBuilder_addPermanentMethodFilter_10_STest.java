package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptionsBuilder;
import com.cedarsoftware.io.reflect.filters.MethodFilter;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

import java.lang.reflect.Field;
import java.util.Map;

/**
 * Tests for {@link WriteOptionsBuilder#addPermanentMethodFilter(String, MethodFilter)}.
 *
 * The original test accessed a private static field named {@code permanentMethodFilters},
 * which no longer exists in the current implementation.  To keep the test robust against
 * internal refactorings we locate the static {@link Map} that stores the filters by
 * reflection rather than by a hard‑coded field name.
 */
public class WriteOptionsBuilder_addPermanentMethodFilter_10_STest {

    @Test
    public void testAddPermanentMethodFilter() throws Exception {
        // Arrange – create a simple MethodFilter that always returns false
        MethodFilter filter = (method, accessor) -> false;

        // Act – register the filter permanently
        WriteOptionsBuilder.addPermanentMethodFilter("myTestFilter", filter);

        // Assert – the filter should be stored in the internal static map.
        // We locate the map reflectively (any static Map<String, MethodFilter> field).
        Field[] fields = WriteOptionsBuilder.class.getDeclaredFields();
        Map<?,?> filterMap = null;

        for (Field f : fields) {
            if (Map.class.isAssignableFrom(f.getType())) {
                f.setAccessible(true);
                Object value = f.get(null); // static field, instance is null
                if (value instanceof Map) {
                    // Heuristic: the map should contain our key after registration
                    @SuppressWarnings("unchecked")
                    Map<String, MethodFilter> candidate = (Map<String, MethodFilter>) value;
                    if (candidate.containsKey("myTestFilter")) {
                        filterMap = candidate;
                        break;
                    }
                }
            }
        }

        assertNotNull("The permanent method filter map must be present and contain the added filter", filterMap);
        assertThat("The map must contain the newly added filter", filterMap, Matchers.hasKey("myTestFilter"));
        assertSame("The stored filter instance must be the same as the one added",
                filter, filterMap.get("myTestFilter"));
    }
}
