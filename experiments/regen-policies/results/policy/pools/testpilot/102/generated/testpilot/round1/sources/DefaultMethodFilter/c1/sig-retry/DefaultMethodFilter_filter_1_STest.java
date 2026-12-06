package com.cedarsoftware.io.reflect.filters.method;

import com.cedarsoftware.io.reflect.filters.MethodFilter;
import org.junit.Test;

import java.util.ArrayList;

import static org.junit.Assert.*;

public class DefaultMethodFilter_filter_1_STest {

    // Simple class used for a positive‑filter test
    static class Sample {
        public void myMethod() {}
    }

    @Test
    public void testFilter() {
        MethodFilter filter = new DefaultMethodFilter();

        // Methods that should be filtered out (i.e., filter returns false)
        assertFalse("Object.hashCode should be filtered out", filter.filter(Object.class, "hashCode"));
        assertFalse("Object.toString should be filtered out", filter.filter(Object.class, "toString"));
        assertFalse("Object.getClass should be filtered out", filter.filter(Object.class, "getClass"));
        assertFalse("Object.wait should be filtered out", filter.filter(Object.class, "wait"));
        assertFalse("Object.notify should be filtered out", filter.filter(Object.class, "notify"));
        assertFalse("Object.notifyAll should be filtered out", filter.filter(Object.class, "notifyAll"));

        // A regular method on a standard JDK class should pass the filter.
        // Using ArrayList.size() because it is a non‑final, non‑Object method.
        assertTrue("ArrayList.size should NOT be filtered out", filter.filter(ArrayList.class, "size"));

        // A user‑defined method should also pass the filter
        assertTrue("Sample.myMethod should NOT be filtered out", filter.filter(Sample.class, "myMethod"));
    }
}
