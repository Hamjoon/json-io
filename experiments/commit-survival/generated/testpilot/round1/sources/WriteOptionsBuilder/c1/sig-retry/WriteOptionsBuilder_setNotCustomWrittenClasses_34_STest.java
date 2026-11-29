package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptionsBuilder;
import com.cedarsoftware.io.WriteOptions;
import org.junit.Test;
import java.util.Arrays;
import java.util.Collection;
import java.util.List;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class WriteOptionsBuilder_setNotCustomWrittenClasses_34_STest {

    @Test
    public void testSetNotCustomWrittenClasses() {
        // Arrange – create a builder and a collection of classes to register
        WriteOptionsBuilder builder = new WriteOptionsBuilder();
        List<Class<?>> classes = Arrays.asList(String.class, Integer.class);

        // Act – invoke the method under test
        WriteOptionsBuilder returned = builder.setNotCustomWrittenClasses(classes);

        // Assert – the builder should be returned for fluent chaining
        assertSame("setNotCustomWrittenClasses should return the same builder instance", builder, returned);

        // Build the WriteOptions instance and retrieve the stored collection
        WriteOptions options = builder.build();
        Collection<Class<?>> stored = options.getNotCustomWrittenClasses();

        // Assert – the internal collection should contain exactly the supplied classes
        assertNotNull("Internal notCustomWrittenClasses collection must not be null", stored);
        assertThat("Stored classes must match the supplied collection",
                stored, containsInAnyOrder(String.class, Integer.class));
    }
}
