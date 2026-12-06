package com.cedarsoftware.io;

import com.cedarsoftware.io.Unsafe;
import org.junit.Test;
import static org.junit.Assert.*;

public class Unsafe_allocateInstance_1_STest {

    @Test
    public void testAllocateInstance() {
        // A class whose constructor should never be invoked.
        class Sample {
            int value = -1; // default set to a sentinel
            Sample() {
                // If this constructor runs, the test should fail.
                value = 42;
                throw new RuntimeException("Constructor should not be called");
            }
        }

        try {
            // Allocate an instance without invoking the constructor.
            Object obj = Unsafe.allocateInstance(Sample.class);
            assertNotNull("allocateInstance returned null", obj);
            assertTrue("Returned object is not an instance of Sample", obj instanceof Sample);

            Sample sample = (Sample) obj;
            // Since the constructor was not run, the field should retain its default value (0 for int).
            // The explicit initializer (-1) is also not executed, so we expect the Java default 0.
            assertEquals("Field 'value' should have default int value 0", 0, sample.value);
        } catch (Exception e) {
            fail("allocateInstance threw an unexpected exception: " + e);
        }
    }
}
