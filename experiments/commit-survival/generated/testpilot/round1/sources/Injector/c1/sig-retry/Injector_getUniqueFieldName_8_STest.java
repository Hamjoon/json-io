package com.cedarsoftware.io.reflect;

import com.cedarsoftware.io.reflect.Injector;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

import java.lang.invoke.MethodHandle;
import java.lang.reflect.Field;

public class Injector_getUniqueFieldName_8_STest {

    @Test
    public void testGetUniqueFieldName() {
        // Arrange: create an Injector with dummy constructor arguments.
        // The getUniqueFieldName() method does not depend on these arguments,
        // so passing null / empty values is sufficient for the test.
        Field dummyField = null;
        MethodHandle dummyMethodHandle = null;
        String dummyName = "";
        String dummyType = "";
        Injector injector = new Injector(dummyField, dummyMethodHandle, dummyName, dummyType);

        // Act
        String name1 = injector.getUniqueFieldName();
        String name2 = injector.getUniqueFieldName();

        // Assert
        assertNotNull("First generated name should not be null", name1);
        assertNotNull("Second generated name should not be null", name2);
        // The two generated names must be different
        assertThat("Generated names should be unique", name1, Matchers.not(Matchers.equalTo(name2)));
        // Both names should contain a numeric suffix (the exact prefix is implementation‑dependent)
        assertThat("First name should contain a numeric suffix", name1, Matchers.matchesPattern(".*\\d+"));
        assertThat("Second name should contain a numeric suffix", name2, Matchers.matchesPattern(".*\\d+"));
    }
}
