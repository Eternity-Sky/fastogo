package com.fastogo.proxy.data

data class ProxyNode(
    val id: String,
    val name: String,
    val host: String,
    val port: Int,
    val type: ProxyType,
    val username: String? = null,
    val password: String? = null,
    val isActive: Boolean = false
)

enum class ProxyType {
    HTTP,
    HTTPS,
    SOCKS4,
    SOCKS5
}

data class ProxyStatus(
    val isConnected: Boolean = false,
    val currentNode: ProxyNode? = null,
    val connectionTime: Long? = null,
    val error: String? = null
)