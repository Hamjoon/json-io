package com.cedarsoftware.io;

import com.cedarsoftware.io.MetaUtils;
import org.junit.Test;
import java.lang.reflect.AccessibleObject;
import java.lang.reflect.Field;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;
import org.mockito.Mockito;
import static org.mockito.Mockito.*;

public class MetaUtils_trySetAccessible_14_SBTest {

    // Simple class with a private field to test real reflection behavior
    private static class Dummy {
        private int secret = 42;
    }

    @Test
    public void testTrySetAccessible() throws Exception {
        // ----- Part 1: real AccessibleObject (Field) -----
        Field secretField = Dummy.class.getDeclaredField("secret");
        // pre‑condition: field should not be accessible
        assertFalse(secretField.isAccessible());

        // invoke the method under test
        MetaUtils.trySetAccessible(secretField);

        // post‑condition: field must now be accessible
        assertTrue(secretField.isAccessible());

        // verify we can actually read the private value via reflection
        Dummy d = new Dummy();
        int value = (int) secretField.get(d);
        assertEquals(42, value);

        // ----- Part 2: mock AccessibleObject that throws -----
        AccessibleObject mockObj = mock(AccessibleObject.class);
        // make setAccessible(true) throw a SecurityException
        doThrow(new SecurityException("simulated")).when(mockObj).setAccessible(true);

        // The method should swallow the exception – no exception should propagate
        try {
            MetaUtils.trySetAccessible(mockObj);
        } catch (Exception e) {
            fail("Exception should have been ignored by trySetAccessible, but got: " + e);
        }

        // Verify that setAccessible(true) was indeed invoked on the mock
        verify(mockObj, times(1)).setAccessible(true);
    }
}
