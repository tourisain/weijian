package com.tourisain.weijian.presentation.notebook

/** 内置模板目录（Français）。 */
object NoteTemplatesFr {

    val templates: List<NoteTemplates.Template> = listOf(
        // ── Bases ──
        NoteTemplates.Template(
            id = "blank",
            icon = "file",
            name = "Note vierge",
            title = "",
            content = "",
            description = "Partir d\'une page blanche et écrire librement",
            category = "Bases"
        ),

        // ── Travail ──
        NoteTemplates.Template(
            id = "meeting",
            icon = "users",
            name = "Compte rendu de réunion",
            title = "Compte rendu de réunion",
            content = "---\nDate: {{date}}\nHeure: {{time}}\n---\n\n## Sujet\n\n## Participants\n\n## Discussion\n\n- \n\n## Actions à mener\n\n- [ ] \n- [ ] \n\n## Prochaine réunion\n\n",
            description = "Consigner la discussion et les actions",
            category = "Travail"
        ),
        NoteTemplates.Template(
            id = "weekly",
            icon = "calendar",
            name = "Rapport hebdomadaire",
            title = "Rapport hebdomadaire",
            content = "## Réalisé cette semaine\n\n- \n\n## Prévu la semaine prochaine\n\n- \n\n## Points de blocage\n\n- \n\n## Remarques\n\n",
            description = "Bilan et plan de la semaine",
            category = "Travail"
        ),
        NoteTemplates.Template(
            id = "project",
            icon = "kanban",
            name = "Plan de projet",
            title = "Plan de projet",
            content = "---\nStatut: en cours\nDate de début: {{date}}\n---\n\n## Vue d\'ensemble\n\n## Objectifs\n\n- \n\n## Jalons\n\n- [ ] Phase un :\n- [ ] Phase deux :\n- [ ] Phase trois :\n\n## Ressources\n\n- \n\n## Risques et parades\n\n| Risque | Impact | Parade |\n|--------|--------|---------|\n|        |        |         |\n",
            description = "Jalons et gestion des risques",
            category = "Travail"
        ),
        NoteTemplates.Template(
            id = "yearly",
            icon = "star",
            name = "Objectifs annuels",
            title = "Objectifs annuels",
            content = "## Thème de l\'année\n\n## Liste d\'objectifs\n\n### Carrière\n- [ ] \n\n### Apprentissage\n- [ ] \n\n### Santé\n- [ ] \n\n### Finances\n- [ ] \n\n### Relations\n- [ ] \n\n## Bilan trimestriel\n\n| Trimestre | Avancement | Ajustement |\n|------------|-------------|------------|\n| T1         |             |            |\n| T2         |             |            |\n| T3         |             |            |\n| T4         |             |            |\n",
            description = "Objectifs de l\'année et bilan trimestriel",
            category = "Travail"
        ),
        NoteTemplates.Template(
            id = "review",
            icon = "refresh",
            name = "Rétrospective",
            title = "Rétrospective",
            content = "## Rappel des objectifs\n\n### Objectif du cycle\n- \n\n## Bilan des résultats\n\n### Ce qui est acquis\n- \n\n## Analyse\n\n- Ce qui a bien marché :\n- Ce qui est à améliorer :\n\n## Plan d\'action\n\n- [ ] \n",
            description = "Revenir sur l\'objectif et en tirer les leçons",
            category = "Travail"
        ),
        NoteTemplates.Template(
            id = "okr",
            icon = "chart",
            name = "Objectifs OKR",
            title = "Objectifs OKR",
            content = "## O1 : Objectif\n- \n\n### KR1\n- [ ] Résultat clé 1\n\n### KR2\n- [ ] Résultat clé 2\n\n### KR3\n- [ ] Résultat clé 3\n\n## O2 : Objectif\n- \n\n### KR1\n- [ ] Résultat clé 1\n",
            description = "Aligner objectifs et résultats clés",
            category = "Travail"
        ),

        // ── Apprentissage ──
        NoteTemplates.Template(
            id = "reading",
            icon = "book",
            name = "Notes de lecture",
            title = "Notes de lecture",
            content = "## Livre\n\n- Titre :\n- Auteur :\n\n## Points clés\n\n## Extraits\n\n> \n\n## Réflexions\n\n",
            description = "Extraits et réflexions",
            category = "Apprentissage"
        ),
        NoteTemplates.Template(
            id = "study",
            icon = "school",
            name = "Notes d\'étude",
            title = "Notes d\'étude",
            content = "## Sujet\n\n## Concepts clés\n\n- \n\n## Notes détaillées\n\n### \n\n## Questions\n\n- \n\n## Références\n\n- \n",
            description = "Découper un sujet et organiser ses connaissances",
            category = "Apprentissage"
        ),

        // ── Vie ──
        NoteTemplates.Template(
            id = "todo",
            icon = "check",
            name = "Liste de tâches",
            title = "Liste de tâches",
            content = "## Aujourd\'hui\n\n- [ ] \n- [ ] \n- [ ] \n\n## Cette semaine\n\n- [ ] \n- [ ] \n",
            description = "Tâches du jour et objectifs de la semaine",
            category = "Vie"
        ),
        NoteTemplates.Template(
            id = "diary",
            icon = "pen",
            name = "Journal",
            title = "Journal",
            content = "---\nDate: {{date}}\n---\n\n## Aujourd\'hui\n\n### Météo\n\n### Humeur\n\n### Ce qui s\'est passé\n\n\n### Ce que j\'en retiens\n\n",
            description = "Raconter sa journée et ce qu\'elle a appris",
            category = "Vie"
        ),
        NoteTemplates.Template(
            id = "travel",
            icon = "map",
            name = "Projet de voyage",
            title = "Projet de voyage",
            content = "## Destination\n\n## Itinéraire\n\n| Date | Étape | Remarques |\n|------|-------|-----------|\n|      |       |           |\n\n## Budget\n\n- Transport :\n- Hébergement :\n- Repas :\n- Billets :\n\n## Liste à emporter\n\n- [ ] Papiers\n- [ ] Vêtements\n- [ ] Médicaments\n- [ ] Électronique\n",
            description = "Itinéraire, budget et liste de bagages",
            category = "Vie"
        ),
        NoteTemplates.Template(
            id = "recipe",
            icon = "utensils",
            name = "Recette",
            title = "Recette",
            content = "## Plat\n\n## Ingrédients\n\n- \n\n## Assaisonnement\n\n- \n\n## Étapes\n\n1. \n2. \n3. \n\n## Astuce\n\n> \n",
            description = "Ingrédients, étapes et astuces",
            category = "Vie"
        ),
        NoteTemplates.Template(
            id = "idea",
            icon = "pen",
            name = "Éclat d\'idée",
            title = "Éclat d\'idée",
            content = "## D\'où vient l\'idée\n\n## L\'idée\n\n## Pistes à explorer\n- \n\n## Prochaine action\n- [ ] \n",
            description = "Capter une idée avant qu\'elle ne s\'efface",
            category = "Général"
        ),

    )
}
