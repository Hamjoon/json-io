package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonObject;
import com.cedarsoftware.io.JsonIoException;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

public class JsonObject_getLength_8_SBTest {

    @Test
    public void testGetLength() {
        // ----- Successful path: getLenientSize() returns a non‑null Integer -----
        JsonObject successObj = Mockito.mock(JsonObject.class, Mockito.CALLS_REAL_METHODS);
        Mockito.doReturn(7).when(successObj).getLenientSize();

        assertEquals("getLength() should return the value supplied by getLenientSize()", 7, successObj.getLength());

        // ----- Failure path: getLenientSize() returns null, causing an exception -----
        JsonObject failureObj = Mockito.mock(JsonObject.class, Mockito.CALLS_REAL_METHODS);
        Mockito.doReturn(null).when(failureObj).getLenientSize();

        // Set the internal line/col fields so the exception message can be verified
        try {
            java.lang.reflect.Field lineField = JsonObject.class.getDeclaredField("line");
            lineField.setAccessible(true);
            lineField.setInt(failureObj, 12);

            java.lang.reflect.Field colField = JsonObject.class.getDeclaredField("col");
            colField.setAccessible(true);
            colField.setInt(failureObj, 34);
        } catch (Exception e) {
            fail("Unable to set line/col via reflection: " + e);
        }

        try {
            failureObj.getLength();
            fail("Expected JsonIoException to be thrown when getLenientSize() returns null");
        } catch (JsonIoException ex) {
            // Verify that the exception message contains the line and column numbers we set
            assertThat(ex.getMessage(), Matchers.containsString("line 12"));
            assertThat(ex.getMessage(), Matchers.containsString("col 34"));
        }
    }
}
