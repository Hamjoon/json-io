package com.cedarsoftware.io;

import com.cedarsoftware.io.MetaUtils;
import com.cedarsoftware.io.Converter;               // <-- added import
import org.junit.Test;
import org.mockito.Mockito;

import java.util.Collections;
import java.util.List;

import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

public class MetaUtils_newInstance_8_SBDTest {

    /** Simple class with a public no‑arg constructor. */
    public static class NoArgClass {
        // no fields needed
    }

    @Test
    public void testNewInstance() {
        // ------------------------------------------------------------
        // 1. Verify that a normal class with a no‑arg constructor can be
        //    instantiated when an empty argument collection is supplied.
        // ------------------------------------------------------------
        Converter mockConverter = Mockito.mock(Converter.class);
        List<?> emptyArgs = Collections.emptyList();

        Object result = MetaUtils.newInstance(mockConverter, NoArgClass.class, emptyArgs);
        assertNotNull("MetaUtils should return a non‑null instance", result);
        assertThat("Returned object should be of type NoArgClass", result, instanceOf(NoArgClass.class));

        // ------------------------------------------------------------
        // 2. Verify that attempting to instantiate a prohibited class
        //    (ProcessBuilder) results in an IllegalArgumentException.
        // ------------------------------------------------------------
        try {
            MetaUtils.newInstance(mockConverter, ProcessBuilder.class, emptyArgs);
            fail("Instantiating ProcessBuilder should have thrown IllegalArgumentException");
        } catch (IllegalArgumentException expected) {
            assertThat(expected.getMessage(),
                    containsString("For security reasons, json-io does not allow instantiation"));
        }
    }
}
