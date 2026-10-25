package com.jarvis.assistant.ui.main

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Bundle
import android.webkit.WebView
import android.webkit.WebViewClient
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import com.jarvis.assistant.databinding.ActivityMainBinding
import com.jarvis.assistant.ui.settings.SettingsActivity
import com.google.android.material.bottomsheet.BottomSheetDialog
import com.jarvis.assistant.databinding.BottomSheetChatHistoryBinding
import com.jarvis.assistant.databinding.ItemChatMessageBinding
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class MainActivity : AppCompatActivity() {
    private lateinit var binding: ActivityMainBinding
    private val vm: MainViewModel by viewModels()
    private val micPermission = registerForActivityResult(ActivityResultContracts.RequestPermission()) { granted ->
        if (granted) vm.start() else Toast.makeText(this, "Microphone access is required for live voice.", Toast.LENGTH_LONG).show()
    }
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater); setContentView(binding.root)
        binding.orbWeb.settings.javaScriptEnabled = true
        binding.orbWeb.settings.allowFileAccess = true
        binding.orbWeb.settings.allowContentAccess = false
        binding.orbWeb.webViewClient = object : WebViewClient() {
            override fun shouldOverrideUrlLoading(view: WebView?, url: String?) = url != "file:///android_asset/orb/index.html"
        }
        binding.orbWeb.setBackgroundColor(android.graphics.Color.TRANSPARENT)
        binding.orbWeb.loadUrl("file:///android_asset/orb/index.html")
        binding.settingsButton.setOnClickListener { startActivity(Intent(this, SettingsActivity::class.java)) }
        binding.powerButton.setOnClickListener {
            when(vm.uiState.value.state) {
                com.jarvis.assistant.data.model.AssistantState.IDLE, com.jarvis.assistant.data.model.AssistantState.ERROR -> {
                    if (ContextCompat.checkSelfPermission(this, Manifest.permission.RECORD_AUDIO) == PackageManager.PERMISSION_GRANTED) vm.start()
                    else micPermission.launch(Manifest.permission.RECORD_AUDIO)
                }
                else -> vm.stop()
            }
        }
        binding.muteButton.setOnClickListener { vm.toggleMute() }
        binding.historyButton.setOnClickListener { showHistory() }
        lifecycleScope.launch {
            repeatOnLifecycle(Lifecycle.State.STARTED) {
                vm.uiState.collect { s ->
                    binding.stateLabel.text = s.state.name
                    binding.statusText.text = s.message.uppercase(Locale.ROOT)
                    binding.powerButton.text = if (s.state == com.jarvis.assistant.data.model.AssistantState.IDLE || s.state == com.jarvis.assistant.data.model.AssistantState.ERROR) "POWER ON" else "POWER OFF"
                    binding.muteButton.text = if (s.muted) "MUTED" else "MIC"
                    binding.muteButton.contentDescription = if (s.muted) "Unmute microphone" else "Mute microphone"
                    binding.orbWeb.evaluateJavascript("setOrbState('${s.state.name}')", null)
                }
            }
        }
        lifecycleScope.launch {
            while (true) {
                binding.clock.text = SimpleDateFormat("HH:mm:ss", Locale.getDefault()).format(Date())
                kotlinx.coroutines.delay(1000)
            }
        }
    }
    private fun showHistory() {
        val sheet = BottomSheetDialog(this)
        val b = BottomSheetChatHistoryBinding.inflate(layoutInflater)
        b.messagesList.layoutManager = LinearLayoutManager(this)
        val items = vm.transcriptHistory()
        b.messagesList.adapter = object : RecyclerView.Adapter<HistoryHolder>() {
            override fun getItemCount() = items.size
            override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): HistoryHolder {
                val row = ItemChatMessageBinding.inflate(LayoutInflater.from(parent.context), parent, false)
                return HistoryHolder(row)
            }
            override fun onBindViewHolder(holder: HistoryHolder, position: Int) {
                val m = items[position]
                holder.b.roleText.text = m.role
                holder.b.messageText.text = m.text
                holder.b.timeText.text = SimpleDateFormat("HH:mm:ss", Locale.getDefault()).format(Date(m.timestamp))
            }
        }
        b.emptyText.visibility = if (items.isEmpty()) View.VISIBLE else View.GONE
        b.clearButton.setOnClickListener {
            androidx.appcompat.app.AlertDialog.Builder(this).setTitle("Clear history?")
                .setMessage("This permanently deletes saved transcripts on this device.")
                .setNegativeButton("Cancel", null).setPositiveButton("Clear") { _, _ ->
                    vm.clearHistory(); sheet.dismiss(); Toast.makeText(this, "History cleared", Toast.LENGTH_SHORT).show()
                }.show()
        }
        sheet.setContentView(b.root); sheet.show()
    }
    private class HistoryHolder(val b: ItemChatMessageBinding) : RecyclerView.ViewHolder(b.root)
}
