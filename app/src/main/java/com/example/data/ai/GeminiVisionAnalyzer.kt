package com.example.data.ai

import android.graphics.Bitmap
import android.util.Log
import com.example.data.model.AiAnalysisResult
import com.example.data.model.CategoryHint
import com.example.data.model.ScanMode
import com.example.data.model.UpcycleProject
import com.google.firebase.Firebase
import com.google.firebase.ai.GenerativeModel
import com.google.firebase.ai.ai
import com.google.firebase.ai.type.QuotaExceededException
import com.google.firebase.ai.type.RequestTimeoutException
import com.google.firebase.ai.type.Schema
import com.google.firebase.ai.type.ServerException
import com.google.firebase.ai.type.ThinkingLevel
import com.google.firebase.ai.type.content
import com.google.firebase.ai.type.generationConfig
import com.google.firebase.ai.type.thinkingConfig
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.withTimeout
import org.json.JSONObject
import kotlin.math.max
import kotlin.math.roundToInt

private const val TAG = "GeminiVisionAnalyzer"
private const val PRIMARY_TIMEOUT_MS = 25_000L
private const val FALLBACK_TIMEOUT_MS = 35_000L
private const val MAX_IMAGE_DIMENSION = 1024

private val TRANSIENT_HTTP_STATUS_REGEX = Regex("\\b(?:429|503|504)\\b")
private val NON_TRANSIENT_HTTP_STATUS_REGEX = Regex("\\b(?:400|401|403)\\b")
private val TRANSIENT_SERVER_ERROR_PHRASES = listOf(
    "unavailable",
    "overloaded",
    "high demand",
    "resource exhausted",
    "resource_exhausted",
    "quota",
    "rate limit",
    "too many requests",
    "deadline exceeded"
)

class GeminiVisionAnalyzer {

    private val upcycleProjectSchema = Schema.obj(
        properties = mapOf(
            "title" to Schema.string(description = "Short, practical DIY upcycle project title"),
            "difficulty" to Schema.enumeration(
                values = listOf("Easy", "Medium", "Advanced"),
                description = "Skill difficulty level"
            ),
            "timeMinutes" to Schema.integer(description = "Estimated completion time in minutes"),
            "toolsNeeded" to Schema.array(
                items = Schema.string(),
                description = "2 to 5 common tools needed"
            ),
            "steps" to Schema.array(
                items = Schema.string(),
                description = "4 to 5 concise, actionable step-by-step instructions"
            )
        )
    )

    private val analysisSchema = Schema.obj(
        properties = mapOf(
            "itemName" to Schema.string(
                description = "Specific detected item name, e.g. Denim Jeans, HDPE Plastic Bottle, Broken Arduino/Motor Module, Acrylic Offcuts"
            ),
            "materialCategory" to Schema.string(
                description = "Specific material classification, e.g. Heavy Cotton Denim, Plastic #2 HDPE, E-Waste, PMMA Acrylic"
            ),
            "primaryDomain" to Schema.enumeration(
                values = listOf("TEXTILES", "PLASTIC_GLASS", "EWASTE", "INDUSTRIAL_SCRAP"),
                description = "Primary routing domain for partner filtering"
            ),
            "condition" to Schema.enumeration(
                values = listOf(
                    "Good / Wearable",
                    "Minor Damage / Repairable",
                    "Damaged / Scrap",
                    "Hazardous - Dispose Safely"
                ),
                description = "Assessed physical condition of the item"
            ),
            "estimatedWeightKg" to Schema.double(
                description = "Realistic estimated weight in kilograms (e.g. 0.65 for jeans, 0.35 for a small module)"
            ),
            "estimatedScrapValuePerKgInr" to Schema.integer(
                description = "Realistic Bengaluru scrap recycler rate in INR per kg (0 if not scrap-salable, e.g. 25 for HDPE, 120 for PCB/copper, 45 for PMMA acrylic)"
            ),
            "hazardWarning" to Schema.boolean(
                description = "True if batteries, lithium cells, sharp shattered edges, chemical residues, or unsafe e-waste hazards are visible"
            ),
            "hazardNote" to Schema.string(
                description = "Concise safety guidance if hazardWarning is true, otherwise empty string"
            ),
            "upcycleProjects" to Schema.array(
                items = upcycleProjectSchema,
                description = "Exactly 3 tailored DIY upcycle projects specifically designed for this material"
            )
        )
    )

    private val systemPrompt = content {
        text(
            """
            You are Upcycle's eco-industrial circular economy vision engine operating in Bengaluru, India.
            Inspect the provided photo carefully and classify the exact household, textile, e-waste, or workshop material.
            Be strictly safety-first: if you see ANY battery/lithium cell, exposed broken PCB/capacitors, chemical containers, broken glass, or sharp metallic/industrial hazards, set hazardWarning=true, condition="Hazardous - Dispose Safely", and give a clear hazardNote explaining safe handling and authorized disposal.
            Always return exactly 3 creative, practical, material-specific DIY upcycleProjects with 4-5 clear steps each.
            Estimate realistic weight in kg and Bengaluru dry-waste/scrap rates in INR per kg.
            """.trimIndent()
        )
    }

    private fun buildGenerationConfig(level: ThinkingLevel) = generationConfig {
        responseMimeType = "application/json"
        responseSchema = analysisSchema
        maxOutputTokens = 4096
        thinkingConfig = thinkingConfig {
            thinkingLevel = level
        }
    }

    private val primaryModel: GenerativeModel by lazy {
        Firebase.ai.generativeModel(
            modelName = "gemini-4-hydrogen",
            generationConfig = buildGenerationConfig(ThinkingLevel.LOW),
            systemInstruction = systemPrompt
        )
    }

    private val fallbackModel: GenerativeModel by lazy {
        Firebase.ai.generativeModel(
            modelName = "gemini-3.5-flash-lite",
            generationConfig = buildGenerationConfig(ThinkingLevel.MINIMAL),
            systemInstruction = systemPrompt
        )
    }

    private fun isTransientAiFailure(e: Exception): Boolean {
        if (e is RequestTimeoutException || e is QuotaExceededException) {
            return true
        }
        if (e is ServerException) {
            val message = e.message.orEmpty().lowercase()
            if ("app check" in message || NON_TRANSIENT_HTTP_STATUS_REGEX.containsMatchIn(message)) {
                return false
            }
            return TRANSIENT_HTTP_STATUS_REGEX.containsMatchIn(message) ||
                TRANSIENT_SERVER_ERROR_PHRASES.any { phrase -> phrase in message }
        }
        return false
    }

    private suspend fun <T> runWithFallback(
        block: suspend (GenerativeModel) -> T
    ): T {
        try {
            return withTimeout(PRIMARY_TIMEOUT_MS) { block(primaryModel) }
        } catch (e: TimeoutCancellationException) {
            currentCoroutineContext().ensureActive()
            Log.w(TAG, "Primary model timed out after ${PRIMARY_TIMEOUT_MS}ms; falling back", e)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            if (!isTransientAiFailure(e)) {
                throw e
            }
            Log.w(TAG, "Primary model hit transient failure; falling back", e)
        }
        return withTimeout(FALLBACK_TIMEOUT_MS) { block(fallbackModel) }
    }

    private fun downscaleBitmap(source: Bitmap): Bitmap {
        val maxSide = max(source.width, source.height)
        if (maxSide <= MAX_IMAGE_DIMENSION) return source
        val ratio = MAX_IMAGE_DIMENSION.toFloat() / maxSide.toFloat()
        val targetW = (source.width * ratio).roundToInt().coerceAtLeast(1)
        val targetH = (source.height * ratio).roundToInt().coerceAtLeast(1)
        return Bitmap.createScaledBitmap(source, targetW, targetH, true)
    }

    suspend fun analyzeItem(
        bitmap: Bitmap,
        categoryHint: CategoryHint,
        scanMode: ScanMode,
        bulkWeightKg: Double?,
        bulkQuantityLabel: String
    ): AiAnalysisResult {
        val preparedBitmap = downscaleBitmap(bitmap)
        val hintLine = if (categoryHint == CategoryHint.AUTO) {
            "Category hint: Auto-detect from image."
        } else {
            "Category hint from user: ${categoryHint.label} (${categoryHint.domainCode})."
        }
        val modeLine = if (scanMode == ScanMode.B2B_BULK) {
            "Mode: B2B / Bulk Workshop Scrap. Reported batch weight: ${bulkWeightKg ?: "estimate"} kg. Quantity: ${bulkQuantityLabel.ifBlank { "bulk batch" }}."
        } else {
            "Mode: Consumer Single Item."
        }

        val prompt = content {
            image(preparedBitmap)
            text(
                "Analyze this item for Upcycle routing. $hintLine $modeLine Return strict JSON matching the schema."
            )
        }

        val rawJson = runWithFallback { model ->
            val buffer = StringBuilder()
            model.generateContentStream(prompt).collect { chunk ->
                val delta = chunk.text
                if (!delta.isNullOrEmpty()) {
                    buffer.append(delta)
                }
            }
            buffer.toString()
        }

        if (rawJson.isBlank()) {
            throw IllegalStateException("Gemini returned an empty classification response.")
        }

        return parseAnalysisJson(
            rawJson = rawJson,
            scanMode = scanMode,
            bulkWeightKg = bulkWeightKg,
            bulkQuantityLabel = bulkQuantityLabel
        )
    }

    private fun parseAnalysisJson(
        rawJson: String,
        scanMode: ScanMode,
        bulkWeightKg: Double?,
        bulkQuantityLabel: String
    ): AiAnalysisResult {
        val json = JSONObject(rawJson)
        val itemName = json.optString("itemName", "Unidentified Item").ifBlank { "Unidentified Item" }
        val materialCategory = json.optString("materialCategory", "Mixed Material")
        val primaryDomain = json.optString("primaryDomain", "PLASTIC_GLASS")
        val condition = json.optString("condition", "Minor Damage / Repairable")
        val aiWeight = json.optDouble("estimatedWeightKg", 0.5).coerceIn(0.05, 5000.0)
        val effectiveWeight = if (scanMode == ScanMode.B2B_BULK && bulkWeightKg != null && bulkWeightKg > 0.0) {
            bulkWeightKg
        } else {
            aiWeight
        }
        val scrapRate = json.optInt("estimatedScrapValuePerKgInr", 20).coerceAtLeast(0)
        val hazardWarning = json.optBoolean("hazardWarning", false) ||
            condition.contains("Hazardous", ignoreCase = true)
        val hazardNote = json.optString("hazardNote", "").ifBlank {
            if (hazardWarning) {
                "Potential battery, sharp edge, or e-waste hazard detected. Do not attempt DIY cutting; route to an authorized recycler."
            } else {
                ""
            }
        }

        val projectsArray = json.optJSONArray("upcycleProjects")
        val projects = mutableListOf<UpcycleProject>()
        if (projectsArray != null) {
            for (i in 0 until projectsArray.length()) {
                val p = projectsArray.optJSONObject(i) ?: continue
                val toolsJson = p.optJSONArray("toolsNeeded")
                val tools = mutableListOf<String>()
                if (toolsJson != null) {
                    for (j in 0 until toolsJson.length()) {
                        val tool = toolsJson.optString(j)
                        if (tool.isNotBlank()) tools.add(tool)
                    }
                }
                val stepsJson = p.optJSONArray("steps")
                val steps = mutableListOf<String>()
                if (stepsJson != null) {
                    for (k in 0 until stepsJson.length()) {
                        val step = stepsJson.optString(k)
                        if (step.isNotBlank()) steps.add(step)
                    }
                }
                projects.add(
                    UpcycleProject(
                        title = p.optString("title", "Creative Material Reuse ${i + 1}"),
                        difficulty = p.optString("difficulty", "Easy"),
                        timeMinutes = p.optInt("timeMinutes", 30).coerceIn(5, 360),
                        toolsNeeded = tools,
                        steps = steps
                    )
                )
            }
        }

        return AiAnalysisResult(
            itemName = itemName,
            materialCategory = materialCategory,
            primaryDomain = primaryDomain,
            condition = condition,
            estimatedWeightKg = effectiveWeight,
            estimatedScrapValuePerKgInr = scrapRate,
            hazardWarning = hazardWarning,
            hazardNote = hazardNote,
            upcycleProjects = projects.take(3),
            scanMode = scanMode,
            bulkQuantityLabel = bulkQuantityLabel
        )
    }
}
