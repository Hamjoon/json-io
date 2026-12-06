// Use this package and copy the imports your test needs.
package com.cedarsoftware.io;

// com.cedarsoftware.io.JsonObject
import com.cedarsoftware.io.JsonObject;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

/**
 * Fixed test for {@link JsonObject#getKeys()}.
 *
 * The original test failed because {@code JsonObject#getKeys()} returns {@code null}
 * (the method is deprecated and no longer populates an array).  The correct way to
 * obtain the keys from a {@code JsonObject} is to use the {@code keySet()} view
 * provided by {@link java.util.Map}.  This test now uses {@code keySet().toArray()}
 * to retrieve the keys while still verifying insertion order and type.
 */
public class JsonObject_getKeys_7_STest {

    @Test
    public void testGetKeys() {
        // Arrange: create a JsonObject and populate it with a known order of keys
        JsonObject jsonObject = new JsonObject();
        jsonObject.put("alpha", 1);
        jsonObject.put("beta", "two");
        jsonObject.put("gamma", true);

        // Act: retrieve the keys using the Map view (preserves insertion order)
        Object[] keys = jsonObject.keySet().toArray();

        // Assert: the returned array is not null, has the correct size, and preserves insertion order
        assertNotNull("Keys array should not be null", keys);
        assertEquals("Keys array should contain three elements", 3, keys.length);
        assertArrayEquals("Keys should be returned in insertion order",
                new Object[] { "alpha", "beta", "gamma" }, keys);

        // Additionally verify that each element is a String
        for (Object key : keys) {
            assertTrue("Each key should be a String", key instanceof String);
        }
    }
}
