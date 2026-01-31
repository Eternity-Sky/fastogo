package com.fastogo.proxy.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.fastogo.proxy.data.ProxyNode
import com.fastogo.proxy.data.ProxyStatus
import com.fastogo.proxy.data.ProxyType
import com.fastogo.proxy.proxy.ProxyManager
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import java.util.UUID

class ProxyViewModel : ViewModel() {
    private val proxyManager = ProxyManager()
    
    private val _proxyNodes = MutableStateFlow(getSampleNodes())
    val proxyNodes: StateFlow<List<ProxyNode>> = _proxyNodes.asStateFlow()
    
    val proxyStatus: StateFlow<ProxyStatus> = proxyManager.status

    private fun getSampleNodes(): List<ProxyNode> {
        return listOf(
            ProxyNode(
                id = UUID.randomUUID().toString(),
                name = "US East HTTP",
                host = "proxy-us-east.example.com",
                port = 8080,
                type = ProxyType.HTTP
            ),
            ProxyNode(
                id = UUID.randomUUID().toString(),
                name = "EU West HTTPS",
                host = "proxy-eu-west.example.com",
                port = 8443,
                type = ProxyType.HTTPS
            ),
            ProxyNode(
                id = UUID.randomUUID().toString(),
                name = "Asia SOCKS4",
                host = "proxy-asia.example.com",
                port = 1080,
                type = ProxyType.SOCKS4
            ),
            ProxyNode(
                id = UUID.randomUUID().toString(),
                name = "US West SOCKS5",
                host = "proxy-us-west.example.com",
                port = 1080,
                type = ProxyType.SOCKS5,
                username = "user",
                password = "pass"
            )
        )
    }

    fun connectToNode(node: ProxyNode) {
        viewModelScope.launch {
            proxyManager.connectToProxy(node)
        }
    }

    fun disconnect() {
        proxyManager.disconnect()
    }

    fun addNode(node: ProxyNode) {
        _proxyNodes.value = _proxyNodes.value + node
    }

    fun removeNode(nodeId: String) {
        _proxyNodes.value = _proxyNodes.value.filter { it.id != nodeId }
    }
}