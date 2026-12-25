package com.tourisain.weijian.presentation.notebook

/** 内置模板目录（English）。 */
object NoteTemplatesEn {

    val templates: List<NoteTemplates.Template> = listOf(
        // ── Basics ──
        NoteTemplates.Template(
            id = "blank",
            icon = "file",
            name = "Blank note",
            title = "",
            content = "",
            description = "Start from an empty page and write freely",
            category = "Basics"
        ),

        // ── Work ──
        NoteTemplates.Template(
            id = "meeting",
            icon = "users",
            name = "Meeting notes",
            title = "Meeting notes",
            content = "---\nDate: {{date}}\nTime: {{time}}\n---\n\n## Topic\n\n## Attendees\n\n## Discussion\n\n- \n\n## Action items\n\n- [ ] \n- [ ] \n\n## Next meeting\n\n",
            description = "Capture the discussion and the action items",
            category = "Work"
        ),
        NoteTemplates.Template(
            id = "weekly",
            icon = "calendar",
            name = "Weekly report",
            title = "Weekly report",
            content = "## Done this week\n\n- \n\n## Plan for next week\n\n- \n\n## Blockers\n\n- \n\n## Notes\n\n",
            description = "Weekly summary and plan",
            category = "Work"
        ),
        NoteTemplates.Template(
            id = "project",
            icon = "kanban",
            name = "Project plan",
            title = "Project plan",
            content = "---\nStatus: in progress\nStart date: {{date}}\n---\n\n## Overview\n\n## Goals\n\n- \n\n## Milestones\n\n- [ ] Phase one:\n- [ ] Phase two:\n- [ ] Phase three:\n\n## Resources\n\n- \n\n## Risks and mitigations\n\n| Risk | Impact | Mitigation |\n|------|--------|------------|\n|      |        |            |\n",
            description = "Milestones and risk planning",
            category = "Work"
        ),
        NoteTemplates.Template(
            id = "yearly",
            icon = "star",
            name = "Yearly goals",
            title = "Yearly goals",
            content = "## Theme of the year\n\n## Goal list\n\n### Career\n- [ ] \n\n### Learning\n- [ ] \n\n### Health\n- [ ] \n\n### Money\n- [ ] \n\n### Relationships\n- [ ] \n\n## Quarterly review\n\n| Quarter | Progress | Adjustment |\n|--------|----------|------------|\n| Q1     |          |            |\n| Q2     |          |            |\n| Q3     |          |            |\n| Q4     |          |            |\n",
            description = "Yearly goals and quarterly review",
            category = "Work"
        ),
        NoteTemplates.Template(
            id = "review",
            icon = "refresh",
            name = "Retrospective",
            title = "Retrospective",
            content = "## Goal review\n\n### Goal of this cycle\n- \n\n## Results\n\n### What landed\n- \n\n## Why\n\n- What went well:\n- What to improve:\n\n## Next steps\n\n- [ ] \n",
            description = "Review goals and learn from them",
            category = "Work"
        ),
        NoteTemplates.Template(
            id = "okr",
            icon = "chart",
            name = "OKR",
            title = "OKR",
            content = "## O1: Objective\n- \n\n### KR1\n- [ ] Key result 1\n\n### KR2\n- [ ] Key result 2\n\n### KR3\n- [ ] Key result 3\n\n## O2: Objective\n- \n\n### KR1\n- [ ] Key result 1\n",
            description = "Align objectives and key results",
            category = "Work"
        ),

        // ── Learning ──
        NoteTemplates.Template(
            id = "reading",
            icon = "book",
            name = "Reading notes",
            title = "Reading notes",
            content = "## Book\n\n- Title:\n- Author:\n\n## Key points\n\n## Excerpts\n\n> \n\n## Thoughts\n\n",
            description = "Excerpts and your thoughts",
            category = "Learning"
        ),
        NoteTemplates.Template(
            id = "study",
            icon = "school",
            name = "Study notes",
            title = "Study notes",
            content = "## Topic\n\n## Key concepts\n\n- \n\n## Detailed notes\n\n### \n\n## Open questions\n\n- \n\n## References\n\n- \n",
            description = "Work through a topic and organise what you learn",
            category = "Learning"
        ),

        // ── Life ──
        NoteTemplates.Template(
            id = "todo",
            icon = "check",
            name = "To-do list",
            title = "To-do list",
            content = "## Today\n\n- [ ] \n- [ ] \n- [ ] \n\n## This week\n\n- [ ] \n- [ ] \n",
            description = "Daily tasks and weekly goals",
            category = "Life"
        ),
        NoteTemplates.Template(
            id = "diary",
            icon = "pen",
            name = "Diary",
            title = "Diary",
            content = "---\nDate: {{date}}\n---\n\n## Today\n\n### Weather\n\n### Mood\n\n### What happened\n\n\n### Takeaway\n\n",
            description = "Record the day and what it taught you",
            category = "Life"
        ),
        NoteTemplates.Template(
            id = "travel",
            icon = "map",
            name = "Travel plan",
            title = "Travel plan",
            content = "## Destination\n\n## Itinerary\n\n| Date | Plan | Notes |\n|------|------|-------|\n|      |      |       |\n\n## Budget\n\n- Transport:\n- Stay:\n- Food:\n- Tickets:\n\n## Packing list\n\n- [ ] Documents\n- [ ] Clothes\n- [ ] Medicine\n- [ ] Electronics\n",
            description = "Itinerary, budget and packing list",
            category = "Life"
        ),
        NoteTemplates.Template(
            id = "recipe",
            icon = "utensils",
            name = "Recipe",
            title = "Recipe",
            content = "## Dish\n\n## Ingredients\n\n- \n\n## Seasoning\n\n- \n\n## Steps\n\n1. \n2. \n3. \n\n## Tips\n\n> \n",
            description = "Ingredients, steps and tips",
            category = "Life"
        ),
        NoteTemplates.Template(
            id = "idea",
            icon = "pen",
            name = "Idea jot",
            title = "Idea jot",
            content = "## Where it came from\n\n## The idea\n\n## Where it could go\n- \n\n## Next action\n- [ ] \n",
            description = "Catch a thought before it fades",
            category = "General"
        ),

    )
}
