package com.cedarsoftware.io;

import com.cedarsoftware.io.ReadOptionsBuilder;
import com.cedarsoftware.io.ReadOptions;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import java.lang.reflect.Field;
import java.util.Set;

/**
 * Tests the permanent non‑referenceable class registration on {@link ReadOptionsBuilder}.
 */
public class ReadOptionsBuilder_addPermanentNonReferenceableClass_7_SDTest {

    @Test
    public void testAddPermanentNonReferenceableClass() throws Exception {
        // A simple class used only for this test
        class Dummy {}

        // Register the class permanently
        ReadOptionsBuilder.addPermanentNonReferenceableClass(Dummy.class);

        // Build a fresh ReadOptions instance – it should contain the permanently registered class
        ReadOptions opts = new ReadOptionsBuilder().build();

        // Use reflection to obtain the (private) set of non‑referenceable classes from ReadOptions
        Field nonRefField = ReadOptions.class.getDeclaredField("nonReferenceableClasses");
        nonRefField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Set<Class<?>> nonRefSet = (Set<Class<?>>) nonRefField.get(opts);

        assertThat("Permanent non‑referenceable classes should contain Dummy",
                nonRefSet,
                Matchers.hasItem(Dummy.class));

        // -----------------------------------------------------------------
        // Clean‑up: remove the class from the static permanent set so that
        // other tests (if any) are not affected by this registration.
        // -----------------------------------------------------------------
        Field permanentField = ReadOptionsBuilder.class.getDeclaredField("PERMANENT_NON_REFERENCEABLE");
        permanentField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Set<Class<?>> permanentSet = (Set<Class<?>>) permanentField.get(null);
        permanentSet.remove(Dummy.class);
    }
}
