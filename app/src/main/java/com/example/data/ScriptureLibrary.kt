package com.example.data

data class ScriptureItem(
    val reference: String,
    val text: String,
    val reflectionPrompt: String,
)

object ScriptureLibrary {
    val verses: List<ScriptureItem> = listOf(
        ScriptureItem(
            reference = "Proverbs 3:5–6",
            text = "“Trust in the LORD with all thine heart; and lean not unto thine own understanding. In all thy ways acknowledge him, and he shall direct thy paths.”",
            reflectionPrompt = "A reminder to trust God through every season.",
        ),
        ScriptureItem(
            reference = "Proverbs 31:25",
            text = "“Strength and honour are her clothing; and she shall rejoice in time to come.”",
            reflectionPrompt = "Walk boldly in dignity, peace, and quiet confidence today.",
        ),
        ScriptureItem(
            reference = "Psalm 46:5",
            text = "“God is in the midst of her; she shall not be moved: God shall help her, and that right early.”",
            reflectionPrompt = "Even in busy moments, His steadying presence stays near.",
        ),
        ScriptureItem(
            reference = "Lamentations 3:22–23",
            text = "“It is of the LORD's mercies that we are not consumed, because his compassions fail not. They are new every morning: great is thy faithfulness.”",
            reflectionPrompt = "Today is a gentle fresh start wrapped in grace.",
        ),
        ScriptureItem(
            reference = "Philippians 4:6–7",
            text = "“Be careful for nothing; but in every thing by prayer and supplication with thanksgiving let your requests be made known unto God. And the peace of God, which passeth all understanding, shall keep your hearts and minds through Christ Jesus.”",
            reflectionPrompt = "Trade worry for gratitude and breathe in His peace.",
        ),
        ScriptureItem(
            reference = "Isaiah 40:31",
            text = "“But they that wait upon the LORD shall renew their strength; they shall mount up with wings as eagles; they shall run, and not be weary; and they shall walk, and not faint.”",
            reflectionPrompt = "Rest is not falling behind—it is how strength is renewed.",
        ),
        ScriptureItem(
            reference = "Song of Solomon 4:7",
            text = "“Thou art all fair, my love; there is no spot in thee.”",
            reflectionPrompt = "Receive yourself with the kindness and grace God offers you.",
        ),
    )
}
