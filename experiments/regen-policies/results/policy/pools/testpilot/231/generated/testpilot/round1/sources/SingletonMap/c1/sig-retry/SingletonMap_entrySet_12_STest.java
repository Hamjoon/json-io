package com.cedarsoftware.io.util;

import com.cedarsoftware.io.util.SingletonMap;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

import java.util.Iterator;
import java.util.Map;
import java.util.Set;

/**
 * Tests for {@link SingletonMap#entrySet()}.
 */
public class SingletonMap_entrySet_12_STest {

    @Test
    public void testEntrySet() {
        // Arrange: create a SingletonMap with a known key/value pair
        String key = "testKey";
        Integer originalValue = 123;
        SingletonMap<String, Integer> map = new SingletonMap<>(key, originalValue);

        // Act: obtain the entry set
        Set<Map.Entry<String, Integer>> entrySet = map.entrySet();

        // Assert: the set contains exactly one entry
        assertThat(entrySet, is(notNullValue()));
        assertThat(entrySet.size(), is(1));

        // Retrieve the sole entry via iterator
        Iterator<Map.Entry<String, Integer>> it = entrySet.iterator();
        assertTrue("Iterator should have a next element", it.hasNext());
        Map.Entry<String, Integer> entry = it.next();

        // Verify key and value are as expected
        assertThat(entry.getKey(), is(key));
        assertThat(entry.getValue(), is(originalValue));

        // The iterator should not have more elements
        assertFalse("Iterator should have no further elements", it.hasNext());

        // The entry set should contain the entry we retrieved
        assertTrue("Entry set should contain the retrieved entry", entrySet.contains(entry));

        // The entry should be mutable – setValue should update the map
        Integer newValue = 999;
        Integer returnedOldValue = entry.setValue(newValue);
        assertThat("setValue should return the previous value", returnedOldValue, is(originalValue));
        assertThat("Entry should now hold the new value", entry.getValue(), is(newValue));
        assertThat("Map should reflect the updated value", map.get(key), is(newValue));

        // The entry set itself should be immutable – remove via iterator should throw
        Iterator<Map.Entry<String, Integer>> it2 = entrySet.iterator();
        it2.next(); // move to the sole element
        try {
            it2.remove();
            fail("Expected UnsupportedOperationException when calling remove on iterator");
        } catch (UnsupportedOperationException expected) {
            // expected
        }

        // Direct removal from the set should also throw
        try {
            entrySet.remove(entry);
            fail("Expected UnsupportedOperationException when calling remove on entrySet");
        } catch (UnsupportedOperationException expected) {
            // expected
        }

        // Ensure that repeated calls return the same (or at least equivalent) set
        Set<Map.Entry<String, Integer>> entrySet2 = map.entrySet();
        assertThat(entrySet2, is(entrySet));
    }
}
