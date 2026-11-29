package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptionsBuilder;
import org.junit.Test;
import java.lang.reflect.Field;
import java.util.Arrays;
import java.util.Collection;
import java.util.Collections;
import java.util.HashSet;
import java.util.Set;
import static org.junit.Assert.*;

public class WriteOptionsBuilder_setNotCustomWrittenClasses_36_SBTest {

    @Test
    public void testSetNotCustomWrittenClasses() throws Exception {
        WriteOptionsBuilder builder = new WriteOptionsBuilder();

        // first set of classes
        Collection<Class<?>> first = Arrays.asList(String.class, Integer.class);
        builder.setNotCustomWrittenClasses(first);
        Set<Class<?>> storedFirst = getNotCustomWrittenClasses(builder);
        assertEquals(new HashSet<>(first), storedFirst);

        // second set of classes – should replace the first set
        Collection<Class<?>> second = Collections.singletonList(Double.class);
        builder.setNotCustomWrittenClasses(second);
        Set<Class<?>> storedSecond = getNotCustomWrittenClasses(builder);
        assertEquals(new HashSet<>(second), storedSecond);
    }

    /**
     * Uses reflection to retrieve the internal Set<Class<?>> that WriteOptionsBuilder stores
     * for the "notCustomWrittenClasses" option.
     */
    @SuppressWarnings("unchecked")
    private Set<Class<?>> getNotCustomWrittenClasses(WriteOptionsBuilder builder) throws Exception {
        // Access the private 'options' field inside WriteOptionsBuilder
        Field optionsField = WriteOptionsBuilder.class.getDeclaredField("options");
        optionsField.setAccessible(true);
        Object options = optionsField.get(builder);

        // Access the private 'notCustomWrittenClasses' field inside the options object
        Field notCustomField = options.getClass().getDeclaredField("notCustomWrittenClasses");
        notCustomField.setAccessible(true);
        return (Set<Class<?>>) notCustomField.get(options);
    }
}
