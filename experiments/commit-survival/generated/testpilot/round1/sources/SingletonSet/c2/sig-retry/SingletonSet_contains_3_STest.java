package com.cedarsoftware.io.util;

import com.cedarsoftware.io.util.SingletonSet;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class SingletonSet_contains_3_STest {

    @Test
    public void testContains() {
        // Normal non‑null element
        SingletonSet<String> set = new SingletonSet<>("hello");
        assertTrue("Set should contain its own element", set.contains("hello"));
        assertFalse("Set should not contain a different element", set.contains("world"));
        assertFalse("Set should not contain null when element is non‑null", set.contains(null));

        // Using Hamcrest for the same checks
        assertThat(set.contains("hello"), is(true));
        assertThat(set.contains("world"), is(false));
        assertThat(set.contains(null), is(false));

        // Null element case – SingletonSet does not support null elements
        SingletonSet<Object> nullSet = new SingletonSet<>(null);
        assertFalse("Set with null element should not contain null", nullSet.contains(null));
        assertFalse("Set with null element should not contain any non‑null value", nullSet.contains("anything"));
        assertThat(nullSet.contains(null), is(false));
        assertThat(nullSet.contains("anything"), is(false));

        // Different type element
        SingletonSet<Integer> intSet = new SingletonSet<>(42);
        assertTrue("Set should contain its integer element", intSet.contains(42));
        assertFalse("Set should not contain a different integer", intSet.contains(7));
        assertFalse("Set should not contain a non‑integer object", intSet.contains("42"));
    }
}
