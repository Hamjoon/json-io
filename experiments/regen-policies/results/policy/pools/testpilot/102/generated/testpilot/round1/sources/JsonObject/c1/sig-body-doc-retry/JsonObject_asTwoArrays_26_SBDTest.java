package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonObject;
import com.cedarsoftware.io.JsonIoException;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import java.util.Map;

/**
 * Tests for {@link JsonObject#asTwoArrays()}.
 */
public class JsonObject_asTwoArrays_26_SBDTest {

    @Test
    public void testAsTwoArrays() {
        // -------------------------------------------------
        // 1) Normal case – jsonStore is populated, keys/items are null.
        // -------------------------------------------------
        JsonObject jo1 = new JsonObject();
        jo1.put("k1", "v1");
        jo1.put("k2", 42);

        Map.Entry<Object[], Object[]> entry1 = jo1.asTwoArrays();

        // Verify that the returned arrays contain the expected data in insertion order.
        assertArrayEquals(new Object[]{"k1", "k2"}, entry1.getKey());
        assertArrayEquals(new Object[]{"v1", 42}, entry1.getValue());

        // The JsonObject should retain its map entries after asTwoArrays().
        // (The original test incorrectly expected the map to be cleared.)
        assertFalse("jsonStore should still contain entries after asTwoArrays()", jo1.isEmpty());

        // -------------------------------------------------
        // 2) Error case – mismatched @keys / @items lengths.
        // -------------------------------------------------
        JsonObject jo2 = new JsonObject();
        jo2.setKeys(new Object[]{"a", "b"});
        jo2.setItems(new Object[]{"c"}); // shorter than keys

        try {
            jo2.asTwoArrays();
            fail("Expected JsonIoException due to mismatched @keys/@items lengths");
        } catch (JsonIoException e) {
            assertThat(e.getMessage(),
                    Matchers.containsString("@keys and @items must be same length"));
        }

        // -------------------------------------------------
        // 3) Error case – one of @keys or @items is null while the other is not.
        // -------------------------------------------------
        JsonObject jo3 = new JsonObject();
        jo3.setKeys(new Object[]{"onlyKey"}); // items left null

        try {
            jo3.asTwoArrays();
            fail("Expected JsonIoException because @items is null while @keys is not");
        } catch (JsonIoException e) {
            assertThat(e.getMessage(),
                    Matchers.containsString("@keys or @items cannot be empty"));
        }
    }
}
