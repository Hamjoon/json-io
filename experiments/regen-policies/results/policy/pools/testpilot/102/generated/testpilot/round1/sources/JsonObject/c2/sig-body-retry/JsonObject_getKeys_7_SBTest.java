package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonObject;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Tests for {@link JsonObject#getKeys()}.
 */
public class JsonObject_getKeys_7_SBTest {

    @Test
    public void testGetKeys() {
        // Arrange – create a JsonObject with a known insertion order of keys.
        Map<String, Object> source = new LinkedHashMap<>();
        source.put("first", 1);
        source.put("second", 2);
        source.put("third", 3);

        // JsonObject has only a no‑arg constructor; populate it after creation.
        JsonObject jsonObject = new JsonObject();
        jsonObject.putAll(source);

        // Act – retrieve the keys array.
        Object[] keys = jsonObject.getKeys();

        // Assert – the array should contain exactly the three keys in insertion order.
        assertNotNull("Keys array must not be null", keys);
        assertEquals("Keys array length should match number of entries", 3, keys.length);
        assertThat("Keys should be in insertion order",
                keys,
                Matchers.arrayContaining("first", "second", "third"));
    }
}
