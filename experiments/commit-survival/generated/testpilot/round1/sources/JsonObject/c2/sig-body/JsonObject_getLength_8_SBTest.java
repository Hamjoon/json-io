package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonObject;
import com.cedarsoftware.io.JsonIoException;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

/**
 * Tests for {@link JsonObject#getLength()}.
 */
public class JsonObject_getLength_8_SBTest {

    @Test
    public void testGetLength() {
        // ----- happy path: getLenientSize() returns a non‑null Integer -----
        JsonObject happy = Mockito.mock(JsonObject.class, Mockito.CALLS_REAL_METHODS);
        Mockito.doReturn(12).when(happy).getLenientSize();   // stub protected method
        assertEquals("When getLenientSize() returns a value, getLength() should return it",
                     12, happy.getLength());

        // ----- error path: getLenientSize() returns null -> exception thrown -----
        JsonObject sad = Mockito.mock(JsonObject.class, Mockito.CALLS_REAL_METHODS);
        Mockito.doReturn(null).when(sad).getLenientSize(); // simulate non‑collection
        try {
            sad.getLength();
            fail("Expected JsonIoException because getLenientSize() returned null");
        } catch (JsonIoException e) {
            // Verify that the exception message contains the expected hint
            assertThat(e.getMessage(),
                       Matchers.containsString("getLength() called on a non-collection"));
        }
    }
}
