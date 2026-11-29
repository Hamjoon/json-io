package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptionsBuilder;
import com.cedarsoftware.io.WriteOptions;
import java.util.Set;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

public class WriteOptionsBuilder_addNotCustomWrittenClass_33_SDTest {

    @Test
    public void testAddNotCustomWrittenClass() {
        // a simple class to add to the not‑custom‑written list
        class Dummy {}

        // create a fresh builder
        WriteOptionsBuilder builder = new WriteOptionsBuilder();

        // verify that the method returns the same builder (for fluent chaining)
        WriteOptionsBuilder returned = builder.addNotCustomWrittenClass(Dummy.class);
        assertSame("addNotCustomWrittenClass should return the same builder instance", builder, returned);

        // build the WriteOptions and inspect the internal set
        WriteOptions options = builder.build();
        Set<Class<?>> notCustomSet = options.getNotCustomWrittenClasses();

        // the set must be non‑null and contain the class we added
        assertNotNull("The not‑custom written class set should not be null", notCustomSet);
        assertThat("The set should contain the Dummy class", notCustomSet, Matchers.hasItem(Dummy.class));
    }
}
