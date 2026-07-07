# Chapter 16: Prompt Engineering System

## Purpose & Theory
Large Language Models require precise, structured instructions to output expected formats. If the prompt is too vague, the model might respond with chatty commentary (e.g. *"Here is your corrected text: ..."*) instead of just the output value.

Dana uses **System Prompts** to structure the model's output into a clean, parseable JSON format containing only suggestions.

---

## Dynamic Tone Prompt Mappings
The prompt structures are defined in [GeminiPromptBuilder.kt](file:///run/media/brijesh/D/kotlin_projects/Dana/app/src/main/java/com/bm/dana/feature/ai/prompt/GeminiPromptBuilder.kt):

```kotlin
fun buildSuggestionPrompt(originalText: String, tone: SuggestionMode): String {
    val toneInstructions = when (tone) {
        SuggestionMode.GRAMMAR -> "Fix any spelling, punctuation, and grammatical mistakes in the input text."
        SuggestionMode.PROFESSIONAL -> "Rewrite the input text to sound formal, polite, clear, and business-ready."
        SuggestionMode.CASUAL -> "Rewrite the input text to sound warm, conversational, friendly, and natural."
        SuggestionMode.ACADEMIC -> "Rewrite the input text to sound objective, precise, structured, and formal."
    }

    return """
        You are a text editing assistant.
        $toneInstructions
        
        Output format: Return ONLY a raw JSON array of strings containing up to 3 text options.
        Do not include markdown tags, explanation text, or backticks.
        
        Input text: "$originalText"
    """.trimIndent()
}
```

---

## Rationale for Output Structuring
Requesting a JSON array directly allows Dana to parse the output into a list of strings (`List<String>`) that can be mapped to the suggestions selection toolbar, bypassing arbitrary text parsing.\n