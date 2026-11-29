package com.cedarsoftware.io.util;

import com.cedarsoftware.io.util.SingletonList;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import java.util.List;
import java.lang.reflect.Field;

/**
 * Tests for {@link SingletonList#subList(int, int)}.
 */
public class SingletonList_subList_23_SBTest {

    @Test
    public void testSubList() {
        // Normal singleton list
        SingletonList<String> list = new SingletonList<>("foo");

        // subList(0,0) should be an empty list
        List<String> empty = list.subList(0, 0);
        assertTrue("subList(0,0) must be empty", empty.isEmpty());

        // subList(0,1) should contain the single element
        List<String> singleton = list.subList(0, 1);
        assertEquals("subList(0,1) must contain exactly one element", 1, singleton.size());
        assertEquals("Element must be the original one", "foo", singleton.get(0));

        // Invalid range should throw IndexOutOfBoundsException
        try {
            list.subList(1, 1);
            fail("Expected IndexOutOfBoundsException for fromIndex != 0 or toIndex != 1");
        } catch (IndexOutOfBoundsException e) {
            assertThat(e.getMessage(), Matchers.containsString("fromIndex: 1"));
        }

        // When the internal element is UNINITIALIZED the list behaves as empty
        Object uninitializedSentinel = getUninitializedSentinel();
        @SuppressWarnings("unchecked")
        SingletonList<Object> uninitialized = new SingletonList<>(uninitializedSentinel);
        List<Object> emptyFromUninit = uninitialized.subList(0, 1);
        assertTrue("subList on UNINITIALIZED element must be empty", emptyFromUninit.isEmpty());
    }

    /**
     * Retrieves the private static {@code UNINITIALIZED} sentinel from {@link SingletonList}
     * via reflection.
     *
     * @return the sentinel object used by {@code SingletonList} to represent an uninitialized element
     */
    private static Object getUninitializedSentinel() {
        try {
            Field f = SingletonList.class.getDeclaredField("UNINITIALIZED");
            f.setAccessible(true);
            return f.get(null);
        } catch (Exception e) {
            throw new RuntimeException("Unable to access SingletonList.UNINITIALIZED", e);
        }
    }
}
