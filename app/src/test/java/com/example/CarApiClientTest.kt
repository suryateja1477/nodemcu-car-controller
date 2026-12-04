package com.example

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class CarApiClientTest {

    @Test
    fun validLocalIpAndCommand_buildsExpectedUrl() {
        val url = CarApiClient.buildCommandUrl("192.168.4.1", "F")
        assertNotNull(url)
        assertEquals("http://192.168.4.1/?State=F", url.toString())
    }

    @Test
    fun validLocalIpWithPortAndWhitespace_buildsExpectedUrl() {
        val url = CarApiClient.buildCommandUrl("  192.168.1.50:8080  ", "S")
        assertNotNull(url)
        assertEquals("http://192.168.1.50:8080/?State=S", url.toString())
    }

    @Test
    fun rejectsPublicIpAndExternalHosts() {
        assertFalse(CarApiClient.isValidLocalIpAddress("8.8.8.8"))
        assertFalse(CarApiClient.isValidLocalIpAddress("evil.com"))
        assertNull(CarApiClient.buildCommandUrl("8.8.8.8", "F"))
        assertNull(CarApiClient.buildCommandUrl("evil.com", "F"))
    }

    @Test
    fun rejectsUrlPathQueryAndUserinfoInjection() {
        assertNull(CarApiClient.buildCommandUrl("192.168.4.1/admin?x=1", "F"))
        assertNull(CarApiClient.buildCommandUrl("user@192.168.4.1", "F"))
        assertNull(CarApiClient.buildCommandUrl("192.168.4.1#frag", "F"))
    }

    @Test
    fun rejectsDisallowedCommands() {
        assertNull(CarApiClient.buildCommandUrl("192.168.4.1", "F&admin=1"))
        assertNull(CarApiClient.buildCommandUrl("192.168.4.1", "X"))
    }
}
