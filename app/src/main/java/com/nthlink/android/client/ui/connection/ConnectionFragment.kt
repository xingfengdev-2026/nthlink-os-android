package com.nthlink.android.client.ui.connection

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.res.ColorStateList
import android.graphics.Color
import android.graphics.Typeface
import android.net.Uri
import android.os.Bundle
import android.util.Log
import android.view.Gravity
import android.view.LayoutInflater
import android.view.Menu
import android.view.MenuInflater
import android.view.MenuItem
import android.view.View
import android.view.ViewGroup
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast
import androidx.cardview.widget.CardView
import androidx.core.view.MenuProvider
import androidx.core.view.get
import androidx.core.view.isVisible
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import androidx.navigation.fragment.findNavController
import com.nthlink.android.client.App.Companion.TAG
import com.nthlink.android.client.R
import com.nthlink.android.client.databinding.FragmentConnectionBinding
import com.nthlink.android.client.storage.datastore.CommonDataStore
import com.nthlink.android.client.storage.sql.NewsAnalyzer
import com.nthlink.android.client.ui.common.BindingFragment
import com.nthlink.android.client.utils.MarginItemDecoration
import com.nthlink.android.client.utils.getColor
import com.nthlink.android.client.utils.getDb
import com.nthlink.android.client.utils.getRoot
import com.nthlink.android.client.utils.installFromGooglePlay
import com.nthlink.android.client.utils.removeAllCookies
import com.nthlink.android.client.utils.requireRatingApp
import com.nthlink.android.client.utils.showMaterialAlertDialog
import com.nthlink.android.client.utils.vibrate
import com.nthlink.android.core.Root
import com.nthlink.android.core.Root.Error
import com.nthlink.android.core.Root.Status
import com.nthlink.android.core.model.Config
import com.nthlink.android.core.utils.NO_RESOURCE
import kotlinx.coroutines.Dispatchers.IO
import kotlinx.coroutines.Dispatchers.Main
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import org.json.JSONObject
import org.koin.android.ext.android.inject

class ConnectionFragment : BindingFragment<FragmentConnectionBinding>(), MenuProvider {
    private val newsAdapter = NewsAdapter()
    private val dataStore: CommonDataStore by inject()

    private var landingPage: MenuItem? = null
    private var hasLandingPageShown: Boolean = false

    private lateinit var root: Root
    private lateinit var newsAnalyzer: NewsAnalyzer
    private lateinit var switch: SwitchBottomSheet

    private var vpnFlowsJob: Job? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        newsAnalyzer = NewsAnalyzer(getDb().clickedNewsDao(), lifecycleScope)

        // restore hasLandingPageShown
        lifecycleScope.launch(IO) {
            hasLandingPageShown = dataStore.readHasLandingPageShown()
        }
    }

    override fun bindView(
        inflater: LayoutInflater,
        container: ViewGroup?
    ): FragmentConnectionBinding {
        return FragmentConnectionBinding.inflate(inflater, container, false).also {
            switch = SwitchBottomSheet(it.switchBottomSheet, ::onSwitchExpanded)
        }
    }

    private fun onSwitchExpanded() {
        if (root.status == Status.CONNECTED && binding.newsList.isVisible) {
            removeAllCookies {
                newsAdapter.submitList(newsAnalyzer.getPinnedAndRecommendedNews())
            }
        }
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        root = getRoot()

        binding.switchBottomSheet.dragHandle.setOnClickListener {
            if (root.status == Status.CONNECTED) switch.toggle()
        }

        binding.switchBottomSheet.toggle.setOnClickListener {
            toggle()
            vibrate()
        }

        newsAdapter.onNewsItemClick = ::onNewsItemClick

        with(binding.newsList) {
            setHasFixedSize(false)
            adapter = newsAdapter
            addItemDecoration(MarginItemDecoration(18))
        }

        requireActivity().addMenuProvider(this, viewLifecycleOwner)

        vpnFlowsJob = lifecycleScope.launch {
            repeatOnLifecycle(Lifecycle.State.STARTED) {
                launch {
                    root.statusFlow.collect { updateUI(it) }
                }

                launch {
                    root.errorFlow.collect { showError(it) }
                }
            }
        }
    }

    private fun toggle() {
        if (root.status == Status.DISCONNECTED) {
            root.connect()
        } else {
            root.disconnect()
        }
    }

    private fun updateUI(status: Status) {
        with(binding) {
            // connection background
            val res = if (status == Status.CONNECTED) R.color.white else R.color.eggshell_white
            connectionPage.setBackgroundColor(getColor(res))

            // logo and title
            logo.isVisible = status != Status.CONNECTED
            logoTitle.isVisible = logo.isVisible

            // news list - hide when showing server info
            newsList.isVisible = false

            // server info - show when connected
            serverInfoScroll.isVisible = status == Status.CONNECTED

            // landing page icon
            landingPage?.isVisible = status == Status.CONNECTED

            // switch draggable
            switch.isDraggable = status == Status.CONNECTED

            when (status) {
                Status.DISCONNECTED -> {
                    Log.i(TAG, "updateConnectionUI: DISCONNECTED")

                    staticIndicator.isVisible = false
                    serverInfoScroll.isVisible = false

                    with(switchBottomSheet.toggle) {
                        isEnabled = true
                        setText(R.string.connection_label_connect)
                        setTextColor(getColor(R.color.white))
                        strokeColor = ColorStateList.valueOf(getColor(R.color.white))
                    }

                    switch.expand()

                    inAppReviews()
                }

                Status.INITIALIZING -> {
                    Log.i(TAG, "updateConnectionUI: INITIALIZING")

                    staticIndicator.isVisible = false

                    with(switchBottomSheet.toggle) {
                        isEnabled = false
                        setText(R.string.connection_server_state_initializing)
                        setTextColor(getColor(R.color.grey_C4C4C4))
                        strokeColor = ColorStateList.valueOf(getColor(R.color.grey_C4C4C4))
                    }
                }

                Status.CONNECTING -> {
                    Log.i(TAG, "updateConnectionUI: CONNECTING")

                    staticIndicator.isVisible = false

                    with(switchBottomSheet.toggle) {
                        isEnabled = false
                        setText(R.string.connection_server_state_connecting)
                        setTextColor(getColor(R.color.grey_C4C4C4))
                        strokeColor = ColorStateList.valueOf(getColor(R.color.grey_C4C4C4))
                    }

                    hasLandingPageShown = false
                }

                Status.CONNECTED -> {
                    Log.i(TAG, "updateConnectionUI: CONNECTED")

                    with(switchBottomSheet.toggle) {
                        isEnabled = true
                        setText(R.string.connection_label_disconnect)
                        setTextColor(getColor(R.color.white))
                        strokeColor = ColorStateList.valueOf(getColor(R.color.white))
                    }

                    switch.collapse()

                    // Always show server info instead of landing page
                    loadConfigAndShowServers()

                    lifecycleScope.launch {
                        dataStore.saveConnectedCount()
                    }
                }

                Status.DISCONNECTING -> {
                    Log.i(TAG, "updateConnectionUI: DISCONNECTING")

                    staticIndicator.isVisible = false

                    with(switchBottomSheet.toggle) {
                        isEnabled = false
                        setText(R.string.connection_server_state_disconnecting)
                        setTextColor(getColor(R.color.grey_C4C4C4))
                        strokeColor = ColorStateList.valueOf(getColor(R.color.grey_C4C4C4))
                    }

                    newsAdapter.submitList(null)
                    newsAnalyzer.removeExpiredClickedNews()
                }
            }
        }
    }

    private fun showError(error: Error) {
        val resource = when (error) {
            Error.NO_PERMISSION -> R.string.error_no_permission
            Error.NO_INTERNET -> R.string.error_no_internet
            Error.INVALID_CONFIG -> R.string.error_invalid_config
            Error.GET_CONFIG_ERROR -> R.string.error_directory_server
            Error.NO_PROXY_AVAILABLE -> R.string.error_no_proxy_available
            Error.VPN_SERVICE_NOT_EXISTS, Error.CREATE_TUN_FAILED, Error.START_LEAF_FAILED -> R.string.error_vpn_service
        }

        if (resource == NO_RESOURCE) return

        showMaterialAlertDialog {
            setTitle(R.string.error_title)
            setMessage(resource)
            setCancelable(false)
            setPositiveButton(R.string.ok) { dialog, _ -> dialog.dismiss() }
            setNegativeButton(R.string.feedback_page_title) { dialog, _ ->
                findNavController().navigate(R.id.feedbackFragment)
                dialog.dismiss()
            }
        }
    }

    private fun loadConfigAndShowServers() {
        lifecycleScope.launch(IO) {
            val config = root.getConfig() ?: return@launch

            // Also get raw JSON for display
            val rawJson = try {
                Root.getConfig()
            } catch (e: Throwable) {
                "{\"error\": \"${e.message}\"}"
            }

            withContext(Main) {
                binding.staticIndicator.isVisible = config.static
                binding.serverInfoScroll.isVisible = true
                binding.newsList.isVisible = false

                displayServerInfo(config, rawJson)
            }
        }
    }

    private data class ProxyNode(
        val name: String,
        val protocol: String,
        val host: String,
        val port: String,
        val password: String,
        val sni: String = "",
        val ws: Boolean = false,
        val wsPath: String = "",
        val wsHost: String = "",
        val quic: Boolean = false,
        val amux: Boolean = false,
        val ips: List<String> = emptyList()
    )

    private fun parseLeafConfig(customConfig: String): Pair<List<ProxyNode>, Map<String, List<String>>> {
        val nodes = mutableListOf<ProxyNode>()
        val hostMap = mutableMapOf<String, List<String>>()
        var section = ""

        for (line in customConfig.lines()) {
            val trimmed = line.trim()
            if (trimmed.isEmpty() || trimmed.startsWith("#")) continue

            if (trimmed.startsWith("[") && trimmed.endsWith("]")) {
                section = trimmed.substring(1, trimmed.length - 1)
                continue
            }

            when (section) {
                "Host" -> {
                    val eqIdx = trimmed.indexOf('=')
                    if (eqIdx > 0) {
                        val alias = trimmed.substring(0, eqIdx).trim()
                        val ips = trimmed.substring(eqIdx + 1).trim()
                            .split(",").map { it.trim() }.filter { it.isNotEmpty() }
                        hostMap[alias] = ips
                    }
                }
                "Proxy" -> {
                    val eqIdx = trimmed.indexOf('=')
                    if (eqIdx <= 0) continue
                    val name = trimmed.substring(0, eqIdx).trim()
                    if (name == "Direct" || name == "Reject") continue
                    val parts = trimmed.substring(eqIdx + 1).trim()
                        .split(",").map { it.trim() }
                    if (parts.size < 4) continue

                    val protocol = parts[0]
                    val host = parts[1]
                    val port = parts[2]

                    val params = mutableMapOf<String, String>()
                    // 4th element is password=xxx
                    for (i in 3 until parts.size) {
                        val kv = parts[i].split("=", limit = 2)
                        if (kv.size == 2) params[kv[0].trim()] = kv[1].trim()
                    }

                    val resolvedIps = hostMap[host] ?: emptyList()

                    nodes.add(ProxyNode(
                        name = name,
                        protocol = protocol,
                        host = host,
                        port = port,
                        password = params["password"] ?: "",
                        sni = params["sni"] ?: "",
                        ws = params["ws"] == "true",
                        wsPath = params["ws-path"] ?: "",
                        wsHost = params["ws-host"] ?: "",
                        quic = params["quic"] == "true",
                        amux = params["amux"] == "true",
                        ips = resolvedIps
                    ))
                }
            }
        }
        return nodes to hostMap
    }

    private fun buildTrojanUrl(node: ProxyNode, ip: String? = null): String {
        val host = ip ?: node.host
        val port = node.port
        val sb = StringBuilder("trojan://${Uri.encode(node.password)}@$host:$port")
        val params = mutableListOf<String>()
        if (node.sni.isNotEmpty()) params.add("sni=${Uri.encode(node.sni)}")
        if (node.ws) {
            params.add("type=ws")
            if (node.wsPath.isNotEmpty()) params.add("path=${Uri.encode(node.wsPath)}")
            if (node.wsHost.isNotEmpty()) params.add("host=${Uri.encode(node.wsHost)}")
        }
        if (node.quic) params.add("type=quic")
        if (params.isNotEmpty()) sb.append("?${params.joinToString("&")}")
        sb.append("#${Uri.encode(node.name)}")
        return sb.toString()
    }

    private fun copyToClipboard(text: String, label: String = "trojan url") {
        val clipboard = requireContext().getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
        clipboard.setPrimaryClip(ClipData.newPlainText(label, text))
        Toast.makeText(requireContext(), "Copied!", Toast.LENGTH_SHORT).show()
    }

    private fun displayServerInfo(config: Config, rawJson: String) {
        val container = binding.serverCardsContainer
        container.removeAllViews()

        val ctx = requireContext()
        val dp = resources.displayMetrics.density
        val allUrls = mutableListOf<String>()

        // Parse Leaf custom_config if available
        val (leafNodes, hostMap) = if (config.useCustomConfig && config.customConfig.isNotEmpty()) {
            parseLeafConfig(config.customConfig)
        } else {
            emptyList<ProxyNode>() to emptyMap()
        }

        // --- Direct servers from JSON ---
        if (config.servers.isNotEmpty()) {
            binding.serverInfoTitle.text = "Direct Servers (${config.servers.size})"

            for ((index, server) in config.servers.withIndex()) {
                val trojanUrl = "trojan://${Uri.encode(server.password)}@${server.host}:${server.port}" +
                    (if (server.sni.isNotEmpty()) "?sni=${Uri.encode(server.sni)}" +
                        (if (server.ws) "&type=ws&path=${Uri.encode(server.wsPath)}&host=${Uri.encode(server.wsHost)}" else "")
                    else "") +
                    "#direct-${index + 1}"
                allUrls.add(trojanUrl)

                addNodeCard(container, ctx, dp,
                    "#${index + 1} ${server.protocol.uppercase()} (Direct)",
                    Color.parseColor("#1565C0"),
                    listOfNotNull(
                        "Host" to server.host,
                        "Port" to server.port.toString(),
                        "SNI" to server.sni,
                        "Password" to server.password,
                        if (server.ws) "WS" to "${server.wsPath} (${server.wsHost})" else null
                    ),
                    trojanUrl
                )
            }
        }

        // --- Leaf proxy nodes ---
        if (leafNodes.isNotEmpty()) {
            val leafHeader = TextView(ctx).apply {
                text = "Leaf Proxy Nodes (${leafNodes.size})"
                textSize = 20f
                setTextColor(Color.BLACK)
                setTypeface(null, Typeface.BOLD)
                setPadding(0, (20 * dp).toInt(), 0, (12 * dp).toInt())
            }
            container.addView(leafHeader)

            for (node in leafNodes) {
                val trojanUrl = buildTrojanUrl(node)
                allUrls.add(trojanUrl)

                val typeTag = when {
                    node.quic -> "QUIC"
                    node.amux -> "AMUX+WS"
                    node.ws -> "WS"
                    else -> ""
                }

                val headerColor = when {
                    node.quic -> Color.parseColor("#6A1B9A")
                    node.amux -> Color.parseColor("#00838F")
                    else -> Color.parseColor("#1565C0")
                }

                val details = mutableListOf<Pair<String, String>>()
                details.add("Host" to node.host)
                details.add("Port" to node.port)
                if (node.sni.isNotEmpty()) details.add("SNI" to node.sni)
                details.add("Password" to node.password)
                if (node.ws) details.add("WS" to "${node.wsPath} (${node.wsHost})")
                if (node.quic) details.add("QUIC" to "yes")
                if (node.amux) details.add("AMUX" to "yes")
                if (node.ips.isNotEmpty()) {
                    details.add("IPs" to "${node.ips.size} addresses")
                }

                addNodeCard(container, ctx, dp,
                    "${node.name}  ${node.protocol.uppercase()} $typeTag",
                    headerColor, details, trojanUrl
                )

                // If host resolves to IPs, show first 3 IPs as sub-URLs
                if (node.ips.isNotEmpty()) {
                    for (ip in node.ips.take(3)) {
                        val ipUrl = buildTrojanUrl(node, ip)
                        allUrls.add(ipUrl)
                    }
                }
            }
        } else {
            binding.serverInfoTitle.text = "Server Nodes (${config.servers.size})"
        }

        // --- Copy All URLs button ---
        if (allUrls.isNotEmpty()) {
            val copyAllBtn = TextView(ctx).apply {
                text = "COPY ALL URLs (${allUrls.size})"
                textSize = 16f
                setTextColor(Color.WHITE)
                setTypeface(null, Typeface.BOLD)
                gravity = Gravity.CENTER
                setBackgroundColor(Color.parseColor("#1565C0"))
                setPadding((16 * dp).toInt(), (14 * dp).toInt(), (16 * dp).toInt(), (14 * dp).toInt())
                val lp = LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.MATCH_PARENT,
                    LinearLayout.LayoutParams.WRAP_CONTENT
                ).apply {
                    topMargin = (16 * dp).toInt()
                    bottomMargin = (16 * dp).toInt()
                }
                layoutParams = lp
                setOnClickListener {
                    copyToClipboard(allUrls.joinToString("\n"), "all trojan urls")
                }
            }
            container.addView(copyAllBtn)
        }

        // --- Raw JSON (collapsed by default) ---
        val rawLabel = binding.rawConfigLabel
        val rawText = binding.rawConfigText
        val prettyJson = try { JSONObject(rawJson).toString(2) } catch (e: Exception) { rawJson }
        rawText.text = prettyJson
        rawText.visibility = View.GONE
        rawLabel.text = "Raw Config JSON [tap to show]"
        rawLabel.setOnClickListener {
            if (rawText.visibility == View.GONE) {
                rawText.visibility = View.VISIBLE
                rawLabel.text = "Raw Config JSON [tap to hide]"
            } else {
                rawText.visibility = View.GONE
                rawLabel.text = "Raw Config JSON [tap to show]"
            }
        }
    }

    private fun addNodeCard(
        container: LinearLayout,
        ctx: Context,
        dp: Float,
        title: String,
        titleColor: Int,
        details: List<Pair<String, String>>,
        trojanUrl: String
    ) {
        val card = CardView(ctx).apply {
            radius = 12 * dp
            cardElevation = 4 * dp
            setCardBackgroundColor(Color.WHITE)
            layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
            ).apply { bottomMargin = (10 * dp).toInt() }
        }

        val content = LinearLayout(ctx).apply {
            orientation = LinearLayout.VERTICAL
            setPadding((14 * dp).toInt(), (10 * dp).toInt(), (14 * dp).toInt(), (10 * dp).toInt())
        }

        // Header
        content.addView(TextView(ctx).apply {
            text = title
            textSize = 15f
            setTextColor(titleColor)
            setTypeface(null, Typeface.BOLD)
            setPadding(0, 0, 0, (6 * dp).toInt())
        })

        // Detail rows
        for ((label, value) in details) {
            val row = LinearLayout(ctx).apply {
                orientation = LinearLayout.HORIZONTAL
                setPadding(0, (1 * dp).toInt(), 0, (1 * dp).toInt())
            }
            row.addView(TextView(ctx).apply {
                text = "$label:"
                textSize = 12f
                setTextColor(Color.parseColor("#888888"))
                setTypeface(null, Typeface.BOLD)
                minWidth = (70 * dp).toInt()
            })
            row.addView(TextView(ctx).apply {
                text = value
                textSize = 12f
                setTextColor(Color.parseColor("#333333"))
            })
            content.addView(row)
        }

        // Trojan URL (tap to copy)
        content.addView(TextView(ctx).apply {
            text = trojanUrl
            textSize = 10f
            setTextColor(Color.parseColor("#1976D2"))
            setTypeface(null, Typeface.ITALIC)
            setPadding(0, (6 * dp).toInt(), 0, (2 * dp).toInt())
            maxLines = 2
            setOnClickListener { copyToClipboard(trojanUrl) }
        })

        // Copy button
        content.addView(TextView(ctx).apply {
            text = "COPY"
            textSize = 12f
            setTextColor(Color.WHITE)
            setTypeface(null, Typeface.BOLD)
            gravity = Gravity.CENTER
            setBackgroundColor(Color.parseColor("#43A047"))
            setPadding((12 * dp).toInt(), (6 * dp).toInt(), (12 * dp).toInt(), (6 * dp).toInt())
            layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.WRAP_CONTENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
            ).apply { topMargin = (4 * dp).toInt() }
            setOnClickListener { copyToClipboard(trojanUrl) }
        })

        card.addView(content)
        container.addView(card)
    }

    private fun loadConfig() {
        loadConfigAndShowServers()
    }

    private fun onNewsItemClick(item: NewsModel) {
        if (item is NewsModel.HeadlineNews) {
            newsAnalyzer.addClickedNews(item.categories)
        }
        openWebFragment(item.url)
    }

    // rate app
    private fun inAppReviews() {
        if (!installFromGooglePlay(requireContext())) return

        lifecycleScope.launch {
            delay(600)
            val count = dataStore.readConnectedCount()
            if (count in setOf(10, 15, 20)) requireRatingApp(requireActivity())
        }
    }

    private fun openWebFragment(url: String) {
        findNavController().navigate(
            ConnectionFragmentDirections.actionConnectionFragmentToWebFragment(url)
        )
    }

    override fun onCreateMenu(menu: Menu, menuInflater: MenuInflater) {
        menuInflater.inflate(R.menu.fragment_connection, menu)
    }

    override fun onPrepareMenu(menu: Menu) {
        super.onPrepareMenu(menu)

        landingPage = menu[0].apply { isVisible = root.status == Status.CONNECTED }
    }

    override fun onMenuItemSelected(menuItem: MenuItem): Boolean {
        return when (menuItem.itemId) {
            R.id.menu_open_landing_page -> {
                loadConfigAndShowServers()
                true
            }

            else -> false
        }
    }

    override fun onStop() {
        super.onStop()

        lifecycleScope.launch(IO) {
            dataStore.saveHasLandingPageShown(hasLandingPageShown)
        }
    }

    override fun onDestroyView() {
        vpnFlowsJob?.cancel()
        vpnFlowsJob = null

        switch.onDestroyView()

        super.onDestroyView()
    }
}
