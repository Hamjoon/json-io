package com.cedarsoftware.io.reflect.filters.method;

import com.cedarsoftware.io.reflect.filters.MethodFilter;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class DefaultMethodFilter_filter_1_STest {

    // A simple class with a user‑defined method to exercise the filter.
    private static class Sample {
        public void sampleMethod() { /* no‑op */ }
    }

    @Test
    public void testFilter() {
        MethodFilter filter = new DefaultMethodFilter();

        // 1. User‑defined method on a regular class should be accepted (return true).
        assertThat("User method should be allowed",
                filter.filter(Sample.class, "sampleMethod"),
                is(true));

        // 2. Methods defined on java.lang.Object are filtered out (return false).
        assertThat("Object#toString should be filtered",
                filter.filter(Object.class, "toString"),
                is(false));
        assertThat("Object#hashCode should be filtered",
                filter.filter(Object.class, "hashCode"),
                is(false));
        assertThat("Object#getClass should be filtered",
                filter.filter(Object.class, "getClass"),
                is(false));

        // 3. A synthetic‑looking method name (starts with "$") is filtered out.
        //    The DefaultMethodFilter treats such names as internal and rejects them.
        assertThat("Synthetic method name should be filtered",
                filter.filter(Sample.class, "$syntheticMethod"),
                is(false));

        // 4. Null class or null method name should be safely handled (return false).
        //    The implementation guards against NPEs; we verify the contract.
        assertThat("Null class should be filtered",
                filter.filter(null, "anyMethod"),
                is(false));
        assertThat("Null method name should be filtered",
                filter.filter(Sample.class, null),
                is(false));
    }
}
