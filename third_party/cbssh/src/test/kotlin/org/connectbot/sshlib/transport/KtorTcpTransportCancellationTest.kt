package org.connectbot.sshlib.transport

import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineStart
import kotlinx.coroutines.async
import kotlinx.coroutines.delay
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.withTimeout
import java.net.InetAddress
import java.net.ServerSocket
import kotlin.test.Test
import kotlin.test.assertIs

class KtorTcpTransportCancellationTest {
    @Test
    fun `cancelled read is not reported as a transport failure`() = runBlocking<Unit> {
        ServerSocket(0, 1, InetAddress.getLoopbackAddress()).use { server ->
            val transport = KtorTcpTransport("127.0.0.1", server.localPort)
            try {
                withTimeout(10_000) {
                    transport.connect()
                    var failure: Throwable? = null
                    val read = async(start = CoroutineStart.UNDISPATCHED) {
                        try {
                            transport.read(1)
                        } catch (e: Exception) {
                            failure = e
                            throw e
                        }
                    }
                    delay(100)
                    read.cancel()
                    read.join()
                    assertIs<CancellationException>(failure)
                }
            } finally {
                transport.close()
            }
        }
    }
}
