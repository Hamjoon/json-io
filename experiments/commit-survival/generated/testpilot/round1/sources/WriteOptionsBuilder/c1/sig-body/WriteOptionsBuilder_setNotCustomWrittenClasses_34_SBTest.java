package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptionsBuilder;
import org.junit.Test;
import java.util.Arrays;
import java.util.Collection;
import java.util.Collections;
import java.lang.reflect.Field;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class WriteOptionsBuilder_setNotCustomWrittenClasses_34_SBTest {

    @Test
    public void testSetNotCustomWrittenClasses() throws Exception {
        // Create a builder and set an initial collection of classes
        WriteOptionsBuilder builder = new WriteOptionsBuilder();
        builder.setNotCustomWrittenClasses(Arrays.asList(String.class, Integer.class));

        // Use reflection to reach the internal 'options.notCustomWrittenClasses' collection
        Field optionsField = WriteOptionsBuilder.class.getDeclaredField("options");
        optionsField.setAccessible(true);
        Object options = optionsField.get(builder);

        Field notCustomField = options.getClass().getDeclaredField("notCustomWrittenClasses");
        notCustomField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Collection<Class<?>> notCustom = (Collection<Class<?>>) notCustomField.get(options);

        // Verify that the collection contains exactly the classes we set
        assertThat("Initial notCustomWrittenClasses should contain String and Integer",
                notCustom, containsInAnyOrder(String.class, Integer.class));

        // Call the method again with a different collection and verify it replaces the previous one
        builder.setNotCustomWrittenClasses(Collections.singletonList(Double.class));

        // Re‑read the internal collection after the second call
        @SuppressWarnings("unchecked")
        Collection<Class<?>> notCustomAfterSecondCall = (Collection<Class<?>>) notCustomField.get(options);

        // The collection should now contain only Double.class
        assertThat("After second call, notCustomWrittenClasses should contain only Double",
                notCustomAfterSecondCall, contains(Double.class));
    }
}
