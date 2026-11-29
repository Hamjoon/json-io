package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptionsBuilder;
import org.junit.Test;
import java.util.*;
import java.lang.reflect.Field;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class WriteOptionsBuilder_setNotCustomWrittenClasses_36_SBDTest {

    @Test
    public void testSetNotCustomWrittenClasses() throws Exception {
        // Arrange – create a builder and obtain a handle to the internal notCustomWrittenClasses set
        WriteOptionsBuilder builder = new WriteOptionsBuilder();

        // Helper to fetch the internal Set<Class<?>> from the builder via reflection
        Set<Class<?>> notCustomSet = getNotCustomWrittenClassesSet(builder);

        // NOTE: The default set is pre‑populated with internal collection classes,
        // so we no longer assert that it is empty. The important part of the test
        // is that calling setNotCustomWrittenClasses replaces the contents.

        // Act – first call with a single class
        builder.setNotCustomWrittenClasses(Collections.singletonList(String.class));

        // Assert – the internal set now contains exactly String.class
        assertThat(notCustomSet, contains(String.class));

        // Act – second call with a different collection (should replace the previous contents)
        List<Class<?>> newClasses = Arrays.asList(Integer.class, Double.class);
        builder.setNotCustomWrittenClasses(newClasses);

        // Assert – the set now contains only Integer.class and Double.class, nothing else
        assertThat(notCustomSet, containsInAnyOrder(Integer.class, Double.class));
        assertThat(notCustomSet, not(hasItem(String.class)));
    }

    /**
     * Uses reflection to reach the private {@code options.notCustomWrittenClasses} field inside
     * {@link WriteOptionsBuilder}. This mirrors the internal state that the builder manipulates.
     */
    @SuppressWarnings("unchecked")
    private static Set<Class<?>> getNotCustomWrittenClassesSet(WriteOptionsBuilder builder) throws Exception {
        // WriteOptionsBuilder has a private field named "options"
        Field optionsField = WriteOptionsBuilder.class.getDeclaredField("options");
        optionsField.setAccessible(true);
        Object options = optionsField.get(builder);

        // The options object (WriteOptions) holds a Set<Class<?>> called "notCustomWrittenClasses"
        Field setField = options.getClass().getDeclaredField("notCustomWrittenClasses");
        setField.setAccessible(true);
        return (Set<Class<?>>) setField.get(options);
    }
}
