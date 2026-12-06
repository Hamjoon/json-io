package com.cedarsoftware.io.reflect.filters.method;

import com.cedarsoftware.io.reflect.filters.MethodFilter;
import org.junit.Test;

import static org.junit.Assert.*;

public class DefaultMethodFilter_filter_1_STest {

    // A simple class with a user‑defined method to verify that the filter does NOT block it.
    private static class Sample {
        public void customMethod() { /* no‑op */ }
    }

    @Test
    public void testFilter() {
        MethodFilter filter = new DefaultMethodFilter();

        // Methods that are defined on java.lang.Object should NOT be filtered out
        // (i.e., the filter should return false for them)
        assertFalse("Object method getClass should NOT be filtered", filter.filter(Sample.class, "getClass"));
        assertFalse("Object method hashCode should NOT be filtered", filter.filter(Sample.class, "hashCode"));
        assertFalse("Object method toString should NOT be filtered", filter.filter(Sample.class, "toString"));
        assertFalse("Object method equals should NOT be filtered", filter.filter(Sample.class, "equals"));
        assertFalse("Object method wait should NOT be filtered", filter.filter(Sample.class, "wait"));
        assertFalse("Object method notify should NOT be filtered", filter.filter(Sample.class, "notify"));
        assertFalse("Object method notifyAll should NOT be filtered", filter.filter(Sample.class, "notifyAll"));

        // A user‑defined method should be allowed (i.e., the filter should return true)
        assertTrue("User defined method customMethod should be allowed",
                filter.filter(Sample.class, "customMethod"));
    }
}
