package com.example.myadkapp

import com.google.adk.kt.agents.LlmAgent
import com.google.adk.kt.agents.Instruction
import com.google.adk.kt.models.mlkit.GenaiPrompt
import com.google.adk.kt.annotations.Tool
import com.google.adk.kt.annotations.Param
import com.google.mlkit.genai.prompt.Generation
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Suppress("unused")
class TimeTool {
    @Tool(description = "Returns the current system time")
    fun getCurrentTime(): String {
        val sdf = SimpleDateFormat("HH:mm:ss", Locale.getDefault())
        return "The current time is ${sdf.format(Date())}"
    }
}

@Suppress("unused")
class WeatherTool {
    @Tool(description = "Returns the current weather for a specified location")
    fun getWeather(
        @Param(description = "The city or location to get the weather for") location: String
    ): String {
        val weatherList = listOf("Sunny", "Cloudy", "Rainy", "Windy")
        val randomWeather = weatherList.random()
        return "The weather in $location is currently $randomWeather with a temperature of 22°C."
    }
}

class AgentManager {
    
    private val mlKitModel = Generation.getClient()

    private val onDeviceModel = GenaiPrompt.create(
        generativeModel = mlKitModel,
        name = "on-device-nano"
    )

    private val timeAgent = LlmAgent(
        name = "time_agent",
        description = "Expert in providing current time information.",
        model = onDeviceModel,
        instruction = Instruction("Provide accurate time information using the provided tool."),
        tools = TimeTool().generatedTools()
    )

    private val weatherAgent = LlmAgent(
        name = "weather_agent",
        description = "Expert in providing weather forecasts and current conditions.",
        model = onDeviceModel,
        instruction = Instruction("Provide weather information for the requested location using the provided tool."),
        tools = WeatherTool().generatedTools()
    )

    val orchestrator = LlmAgent(
        name = "main_orchestrator",
        description = "Main entry point that delegates time and weather requests to specialized agents.",
        model = onDeviceModel,
        instruction = Instruction("You are a helpful assistant. Delegate time requests to 'time_agent' and weather requests to 'weather_agent'."),
        subAgents = listOf(timeAgent, weatherAgent)
    )
}
