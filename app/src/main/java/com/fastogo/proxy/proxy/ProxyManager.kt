package com.fastogo.proxy.proxy

import com.fastogo.proxy.data.ProxyNode
import com.fastogo.proxy.data.ProxyStatus
import com.fastogo.proxy.data.ProxyType
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import java.net.InetSocketAddress
import java.net.Proxy
import java.net.Socket
import javax.net.ssl.SSLSocket
import javax.net.ssl.SSLSocketFactory

class ProxyManager {
    private val _status = MutableStateFlow(ProxyStatus())
    val status: StateFlow<ProxyStatus> = _status.asStateFlow()

    private var currentProxy: Proxy? = null

    suspend fun connectToProxy(node: ProxyNode): Result<Unit> {
        return try {
            _status.value = _status.value.copy(
                isConnected = false,
                currentNode = node,
                error = null
            )

            val proxy = when (node.type) {
                ProxyType.HTTP, ProxyType.HTTPS -> {
                    createHttpProxy(node)
                }
                ProxyType.SOCKS4 -> {
                    createSocks4Proxy(node)
                }
                ProxyType.SOCKS5 -> {
                    createSocks5Proxy(node)
                }
            }

            // Test the connection
            testConnection(proxy, node)
            
            currentProxy = proxy
            _status.value = _status.value.copy(
                isConnected = true,
                connectionTime = System.currentTimeMillis()
            )
            
            Result.success(Unit)
        } catch (e: Exception) {
            _status.value = _status.value.copy(
                isConnected = false,
                error = e.message
            )
            Result.failure(e)
        }
    }

    fun disconnect() {
        currentProxy = null
        _status.value = ProxyStatus()
    }

    private fun createHttpProxy(node: ProxyNode): Proxy {
        val address = InetSocketAddress(node.host, node.port)
        return Proxy(Proxy.Type.HTTP, address)
    }

    private fun createSocks4Proxy(node: ProxyNode): Proxy {
        val address = InetSocketAddress(node.host, node.port)
        return Proxy(Proxy.Type.SOCKS, address)
    }

    private fun createSocks5Proxy(node: ProxyNode): Proxy {
        val address = InetSocketAddress(node.host, node.port)
        return Proxy(Proxy.Type.SOCKS, address)
    }

    private suspend fun testConnection(proxy: Proxy, node: ProxyNode) {
        val socket = when (node.type) {
            ProxyType.HTTPS -> {
                val sslSocketFactory = SSLSocketFactory.getDefault()
                sslSocketFactory.createSocket() as SSLSocket
            }
            else -> Socket(proxy)
        }
        
        socket.use {
            it.connect(InetSocketAddress("google.com", 80), 5000)
        }
    }

    fun getCurrentProxy(): Proxy? = currentProxy
}