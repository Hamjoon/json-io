package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptionsBuilder;
import com.cedarsoftware.io.WriteOptions;
import java.util.Set;
import java.lang.reflect.Field;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

public class WriteOptionsBuilder_addNotCustomWrittenClass_33_SDTest {

    @Test
    public void testAddNotCustomWrittenClass() throws Exception {
        // a simple class to add to the not‑custom‑written list
        class Dummy {}

        // create a fresh builder
        WriteOptionsBuilder builder = new WriteOptionsBuilder();

        // verify that the method returns the same builder (for fluent chaining)
        WriteOptionsBuilder returned = builder.addNotCustomWrittenClass(Dummy.class);
        assertSame("addNotCustomWrittenClass should return the same builder instance", builder, returned);

        // build the WriteOptions
        WriteOptions options = builder.build();

        // Use reflection to obtain the internal set of not‑custom‑written classes
        Field field = WriteOptions.class.getDeclaredField("notCustomWrittenClasses");
        field.setAccessible(true);
        @SuppressWarnings("unchecked")
        Set<Class<?>> notCustomSet = (Set<Class<?>>) field.get(options);

        // the set must be non‑null and contain the class we added
        assertNotNull("The not‑custom written class set should not be null", notCustomSet);
        assertThat("The set should contain the Dummy class", notCustomSet, Matchers.hasItem(Dummy.class));
    }
}
