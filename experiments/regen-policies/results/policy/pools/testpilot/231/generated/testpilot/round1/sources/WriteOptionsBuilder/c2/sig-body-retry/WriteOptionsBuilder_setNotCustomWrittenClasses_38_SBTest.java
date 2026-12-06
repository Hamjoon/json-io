package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptionsBuilder;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.Collection;
import java.lang.reflect.Field;

public class WriteOptionsBuilder_setNotCustomWrittenClasses_38_SBTest {

    @Test
    public void testSetNotCustomWrittenClasses() throws Exception {
        // Create a fresh builder
        WriteOptionsBuilder builder = new WriteOptionsBuilder();

        // Helper to fetch the current 'notCustomWrittenClasses' collection from the builder's options
        Collection<Class<?>> getNotCustomCollection() throws Exception {
            // Access the private 'options' field inside the builder
            Field optionsField = WriteOptionsBuilder.class.getDeclaredField("options");
            optionsField.setAccessible(true);
            Object options = optionsField.get(builder);

            // Access the private 'notCustomWrittenClasses' collection inside the options object
            Field notCustomField = options.getClass().getDeclaredField("notCustomWrittenClasses");
            notCustomField.setAccessible(true);
            @SuppressWarnings("unchecked")
            Collection<Class<?>> notCustom = (Collection<Class<?>>) notCustomField.get(options);
            return notCustom;
        }

        // -----------------------------------------------------------------
        // First set of classes
        // -----------------------------------------------------------------
        List<Class<?>> firstClasses = Arrays.asList(String.class, Integer.class);
        builder.setNotCustomWrittenClasses(firstClasses);

        Collection<Class<?>> notCustomAfterFirst = getNotCustomCollection();
        assertThat("After first call, collection should contain String and Integer",
                notCustomAfterFirst, Matchers.containsInAnyOrder(String.class, Integer.class));

        // -----------------------------------------------------------------
        // Second set of classes – should replace the previous contents
        // -----------------------------------------------------------------
        List<Class<?>> secondClasses = Collections.singletonList(Double.class);
        builder.setNotCustomWrittenClasses(secondClasses);

        Collection<Class<?>> notCustomAfterSecond = getNotCustomCollection();
        assertThat("After second call, collection should contain only Double",
                notCustomAfterSecond, Matchers.containsInAnyOrder(Double.class));
    }
}
