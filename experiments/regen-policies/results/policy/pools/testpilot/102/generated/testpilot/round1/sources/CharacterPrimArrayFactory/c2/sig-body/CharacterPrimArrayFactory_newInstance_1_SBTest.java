package com.cedarsoftware.io.factory;

import com.cedarsoftware.io.JsonIoException;
import com.cedarsoftware.io.JsonObject;
import com.cedarsoftware.io.Resolver;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;
import org.mockito.stubbing.Answer;

public class CharacterPrimArrayFactory_newInstance_1_SBTest {

    @Test
    public void testNewInstance() {
        CharacterPrimArrayFactory factory = new CharacterPrimArrayFactory();
        Resolver resolver = Mockito.mock(Resolver.class); // not used by the method

        // ---------- case 1: items == null ----------
        JsonObject jNull = Mockito.mock(JsonObject.class);
        Mockito.when(jNull.getItems()).thenReturn(null);
        // setTarget should simply return the argument it receives
        Mockito.when(jNull.setTarget(Mockito.any())).thenAnswer((Answer<Object>) invocation -> invocation.getArgument(0));
        Object resultNull = factory.newInstance(char[].class, jNull, resolver);
        assertNull("When items are null the result should be null", resultNull);
        Mockito.verify(jNull).setTarget(null);

        // ---------- case 2: empty array ----------
        JsonObject jEmpty = Mockito.mock(JsonObject.class);
        Mockito.when(jEmpty.getItems()).thenReturn(new Object[0]);
        Mockito.when(jEmpty.setTarget(Mockito.any())).thenAnswer((Answer<Object>) invocation -> invocation.getArgument(0));
        Object resultEmpty = factory.newInstance(char[].class, jEmpty, resolver);
        assertTrue("Result should be a char[]", resultEmpty instanceof char[]);
        assertEquals("Empty char[] should have length 0", 0, ((char[]) resultEmpty).length);
        Mockito.verify(jEmpty).setTarget(new char[0]);

        // ---------- case 3: single String ----------
        JsonObject jSingle = Mockito.mock(JsonObject.class);
        String source = "hello";
        Mockito.when(jSingle.getItems()).thenReturn(new Object[]{source});
        Mockito.when(jSingle.setTarget(Mockito.any())).thenAnswer((Answer<Object>) invocation -> invocation.getArgument(0));
        Object resultSingle = factory.newInstance(char[].class, jSingle, resolver);
        assertTrue("Result should be a char[]", resultSingle instanceof char[]);
        assertArrayEquals("char[] should match the characters of the source string",
                source.toCharArray(), (char[]) resultSingle);
        Mockito.verify(jSingle).setTarget(source.toCharArray());

        // ---------- case 4: more than one element -> exception ----------
        JsonObject jMulti = Mockito.mock(JsonObject.class);
        Mockito.when(jMulti.getItems()).thenReturn(new Object[]{"a", "b"});
        Mockito.when(jMulti.getLine()).thenReturn(10);
        Mockito.when(jMulti.getCol()).thenReturn(20);
        try {
            factory.newInstance(char[].class, jMulti, resolver);
            fail("Expected JsonIoException because more than one element was supplied");
        } catch (JsonIoException ex) {
            assertThat(ex.getMessage(), Matchers.containsString("char[] should only have one String"));
            assertThat(ex.getMessage(), Matchers.containsString("found 2"));
            assertThat(ex.getMessage(), Matchers.containsString("line 10"));
            assertThat(ex.getMessage(), Matchers.containsString("col 20"));
        }
    }
}
