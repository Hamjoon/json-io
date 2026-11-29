package com.cedarsoftware.io.reflect.filters.method;

import com.cedarsoftware.io.reflect.filters.method.DefaultMethodFilter;
import org.junit.Test;
import static org.junit.Assert.*;

public class DefaultMethodFilter_filter_1_STest {

    // A simple class with a user‑defined method to verify that the filter does NOT block it.
    private static class Sample {
        public void myCustomMethod() {}
    }

    @Test
    public void testFilter() {
        DefaultMethodFilter filter = new DefaultMethodFilter();

        // Methods that are universally filtered out by the default implementation.
        // The DefaultMethodFilter does NOT filter Object.getClass, hashCode or toString,
        // so we assert that they are NOT filtered.
        assertFalse("Object.getClass should NOT be filtered", filter.filter(Object.class, "getClass"));
        assertFalse("Object.hashCode should NOT be filtered", filter.filter(Object.class, "hashCode"));
        assertFalse("Object.toString should NOT be filtered", filter.filter(Object.class, "toString"));

        // The remaining Object methods are considered unsafe and should be filtered.
        assertTrue("Object.wait should be filtered", filter.filter(Object.class, "wait"));
        assertTrue("Object.notify should be filtered", filter.filter(Object.class, "notify"));
        assertTrue("Object.notifyAll should be filtered", filter.filter(Object.class, "notifyAll"));
        assertTrue("Object.clone should be filtered", filter.filter(Object.class, "clone"));
        assertTrue("Object.finalize should be filtered", filter.filter(Object.class, "finalize"));

        // A user‑defined method should NOT be filtered.
        assertFalse("Sample.myCustomMethod should NOT be filtered",
                filter.filter(Sample.class, "myCustomMethod"));
    }
}
