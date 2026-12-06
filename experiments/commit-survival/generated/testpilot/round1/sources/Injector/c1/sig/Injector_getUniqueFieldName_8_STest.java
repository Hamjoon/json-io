package com.cedarsoftware.io.reflect;

import com.cedarsoftware.io.reflect.Injector;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

public class Injector_getUniqueFieldName_8_STest {

    @Test
    public void testGetUniqueFieldName() {
        // Arrange
        Injector injector = new Injector();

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
