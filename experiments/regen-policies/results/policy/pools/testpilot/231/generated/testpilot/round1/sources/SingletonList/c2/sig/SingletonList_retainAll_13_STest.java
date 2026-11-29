package com.cedarsoftware.io.util;

import com.cedarsoftware.io.util.SingletonList;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;

/**
 * Tests for {@link SingletonList#retainAll(Collection)}.
 */
public class SingletonList_retainAll_13_STest {

    @Test
    public void testRetainAll() {
        // Create a SingletonList containing a single element "alpha"
        SingletonList<String> list = new SingletonList<>("alpha");

        // 1. retainAll with a collection that contains the element -> no change
        Collection<String> containing = new ArrayList<>();
        containing.add("alpha");
        containing.add("beta");

        boolean changedWhenContained = list.retainAll(containing);
        assertThat("retainAll should return false when the element is retained", changedWhenContained, Matchers.is(false));
        assertThat("List size should remain 1 when element is retained", list.size(), Matchers.is(1));
        assertThat("The retained element should still be present", list.get(0), Matchers.is("alpha"));

        // 2. retainAll with a collection that does NOT contain the element -> list becomes empty
        Collection<String> notContaining = Collections.singleton("gamma");
        boolean changedWhenNotContained = list.retainAll(notContaining);
        assertThat("retainAll should return true when the element is removed", changedWhenNotContained, Matchers.is(true));
        assertThat("List should be empty after removing the sole element", list.isEmpty(), Matchers.is(true));
        assertThat("Size should be 0 after removal", list.size(), Matchers.is(0));

        // 3. Edge case: retainAll with an empty collection should also clear the list
        SingletonList<Integer> intList = new SingletonList<>(42);
        boolean changedOnEmpty = intList.retainAll(Collections.emptyList());
        assertThat("retainAll should return true when clearing with an empty collection", changedOnEmpty, Matchers.is(true));
        assertThat("List should be empty after retainAll with empty collection", intList.isEmpty(), Matchers.is(true));
    }
}
