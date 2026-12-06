package com.cedarsoftware.io.factory;

import com.cedarsoftware.io.JsonIoException;
import com.cedarsoftware.io.JsonObject;
import com.cedarsoftware.io.Resolver;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;
import org.mockito.invocation.InvocationOnMock;
import org.mockito.stubbing.Answer;

public class CharacterPrimArrayFactory_newInstance_1_SBTest {

    @Test
    public void testNewInstance() {
        CharacterPrimArrayFactory factory = new CharacterPrimArrayFactory();

        // ---------- case 1: items == null ----------
        JsonObject nullItemsObj = Mockito.mock(JsonObject.class);
        Mockito.when(nullItemsObj.getItems()).thenReturn(null);
        Mockito.when(nullItemsObj.setTarget(null)).thenReturn(null);
        assertNull("When JsonObject.getItems() returns null the factory should return null",
                factory.newInstance(char[].class, nullItemsObj, Mockito.mock(Resolver.class)));

        // ---------- case 2: empty array ----------
        JsonObject emptyItemsObj = Mockito.mock(JsonObject.class);
        Mockito.when(emptyItemsObj.getItems()).thenReturn(new Object[0]);
        Mockito.when(emptyItemsObj.setTarget(Mockito.any()))
                .thenAnswer(new Answer<Object>() {
                    @Override
                    public Object answer(InvocationOnMock invocation) {
                        return invocation.getArgument(0);
                    }
                });
        Object emptyResult = factory.newInstance(char[].class, emptyItemsObj, Mockito.mock(Resolver.class));
        assertTrue("Result should be a char[]", emptyResult instanceof char[]);
        assertEquals("Empty char[] should have length 0", 0, ((char[]) emptyResult).length);

        // ---------- case 3: single String ----------
        JsonObject singleStringObj = Mockito.mock(JsonObject.class);
        String source = "hello";
        Mockito.when(singleStringObj.getItems()).thenReturn(new Object[]{ source });
        Mockito.when(singleStringObj.setTarget(Mockito.any()))
                .thenAnswer(invocation -> invocation.getArgument(0));
        Object singleResult = factory.newInstance(char[].class, singleStringObj, Mockito.mock(Resolver.class));
        assertTrue("Result should be a char[]", singleResult instanceof char[]);
        assertArrayEquals("char[] should contain the characters of the source string",
                source.toCharArray(), (char[]) singleResult);

        // ---------- case 4: more than one element -> exception ----------
        JsonObject tooManyObj = Mockito.mock(JsonObject.class);
        Mockito.when(tooManyObj.getItems()).thenReturn(new Object[]{ "a", "b" });
        Mockito.when(tooManyObj.getLine()).thenReturn(10);
        Mockito.when(tooManyObj.getCol()).thenReturn(20);
        try {
            factory.newInstance(char[].class, tooManyObj, Mockito.mock(Resolver.class));
            fail("Expected JsonIoException when more than one element is present");
        } catch (JsonIoException e) {
            assertThat(e.getMessage(),
                    Matchers.containsString("char[] should only have one String"));
            assertThat(e.getMessage(),
                    Matchers.containsString("found 2"));
            assertThat(e.getMessage(),
                    Matchers.containsString("line 10"));
            assertThat(e.getMessage(),
                    Matchers.containsString("col 20"));
        }
    }
}
