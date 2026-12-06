package com.cedarsoftware.io.util;

import com.cedarsoftware.io.util.SingletonList;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;

/**
 * Tests for {@link SingletonList#retainAll(Collection)}.
 *
 * The {@code SingletonList} implementation does not support removal operations,
 * therefore {@code retainAll} is expected to throw {@link UnsupportedOperationException}.
 */
public class SingletonList_retainAll_13_STest {

    @Test
    public void retainAllWhenCollectionContainsElementShouldThrow() {
        SingletonList<String> list = new SingletonList<>("alpha");
        Collection<String> containing = new ArrayList<>();
        containing.add("alpha");
        containing.add("beta");

        try {
            list.retainAll(containing);
            fail("Expected UnsupportedOperationException when calling retainAll on SingletonList");
        } catch (UnsupportedOperationException ignored) {
            // expected
        }
    }

    @Test
    public void retainAllWhenCollectionDoesNotContainElementShouldThrow() {
        SingletonList<String> list = new SingletonList<>("alpha");
        Collection<String> notContaining = Collections.singleton("gamma");

        try {
            list.retainAll(notContaining);
            fail("Expected UnsupportedOperationException when calling retainAll on SingletonList");
        } catch (UnsupportedOperationException ignored) {
            // expected
        }
    }

    @Test
    public void retainAllWithEmptyCollectionShouldThrow() {
        SingletonList<Integer> intList = new SingletonList<>(42);

        try {
            intList.retainAll(Collections.emptyList());
            fail("Expected UnsupportedOperationException when calling retainAll on SingletonList");
        } catch (UnsupportedOperationException ignored) {
            // expected
        }
    }
}
