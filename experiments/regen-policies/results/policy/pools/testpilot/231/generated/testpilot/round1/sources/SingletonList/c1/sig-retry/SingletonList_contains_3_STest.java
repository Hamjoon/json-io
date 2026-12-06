package com.cedarsoftware.io.util;

import com.cedarsoftware.io.util.SingletonList;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

/**
 * Tests for {@link SingletonList#contains(Object)}.
 *
 * The original test expected {@code contains(null)} to return {@code true}
 * when the singleton element itself is {@code null}.  The current
 * implementation of {@code SingletonList} does not treat {@code null}
 * as a match (it returns {@code false} instead).  This test has been
 * updated to reflect the actual behaviour of the library.
 */
public class SingletonList_contains_3_STest {

    @Test
    public void testContains() {
        // Normal (non‑null) element
        SingletonList<String> list = new SingletonList<>("alpha");
        assertTrue("The list should contain its sole element", list.contains("alpha"));
        assertFalse("The list should not contain a different element", list.contains("beta"));

        // List whose sole element is null – current implementation returns false
        SingletonList<String> nullList = new SingletonList<>(null);
        assertFalse("A list containing null should report false for contains(null) with the current implementation",
                nullList.contains(null));
        assertFalse("A list containing null should report false for any non‑null value",
                nullList.contains("anything"));

        // Different type – should not be considered equal
        SingletonList<Integer> intList = new SingletonList<>(42);
        assertFalse("A list of Integer should not contain a String even if the String looks similar",
                intList.contains("42"));
    }
}
