package com.cedarsoftware.io;

import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import java.util.ArrayList;
import java.util.List;

/**
 * Tests for {@link JsonObject#getLength()}.
 */
public class JsonObject_getLength_8_SBTest {

    @Test
    public void testGetLength_happyPath() {
        // Create a collection with a known size (12) and wrap it in a JsonObject.
        List<Integer> list = new ArrayList<>();
        for (int i = 0; i < 12; i++) {
            list.add(i);
        }
        JsonObject happy = new JsonObject(list);

        // Verify that getLength() returns the collection size.
        assertEquals("When the underlying object is a collection, getLength() should return its size",
                     12, happy.getLength());
    }

    @Test
    public void testGetLength_errorPath() {
        // Wrap a non‑collection object (a String) in a JsonObject.
        JsonObject sad = new JsonObject("not a collection");

        // Expect a JsonIoException because getLength() cannot be applied to a non‑collection.
        try {
            sad.getLength();
            fail("Expected JsonIoException because the underlying object is not a collection");
        } catch (JsonIoException e) {
            // Verify that the exception message contains the expected hint.
            assertThat(e.getMessage(),
                       Matchers.containsString("getLength() called on a non-collection"));
        }
    }
}
