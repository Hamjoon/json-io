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

        // Methods that are defined on java.lang.Object should be filtered out (i.e., return true)
        assertTrue("Object method getClass should be filtered", filter.filter(Sample.class, "getClass"));
        assertTrue("Object method hashCode should be filtered", filter.filter(Sample.class, "hashCode"));
        assertTrue("Object method toString should be filtered", filter.filter(Sample.class, "toString"));
        assertTrue("Object method equals should be filtered", filter.filter(Sample.class, "equals"));
        assertTrue("Object method wait should be filtered", filter.filter(Sample.class, "wait"));
        assertTrue("Object method notify should be filtered", filter.filter(Sample.class, "notify"));
        assertTrue("Object method notifyAll should be filtered", filter.filter(Sample.class, "notifyAll"));

        // A user‑defined method should NOT be filtered (i.e., return false)
        assertFalse("User defined method customMethod should NOT be filtered",
                filter.filter(Sample.class, "customMethod"));
    }
}
