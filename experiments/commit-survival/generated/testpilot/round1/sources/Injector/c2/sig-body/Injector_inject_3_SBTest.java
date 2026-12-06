package com.cedarsoftware.io.reflect;

import com.cedarsoftware.io.JsonIoException;
import org.junit.Test;
import org.mockito.Mockito;

import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class Injector_inject_3_SBTest {

    @Test
    public void testInject() {
        // Create a mock Injector that calls real methods unless stubbed.
        Injector injector = Mockito.mock(Injector.class, Mockito.CALLS_REAL_METHODS);

        // Stub the helper methods used in the null‑object path.
        Mockito.when(injector.getName()).thenReturn("myField");
        Mockito.when(injector.getDisplayName()).thenReturn("MyClass.myField");

        // Verify that a null target object causes a JsonIoException with the expected message.
        JsonIoException thrown = assertThrows(JsonIoException.class, () -> injector.inject(null, "anyValue"));
        assertThat(thrown.getMessage(), containsString("Attempting to set field: myField on null object."));
    }
}
