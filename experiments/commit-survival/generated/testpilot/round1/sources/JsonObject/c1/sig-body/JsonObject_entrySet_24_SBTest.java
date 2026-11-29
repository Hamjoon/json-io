package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonObject;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

import java.util.Map;
import java.util.Set;
import java.util.Iterator;

/**
 * Tests for {@link JsonObject#entrySet()}.
 */
public class JsonObject_entrySet_24_SBTest {

    @Test
    public void testEntrySet() {
        // Arrange – create a JsonObject and populate it with known entries
        JsonObject json = new JsonObject();
        json.put("alpha", 42);
        json.put("beta", "string");
        json.put("gamma", true);

        // Act – obtain the entry set
        Set<Map.Entry<Object, Object>> entrySet = json.entrySet();

        // Assert – the set reflects all entries
        assertEquals("Entry set size should match number of inserted entries", 3, entrySet.size());

        // Verify each expected key/value pair is present
        assertThat(entrySet, Matchers.hasItem(Matchers.<Map.Entry<Object, Object>>hasProperty("key", Matchers.is((Object) "alpha"))));
        assertThat(entrySet, Matchers.hasItem(Matchers.<Map.Entry<Object, Object>>hasProperty("value", Matchers.is((Object) 42))));
        assertThat(entrySet, Matchers.hasItem(Matchers.<Map.Entry<Object, Object>>hasProperty("key", Matchers.is((Object) "beta"))));
        assertThat(entrySet, Matchers.hasItem(Matchers.<Map.Entry<Object, Object>>hasProperty("value", Matchers.is((Object) "string"))));
        assertThat(entrySet, Matchers.hasItem(Matchers.<Map.Entry<Object, Object>>hasProperty("key", Matchers.is((Object) "gamma"))));
        assertThat(entrySet, Matchers.hasItem(Matchers.<Map.Entry<Object, Object>>hasProperty("value", Matchers.is((Object) true))));

        // Remove one entry via the iterator and verify the JsonObject reflects the change
        Iterator<Map.Entry<Object, Object>> it = entrySet.iterator();
        while (it.hasNext()) {
            Map.Entry<Object, Object> e = it.next();
            if ("beta".equals(e.getKey())) {
                it.remove(); // remove the entry for key "beta"
                break;
            }
        }

        // After removal, the JsonObject should no longer contain the key "beta"
        assertFalse("JsonObject should not contain key 'beta' after removal via entrySet iterator", json.containsKey("beta"));
        // The entry set size should have decreased accordingly
        assertEquals("Entry set size should be reduced after removal", 2, json.entrySet().size());
    }
}
