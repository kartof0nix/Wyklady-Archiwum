package com.pdk.data.PKP;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

import com.pdk.data.Base.Station;

public class PkpStationTest {

    @Test
    public void testInstance() {
        var a = new PkpStation();

        assertTrue(a instanceof Station);

        Long remoteId = 1315L;
        String name = "Włoszczowa Północ";

        a.setRemoteId(remoteId);
        a.setName(name);
        a.setId(213L);

        assertEquals(Station.PKP_ID_OFFSET + 213L, a.getLocalId());
        assertEquals(name, a.getName());
        assertEquals(remoteId, a.getRemoteId());
    }
}