package com.cedarsoftware.io.util;

import com.cedarsoftware.io.util.SingletonList;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;
import java.util.Collections;

/**
 * Tests for {@link SingletonList#addAll(int, java.util.Collection)}.
 * The method is expected to always throw {@link UnsupportedOperationException}
 * because a {@code SingletonList} cannot be modified.
 */
public class SingletonList_addAll_11_SBTest {

    @Test(expected = UnsupportedOperationException.class)
    public void testAddAll() {
        // Arrange: create a SingletonList containing a single element.
        SingletonList<String> singleton = new SingletonList<>("only");

        // Act: attempt to add a collection at index 0.
        // This should throw UnsupportedOperationException.
        singleton.addAll(0, Collections.singletonList("extra"));
    }
}
