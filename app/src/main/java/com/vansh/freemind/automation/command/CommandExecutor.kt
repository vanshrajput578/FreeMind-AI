package com.vansh.freemind.automation.command

import android.util.Log
import com.vansh.freemind.automation.phone.PhoneControlManager
import com.vansh.freemind.automation.whatsapp.WhatsAppAssistant
import com.vansh.freemind.automation.youtube.YouTubeAutomationManager
import com.vansh.freemind.data.memory.MemoryManager
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

class CommandExecutor(
    private val phoneManager: PhoneControlManager,
    private val youtubeManager: YouTubeAutomationManager,
    private val whatsappAssistant: WhatsAppAssistant,
    private val memoryManager: MemoryManager
) {
    companion object {
        private const val TAG = "CommandExecutor"
    }

    suspend fun execute(command: FreeMindCommand): String = withContext(Dispatchers.Main) {
        Log.i(TAG, "Executing command: $command")
        when (command) {
            // YouTube
            is FreeMindCommand.PlayYouTube -> {
                val resolvedSong = memoryManager.resolveSongQuery(command.query)
                memoryManager.trackSongPlay(resolvedSong)
                youtubeManager.playVideo(resolvedSong)
            }
            is FreeMindCommand.SearchYouTube -> youtubeManager.searchYouTube(command.query)
            is FreeMindCommand.PauseMedia -> youtubeManager.pausePlayback()
            is FreeMindCommand.ResumeMedia -> youtubeManager.resumePlayback()
            is FreeMindCommand.NextMedia -> youtubeManager.nextMedia()
            is FreeMindCommand.PreviousMedia -> youtubeManager.previousMedia()
            is FreeMindCommand.SubscribeChannel -> youtubeManager.subscribeToChannel()
            is FreeMindCommand.ToggleFullscreen -> youtubeManager.toggleFullscreen()

            // Phone Controls
            is FreeMindCommand.Flash -> phoneManager.setFlashlight(command.enabled)
            is FreeMindCommand.Brightness -> {
                if (command.isRelative) {
                    phoneManager.adjustBrightness(command.delta > 0)
                } else {
                    phoneManager.setBrightnessPercent(command.level)
                }
            }
            is FreeMindCommand.Volume -> {
                if (command.isRelative) {
                    phoneManager.adjustVolume(command.delta > 0)
                } else {
                    phoneManager.setVolumePercent(command.level)
                }
            }
            is FreeMindCommand.OpenApp -> phoneManager.openApp(command.packageName)
            is FreeMindCommand.OpenWebUrls -> phoneManager.openMultipleUrls(command.urls)
            is FreeMindCommand.PhoneCall -> phoneManager.makePhoneCall(command.contactOrNumber)
            is FreeMindCommand.SearchWeb -> phoneManager.searchWeb(command.query)

            // WhatsApp
            is FreeMindCommand.WhatsAppMessage -> whatsappAssistant.sendMessageDirectly(command.contact, command.message)
            is FreeMindCommand.WhatsAppCall -> whatsappAssistant.makeCall(command.contact, command.video)
            is FreeMindCommand.WhatsAppDeleteMessage -> whatsappAssistant.deleteLastMessage(command.contact, command.forEveryone)
            is FreeMindCommand.ConfirmAction -> {
                if (command.confirmed) {
                    whatsappAssistant.confirmAndSend()
                } else {
                    whatsappAssistant.cancelDraft()
                }
            }
            is FreeMindCommand.DisambiguationChoice -> whatsappAssistant.handleDisambiguationChoice(command.choice)

            // Memory
            is FreeMindCommand.Remember -> memoryManager.rememberFact(command.text)
            is FreeMindCommand.Forget -> memoryManager.forgetFact(command.query)
            is FreeMindCommand.WhatDoYouRemember -> memoryManager.getWhatDoYouRemember()
            is FreeMindCommand.RecallBirthday -> memoryManager.getBirthdayResponse()
            is FreeMindCommand.RecallFavoriteSong -> memoryManager.getFavoriteSongResponse()
            is FreeMindCommand.RecallRoutine -> memoryManager.getRoutineResponse()
            is FreeMindCommand.GoToBackground -> "Going to background."
        }
    }
}
