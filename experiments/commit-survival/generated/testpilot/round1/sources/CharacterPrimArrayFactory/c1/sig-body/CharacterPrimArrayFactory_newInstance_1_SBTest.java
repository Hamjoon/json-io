package com.cedarsoftware.io.factory;

import com.cedarsoftware.io.JsonIoException;
import com.cedarsoftware.io.JsonObject;
import com.cedarsoftware.io.Resolver;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;
import static org.mockito.Mockito.*;

public class CharacterPrimArrayFactory_newInstance_1_SBTest {

    @Test
    public void testNewInstance() {
        CharacterPrimArrayFactory factory = new CharacterPrimArrayFactory();
        Resolver resolver = mock(Resolver.class); // not used by the method

        // ---------- case 1: items == null ----------
        JsonObject jNull = mock(JsonObject.class);
        captureTarget(jNull);
        when(jNull.getJsonArray()).thenReturn(null);
        char[] resultNull = factory.newInstance(char[].class, jNull, resolver);
        assertNull("Result should be null when JsonArray is null", resultNull);
        assertNull("Target should be set to null", getCapturedTarget(jNull));

        // ---------- case 2: empty array ----------
        JsonObject jEmpty = mock(JsonObject.class);
        captureTarget(jEmpty);
        when(jEmpty.getJsonArray()).thenReturn(new Object[0]);
        char[] resultEmpty = factory.newInstance(char[].class, jEmpty, resolver);
        assertNotNull("Result should not be null for empty array", resultEmpty);
        assertEquals("Result length should be 0 for empty array", 0, resultEmpty.length);
        assertSame("Target should be the same empty array instance", resultEmpty, getCapturedTarget(jEmpty));

        // ---------- case 3: single string ----------
        JsonObject jSingle = mock(JsonObject.class);
        captureTarget(jSingle);
        when(jSingle.getJsonArray()).thenReturn(new Object[]{"hello"});
        char[] resultSingle = factory.newInstance(char[].class, jSingle, resolver);
        assertArrayEquals("Result should match characters of the string",
                new char[]{'h', 'e', 'l', 'l', 'o'}, resultSingle);
        assertSame("Target should be the same char[] instance", resultSingle, getCapturedTarget(jSingle));

        // ---------- case 4: multiple items (exception) ----------
        JsonObject jMulti = mock(JsonObject.class);
        when(jMulti.getJsonArray()).thenReturn(new Object[]{"a", "b"});
        when(jMulti.getLine()).thenReturn(5);
        when(jMulti.getCol()).thenReturn(7);
        try {
            factory.newInstance(char[].class, jMulti, resolver);
            fail("Expected JsonIoException for multiple items");
        } catch (JsonIoException ex) {
            assertThat(ex.getMessage(), Matchers.containsString("char[] should only have one String"));
            assertThat(ex.getMessage(), Matchers.containsString("found 2"));
            assertThat(ex.getMessage(), Matchers.containsString("line 5"));
            assertThat(ex.getMessage(), Matchers.containsString("col 7"));
        }
    }

    /**
     * Helper that makes a mock JsonObject store the value passed to setTarget()
     * and return it from getTarget().
     */
    private void captureTarget(JsonObject mock) {
        final Object[] holder = new Object[1];
        doAnswer(invocation -> {
            holder[0] = invocation.getArgument(0);
            return null;
        }).when(mock).setTarget(any());
        when(mock.getTarget()).thenAnswer(invocation -> holder[0]);
    }

    /**
     * Retrieves the value captured by {@link #captureTarget(JsonObject)}.
     */
    private Object getCapturedTarget(JsonObject mock) {
        return mock.getTarget();
    }
}
