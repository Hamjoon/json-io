package com.cedarsoftware.io.factory;

import com.cedarsoftware.io.JsonObject;
import com.cedarsoftware.io.Resolver;
import com.cedarsoftware.io.SealedSupplier;
import com.cedarsoftware.util.SealableList;
import org.junit.Test;
import org.mockito.Mockito;

import static org.junit.Assert.assertTrue;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.instanceOf;

public class ImmutableListFactory_newInstance_1_SBTest {

    @Test
    public void testNewInstance() {
        // Arrange: mock a Resolver that supplies a sealed‑state supplier returning true
        @SuppressWarnings("unchecked")
        SealedSupplier sealedSupplier = Mockito.mock(SealedSupplier.class);
        Mockito.when(sealedSupplier.get()).thenReturn(true);

        Resolver resolver = Mockito.mock(Resolver.class);
        Mockito.when(resolver.getSealedSupplier()).thenReturn(sealedSupplier);

        JsonObject jsonObject = new JsonObject(); // content is irrelevant for this factory

        ImmutableListFactory factory = new ImmutableListFactory();

        // Act: invoke the factory method
        Object result = factory.newInstance(Object.class, jsonObject, resolver);

        // Assert: result is a SealableList and its sealed supplier behaves as mocked
        assertThat(result, instanceOf(SealableList.class));

        @SuppressWarnings("unchecked")
        SealableList<Object> sealableList = (SealableList<Object>) result;

        // The SealableList should delegate its sealed state to the supplied Supplier
        assertTrue("SealableList should report sealed state as true", sealableList.isSealed());

        // Verify that the resolver's supplier was actually consulted
        Mockito.verify(sealedSupplier, Mockito.atLeastOnce()).get();
    }
}
