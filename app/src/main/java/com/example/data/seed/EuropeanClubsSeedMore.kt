package com.example.data.seed

import com.example.data.model.ClubEntity
import com.example.data.model.PlayerEntity
import com.example.data.model.Position.*
import com.example.data.model.TacticalStyle.*

object EuropeanClubsSeedMore {

    // 10 more clubs to fill the 36-club UCL (21 + 10 + 5 English = 36!)
    // plus 10 clubs in Europa League (10 + 3 English = 13 -> add 5 more = 18 clubs)
    // and 11 clubs in Conference League (11 + 1 English = 12 clubs, or 15 + 1 = 16 clubs!)
    val clubs: List<ClubEntity> = listOf(
        // Remaining 10 UCL clubs (total UCL = 36)
        club("slavia_prague", "Slavia Prague", "SLA", "Czechia", "EUROPE", 78, 77, 76, 76, HIGH_PRESS, "#DC2626", inUCL = true),
        club("stuttgart", "VfB Stuttgart", "VFB", "Germany", "EUROPE", 82, 81, 80, 79, HIGH_PRESS, "#E2E8F0", inUCL = true),
        club("como", "Como", "COM", "Italy", "EUROPE", 78, 77, 78, 76, POSSESSION, "#2563EB", inUCL = true),
        club("lens", "RC Lens", "LEN", "France", "EUROPE", 79, 78, 78, 79, HIGH_PRESS, "#EAB308", inUCL = true),
        club("bodo_glimt", "Bodø/Glimt", "BOD", "Norway", "EUROPE", 78, 79, 77, 75, HIGH_PRESS, "#FACC15", inUCL = true),
        club("aek_athens", "AEK Athens", "AEK", "Greece", "EUROPE", 77, 76, 75, 75, HIGH_PRESS, "#EAB308", inUCL = true),
        club("lask", "LASK", "LSK", "Austria", "EUROPE", 75, 74, 74, 73, HIGH_PRESS, "#CBD5E1", inUCL = true),
        club("slovan_bratislava", "Slovan Bratislava", "SLO", "Slovakia", "EUROPE", 74, 74, 72, 72, BALANCED, "#38BDF8", inUCL = true),
        club("athletic_club", "Athletic Club", "ATH", "Spain", "EUROPE", 83, 82, 81, 82, HIGH_PRESS, "#DC2626", inUCL = true),
        club("bayer_leverkusen", "Bayer Leverkusen", "LEV", "Germany", "EUROPE", 85, 84, 83, 82, POSSESSION, "#DC2626", inUCL = true),

        // UEL clubs (13 European + 3 English [Bournemouth, Crystal Palace, Sunderland] = 16 clubs!)
        club("ac_milan", "AC Milan", "MIL", "Italy", "EUROPE", 86, 85, 84, 83, BALANCED, "#DC2626", inUEL = true),
        club("juventus", "Juventus", "JUV", "Italy", "EUROPE", 86, 84, 83, 85, COUNTER, "#E2E8F0", inUEL = true),
        club("benfica", "SL Benfica", "SLB", "Portugal", "EUROPE", 83, 82, 81, 80, POSSESSION, "#DC2626", inUEL = true),
        club("ajax", "Ajax", "AJX", "Netherlands", "EUROPE", 81, 80, 79, 78, POSSESSION, "#DC2626", inUEL = true),
        club("monaco", "AS Monaco", "ASM", "France", "EUROPE", 82, 82, 80, 79, HIGH_PRESS, "#DC2626", inUEL = true),
        club("atalanta", "Atalanta", "ATA", "Italy", "EUROPE", 84, 84, 82, 81, HIGH_PRESS, "#2563EB", inUEL = true),
        club("lazio", "Lazio", "LAZ", "Italy", "EUROPE", 81, 80, 79, 79, BALANCED, "#38BDF8", inUEL = true),
        club("real_sociedad", "Real Sociedad", "RSO", "Spain", "EUROPE", 81, 79, 80, 80, POSSESSION, "#2563EB", inUEL = true),
        club("eintracht", "Eintracht Frankfurt", "SGE", "Germany", "EUROPE", 82, 81, 80, 79, COUNTER, "#CBD5E1", inUEL = true),
        club("marseille", "Olympique de Marseille", "OM", "France", "EUROPE", 82, 81, 80, 79, POSSESSION, "#38BDF8", inUEL = true),
        club("lyon", "Olympique Lyonnais", "OL", "France", "EUROPE", 80, 80, 78, 77, POSSESSION, "#2563EB", inUEL = true),
        club("celtic", "Celtic", "CEL", "Scotland", "EUROPE", 79, 79, 77, 76, HIGH_PRESS, "#16A34A", inUEL = true),
        club("rangers", "Rangers", "RAN", "Scotland", "EUROPE", 77, 76, 75, 76, BALANCED, "#1D4ED8", inUEL = true),

        // UECL clubs (11 European + 1 English [Brighton] = 12 clubs!)
        club("fiorentina", "Fiorentina", "FIO", "Italy", "EUROPE", 80, 79, 79, 78, POSSESSION, "#8B5CF6", inUECL = true),
        club("olympiacos", "Olympiacos", "OLY", "Greece", "EUROPE", 78, 77, 76, 76, BALANCED, "#DC2626", inUECL = true),
        club("sevilla", "Sevilla", "SEV", "Spain", "EUROPE", 79, 77, 78, 78, BALANCED, "#E2E8F0", inUECL = true),
        club("valencia", "Valencia", "VAL", "Spain", "EUROPE", 78, 76, 76, 77, COUNTER, "#F97316", inUECL = true),
        club("az_alkmaar", "AZ Alkmaar", "AZ", "Netherlands", "EUROPE", 78, 77, 77, 75, POSSESSION, "#DC2626", inUECL = true),
        club("anderlecht", "Anderlecht", "AND", "Belgium", "EUROPE", 76, 75, 75, 74, BALANCED, "#8B5CF6", inUECL = true),
        club("copenhagen", "FC Copenhagen", "FCK", "Denmark", "EUROPE", 77, 76, 76, 75, HIGH_PRESS, "#E2E8F0", inUECL = true),
        club("braga", "SC Braga", "BRA", "Portugal", "EUROPE", 79, 78, 77, 76, POSSESSION, "#DC2626", inUECL = true),
        club("rb_salzburg", "Red Bull Salzburg", "SAL", "Austria", "EUROPE", 78, 77, 76, 75, HIGH_PRESS, "#EF4444", inUECL = true),
        club("panathinaikos", "Panathinaikos", "PAO", "Greece", "EUROPE", 76, 75, 74, 75, BALANCED, "#16A34A", inUECL = true),
        club("besiktas", "Beşiktaş", "BES", "Turkey", "EUROPE", 79, 78, 77, 76, HIGH_PRESS, "#CBD5E1", inUECL = true)
    )

    val players: List<PlayerEntity> = buildList {
        // SLAVIA PRAGUE
        addAll(listOf(
            p("slavia_prague", "Jindřich Staněk", GK, 76, 16, 20, 62, 14, 74, 77),
            p("slavia_prague", "Tomáš Holeš", CB, 76, 46, 77, 70, 42, 80),
            p("slavia_prague", "David Zima", CB, 75, 44, 76, 66, 36, 80),
            p("slavia_prague", "David Douděra", RB, 75, 68, 72, 70, 56, 78),
            p("slavia_prague", "Oscar Dorley", CM, 76, 68, 74, 76, 62, 78),
            p("slavia_prague", "Lukáš Provod", AM, 77, 76, 62, 77, 74, 78),
            p("slavia_prague", "Christos Zafeiris", CM, 76, 72, 66, 77, 70, 74),
            p("slavia_prague", "Tomáš Chorý", ST, 76, 77, 42, 62, 78, 86),
            p("slavia_prague", "Mojmír Chytil", ST, 75, 76, 40, 64, 76, 78),
            p("slavia_prague", "Ivan Schranz", RW, 75, 75, 50, 70, 74, 75)
        ))

        // VFB STUTTGART
        addAll(listOf(
            p("stuttgart", "Alexander Nübel", GK, 81, 18, 24, 68, 16, 76, 82),
            p("stuttgart", "Jeff Chabot", CB, 79, 44, 80, 66, 38, 85),
            p("stuttgart", "Maximilian Mittelstädt", LB, 81, 74, 77, 79, 62, 77),
            p("stuttgart", "Josha Vagnoman", RB, 78, 70, 75, 72, 58, 80),
            p("stuttgart", "Angelo Stiller", DM, 82, 70, 76, 86, 68, 74),
            p("stuttgart", "Atakan Karazor", DM, 78, 60, 79, 74, 56, 80),
            p("stuttgart", "Jamie Leweling", RW, 79, 80, 50, 74, 77, 78),
            p("stuttgart", "Chris Führich", LW, 79, 80, 48, 77, 76, 72),
            p("stuttgart", "Deniz Undav", ST, 82, 83, 44, 76, 83, 76),
            p("stuttgart", "Ermedin Demirović", ST, 80, 81, 44, 72, 81, 82)
        ))

        // COMO (Robert Sánchez on loan here per verified 2026/27 list!)
        addAll(listOf(
            p("como", "Robert Sánchez", GK, 79, 18, 24, 68, 16, 78, 80),
            p("como", "Marc-Oliver Kempf", CB, 76, 42, 77, 66, 36, 80),
            p("como", "Ignace Van der Brempt", RB, 76, 66, 75, 70, 52, 80),
            p("como", "Álex Valle", LB, 76, 70, 73, 74, 54, 74),
            p("como", "Máximo Perrone", DM, 77, 66, 74, 79, 62, 74),
            p("como", "Lucas Da Cunha", CM, 77, 74, 62, 78, 72, 72),
            p("como", "Nico Paz", AM, 81, 82, 48, 83, 79, 72),
            p("como", "Assane Diao", RW, 78, 80, 42, 72, 77, 78),
            p("como", "Jesús Rodríguez", LW, 76, 77, 42, 73, 73, 72),
            p("como", "Tasos Douvikas", ST, 77, 78, 40, 68, 78, 79)
        ))

        // RC LENS
        addAll(listOf(
            p("lens", "Mathew Ryan", GK, 77, 16, 22, 64, 14, 72, 78),
            p("lens", "Facundo Medina", CB, 80, 54, 80, 76, 46, 80),
            p("lens", "Jonathan Gradit", CB, 77, 46, 78, 70, 38, 78),
            p("lens", "Deiver Machado", LB, 77, 70, 74, 73, 58, 78),
            p("lens", "Przemysław Frankowski", RB, 78, 72, 74, 75, 64, 78),
            p("lens", "Adrien Thomasson", CM, 77, 72, 70, 76, 70, 74),
            p("lens", "Neil El Aynaoui", CM, 78, 70, 74, 78, 66, 78),
            p("lens", "Florian Thauvin", RW, 78, 78, 44, 78, 76, 70),
            p("lens", "Wesley Saïd", ST, 77, 78, 40, 72, 77, 72),
            p("lens", "M'Bala Nzola", ST, 77, 78, 40, 66, 77, 84)
        ))

        // BODØ/GLIMT
        addAll(listOf(
            p("bodo_glimt", "Nikita Haikin", GK, 76, 16, 20, 66, 14, 72, 77),
            p("bodo_glimt", "Jostein Gundersen", CB, 75, 44, 76, 68, 38, 79),
            p("bodo_glimt", "Fredrik Bjørkan", LB, 77, 72, 74, 76, 58, 76),
            p("bodo_glimt", "Fredrik Sjøvold", RB, 75, 66, 72, 72, 54, 75),
            p("bodo_glimt", "Patrick Berg", DM, 79, 66, 77, 81, 66, 76),
            p("bodo_glimt", "Håkon Evjen", CM, 77, 74, 66, 78, 72, 74),
            p("bodo_glimt", "Ulrik Saltnes", CM, 75, 72, 66, 74, 72, 76),
            p("bodo_glimt", "Jens Petter Hauge", LW, 77, 78, 46, 76, 75, 72),
            p("bodo_glimt", "Ole Didrik Blomberg", RW, 75, 76, 46, 71, 72, 74),
            p("bodo_glimt", "Kasper Høgh", ST, 77, 78, 40, 64, 78, 82)
        ))

        // AEK ATHENS
        addAll(listOf(
            p("aek_athens", "Thomas Strakosha", GK, 77, 16, 22, 62, 14, 74, 78),
            p("aek_athens", "Domagoj Vida", CB, 75, 44, 77, 64, 38, 80),
            p("aek_athens", "Harold Moukoudi", CB, 75, 42, 76, 64, 36, 82),
            p("aek_athens", "Lazaros Rota", RB, 74, 64, 72, 68, 50, 76),
            p("aek_athens", "Orbelín Pineda", CM, 78, 76, 66, 79, 73, 74),
            p("aek_athens", "Răzvan Marin", CM, 76, 70, 68, 78, 70, 74),
            p("aek_athens", "Niclas Eliasson", RW, 76, 77, 46, 75, 72, 70),
            p("aek_athens", "Erik Lamela", AM, 76, 76, 46, 77, 74, 70),
            p("aek_athens", "Anthony Martial", ST, 77, 78, 38, 72, 77, 74),
            p("aek_athens", "Luka Jović", ST, 77, 78, 38, 70, 78, 78)
        ))

        // LASK
        addAll(listOf(
            p("lask", "Tobias Lawal", GK, 74, 14, 20, 62, 12, 74, 75),
            p("lask", "Philipp Ziereis", CB, 74, 42, 75, 64, 36, 79),
            p("lask", "Andrés Andrade", CB, 73, 42, 74, 64, 36, 78),
            p("lask", "George Bello", LB, 73, 66, 70, 68, 50, 75),
            p("lask", "Sascha Horvath", CM, 74, 70, 64, 75, 66, 68),
            p("lask", "Valon Berisha", CM, 74, 70, 66, 74, 68, 72),
            p("lask", "Robert Žulj", AM, 75, 74, 52, 77, 72, 74),
            p("lask", "Moses Usor", RW, 73, 74, 44, 68, 70, 74),
            p("lask", "Maximilian Entrup", ST, 74, 75, 40, 64, 75, 78),
            p("lask", "Marin Ljubičić", ST, 74, 75, 38, 66, 75, 76)
        ))

        // SLOVAN BRATISLAVA
        addAll(listOf(
            p("slovan_bratislava", "Dominik Takáč", GK, 74, 14, 20, 60, 12, 72, 75),
            p("slovan_bratislava", "Guram Kashia", CB, 73, 42, 75, 64, 36, 78),
            p("slovan_bratislava", "Kenan Bajrić", CB, 72, 42, 73, 64, 34, 77),
            p("slovan_bratislava", "César Blackman", RB, 73, 64, 71, 68, 50, 75),
            p("slovan_bratislava", "Kyriakos Savvidis", DM, 73, 58, 74, 72, 54, 76),
            p("slovan_bratislava", "Marko Tolić", AM, 75, 74, 48, 77, 72, 70),
            p("slovan_bratislava", "Tigran Barseghyan", RW, 75, 76, 42, 73, 74, 72),
            p("slovan_bratislava", "Vladimír Weiss", LW, 73, 74, 40, 74, 70, 66),
            p("slovan_bratislava", "Róbert Mak", LW, 73, 74, 42, 70, 72, 70),
            p("slovan_bratislava", "David Strelec", ST, 75, 76, 38, 68, 76, 78)
        ))

        // ATHLETIC CLUB
        addAll(listOf(
            p("athletic_club", "Unai Simón", GK, 84, 18, 24, 70, 16, 76, 85),
            p("athletic_club", "Dani Vivian", CB, 82, 44, 83, 68, 38, 82),
            p("athletic_club", "Aymeric Laporte", CB, 82, 48, 83, 78, 42, 80),
            p("athletic_club", "Andoni Gorosabel", RB, 77, 66, 75, 73, 52, 74),
            p("athletic_club", "Yuri Berchiche", LB, 78, 68, 77, 72, 58, 79),
            p("athletic_club", "Mikel Jauregizar", DM, 79, 66, 78, 79, 62, 78),
            p("athletic_club", "Ruiz de Galarreta", CM, 79, 66, 74, 80, 62, 74),
            p("athletic_club", "Oihan Sancet", AM, 83, 83, 58, 81, 82, 79),
            p("athletic_club", "Nico Williams", LW, 86, 87, 46, 81, 82, 76),
            p("athletic_club", "Iñaki Williams", RW, 82, 83, 52, 74, 80, 84),
            p("athletic_club", "Gorka Guruzeta", ST, 79, 80, 44, 70, 80, 78)
        ))

        // BAYER LEVERKUSEN (Wirtz moved to Liverpool, Tah to Bayern, Frimpong to Liverpool)
        addAll(listOf(
            p("bayer_leverkusen", "Mark Flekken", GK, 80, 18, 24, 72, 16, 74, 81),
            p("bayer_leverkusen", "Edmond Tapsoba", CB, 83, 46, 84, 76, 40, 84),
            p("bayer_leverkusen", "Jarell Quansah", CB, 79, 46, 80, 72, 38, 82),
            p("bayer_leverkusen", "Alejandro Grimaldo", LB, 85, 82, 76, 87, 78, 74),
            p("bayer_leverkusen", "Robert Andrich", DM, 81, 64, 81, 78, 66, 82),
            p("bayer_leverkusen", "Aleix García", CM, 81, 70, 72, 86, 70, 72),
            p("bayer_leverkusen", "Exequiel Palacios", CM, 83, 72, 80, 83, 68, 78),
            p("bayer_leverkusen", "Malik Tillman", AM, 81, 81, 56, 80, 78, 78),
            p("bayer_leverkusen", "Nathan Tella", RW, 79, 80, 48, 74, 76, 76),
            p("bayer_leverkusen", "Patrik Schick", ST, 83, 84, 42, 70, 85, 82),
            p("bayer_leverkusen", "Victor Boniface", ST, 82, 83, 40, 72, 83, 85)
        ))

        // AC MILAN (Reijnders moved to Man City)
        addAll(listOf(
            p("ac_milan", "Mike Maignan", GK, 87, 22, 26, 78, 18, 78, 88),
            p("ac_milan", "Fikayo Tomori", CB, 82, 46, 83, 70, 38, 83),
            p("ac_milan", "Strahinja Pavlović", CB, 80, 46, 81, 68, 42, 86),
            p("ac_milan", "Matteo Gabbia", CB, 79, 44, 80, 70, 38, 80),
            p("ac_milan", "Pervis Estupiñán", LB, 80, 72, 77, 75, 58, 80),
            p("ac_milan", "Youssouf Fofana", DM, 82, 68, 80, 79, 64, 84),
            p("ac_milan", "Samuele Ricci", DM, 81, 68, 76, 83, 64, 74),
            p("ac_milan", "Luka Modrić", CM, 83, 74, 68, 90, 72, 68),
            p("ac_milan", "Christian Pulisic", RW, 85, 86, 52, 82, 83, 74),
            p("ac_milan", "Rafael Leão", LW, 86, 88, 42, 79, 84, 82),
            p("ac_milan", "Christopher Nkunku", ST, 83, 84, 46, 80, 82, 74),
            p("ac_milan", "Santiago Giménez", ST, 81, 82, 42, 70, 83, 80)
        ))

        // JUVENTUS
        addAll(listOf(
            p("juventus", "Michele Di Gregorio", GK, 82, 18, 24, 68, 16, 74, 83),
            p("juventus", "Gleison Bremer", CB, 86, 48, 87, 68, 44, 88),
            p("juventus", "Pierre Kalulu", CB, 81, 56, 82, 72, 44, 80),
            p("juventus", "Andrea Cambiaso", LB, 82, 76, 78, 81, 66, 78),
            p("juventus", "Manuel Locatelli", DM, 81, 64, 79, 82, 64, 78),
            p("juventus", "Khéphren Thuram", CM, 83, 74, 78, 79, 70, 86),
            p("juventus", "Teun Koopmeiners", AM, 82, 78, 70, 84, 79, 78),
            p("juventus", "Kenan Yıldız", LW, 83, 84, 46, 81, 80, 74),
            p("juventus", "Francisco Conceição", RW, 81, 82, 44, 79, 76, 68),
            p("juventus", "Dušan Vlahović", ST, 83, 84, 40, 70, 85, 85),
            p("juventus", "Jonathan David", ST, 83, 84, 44, 74, 84, 78)
        ))

        // SL BENFICA
        addAll(listOf(
            p("benfica", "Anatoliy Trubin", GK, 82, 18, 24, 68, 16, 76, 83),
            p("benfica", "António Silva", CB, 81, 46, 82, 72, 38, 81),
            p("benfica", "Nicolás Otamendi", CB, 80, 48, 81, 70, 44, 80),
            p("benfica", "Amar Dedić", RB, 79, 72, 76, 75, 58, 78),
            p("benfica", "Fredrik Aursnes", CM, 80, 72, 76, 80, 68, 78),
            p("benfica", "Orkun Kökçü", CM, 82, 78, 66, 85, 78, 74),
            p("benfica", "Richard Ríos", CM, 79, 74, 72, 78, 70, 80),
            p("benfica", "Kerem Aktürkoğlu", LW, 81, 82, 46, 77, 79, 72),
            p("benfica", "Andreas Schjelderup", LW, 78, 79, 42, 76, 74, 68),
            p("benfica", "Vangelis Pavlidis", ST, 81, 82, 42, 72, 83, 80),
            p("benfica", "Franjo Ivanović", ST, 78, 79, 40, 68, 79, 78)
        ))

        // AJAX
        addAll(listOf(
            p("ajax", "Vítězslav Jaroš", GK, 77, 16, 22, 66, 14, 74, 78),
            p("ajax", "Josip Šutalo", CB, 79, 46, 80, 72, 38, 82),
            p("ajax", "Ko Itakura", CB, 79, 48, 80, 74, 40, 80),
            p("ajax", "Anton Gaaei", RB, 75, 66, 72, 70, 56, 76),
            p("ajax", "Kenneth Taylor", CM, 79, 74, 70, 80, 72, 76),
            p("ajax", "Kian Fitz-Jim", CM, 76, 72, 66, 78, 66, 68),
            p("ajax", "Oscar Gloukh", AM, 79, 80, 44, 81, 75, 68),
            p("ajax", "Mika Godts", LW, 78, 79, 42, 74, 74, 70),
            p("ajax", "Steven Berghuis", RW, 78, 77, 50, 81, 76, 70),
            p("ajax", "Wout Weghorst", ST, 78, 79, 46, 66, 80, 86)
        ))

        // AS MONACO
        addAll(listOf(
            p("monaco", "Lukáš Hrádecký", GK, 80, 18, 22, 66, 16, 74, 81),
            p("monaco", "Thilo Kehrer", CB, 79, 48, 80, 74, 40, 80),
            p("monaco", "Wilfried Singo", RB, 80, 72, 78, 70, 56, 86),
            p("monaco", "Caio Henrique", LB, 79, 72, 74, 82, 58, 74),
            p("monaco", "Denis Zakaria", DM, 82, 68, 82, 78, 66, 86),
            p("monaco", "Lamine Camara", CM, 79, 72, 74, 79, 68, 76),
            p("monaco", "Aleksandr Golovin", AM, 81, 80, 58, 83, 77, 72),
            p("monaco", "Maghnes Akliouche", RW, 81, 82, 50, 82, 76, 70),
            p("monaco", "Takumi Minamino", LW, 79, 80, 50, 78, 76, 70),
            p("monaco", "Mika Biereth", ST, 80, 81, 42, 68, 82, 80),
            p("monaco", "Folarin Balogun", ST, 79, 80, 40, 68, 80, 78)
        ))

        // ATALANTA
        addAll(listOf(
            p("atalanta", "Marco Carnesecchi", GK, 83, 18, 24, 68, 16, 76, 84),
            p("atalanta", "Isak Hien", CB, 81, 44, 82, 68, 38, 86),
            p("atalanta", "Giorgio Scalvini", CB, 81, 48, 82, 74, 42, 82),
            p("atalanta", "Raoul Bellanova", RB, 80, 74, 74, 75, 58, 84),
            p("atalanta", "Éderson", CM, 84, 74, 82, 80, 72, 85),
            p("atalanta", "Marten de Roon", DM, 79, 60, 80, 76, 58, 80),
            p("atalanta", "Mario Pašalić", AM, 80, 79, 64, 78, 78, 78),
            p("atalanta", "Charles De Ketelaere", AM, 83, 84, 52, 82, 81, 78),
            p("atalanta", "Ademola Lookman", LW, 85, 86, 48, 81, 84, 76),
            p("atalanta", "Gianluca Scamacca", ST, 81, 82, 42, 70, 83, 85)
        ))

        // LAZIO
        addAll(listOf(
            p("lazio", "Ivan Provedel", GK, 80, 18, 24, 66, 16, 74, 81),
            p("lazio", "Alessio Romagnoli", CB, 80, 46, 81, 72, 38, 80),
            p("lazio", "Mario Gila", CB, 80, 46, 81, 72, 38, 81),
            p("lazio", "Nuno Tavares", LB, 79, 76, 72, 77, 62, 80),
            p("lazio", "Nicolò Rovella", DM, 81, 64, 78, 82, 60, 74),
            p("lazio", "Mattéo Guendouzi", CM, 81, 74, 76, 80, 70, 82),
            p("lazio", "Mattia Zaccagni", LW, 82, 83, 50, 80, 79, 72),
            p("lazio", "Gustav Isaksen", RW, 78, 79, 46, 74, 75, 72),
            p("lazio", "Boulaye Dia", ST, 79, 80, 44, 72, 80, 78),
            p("lazio", "Valentín Castellanos", ST, 80, 81, 46, 72, 81, 80)
        ))

        // REAL SOCIEDAD
        addAll(listOf(
            p("real_sociedad", "Álex Remiro", GK, 81, 18, 24, 66, 16, 74, 82),
            p("real_sociedad", "Igor Zubeldia", CB, 79, 46, 80, 72, 38, 79),
            p("real_sociedad", "Jon Aramburu", RB, 77, 64, 77, 70, 50, 78),
            p("real_sociedad", "Aihen Muñoz", LB, 76, 66, 74, 72, 52, 74),
            p("real_sociedad", "Brais Méndez", CM, 80, 78, 66, 82, 76, 74),
            p("real_sociedad", "Luka Sučić", CM, 79, 75, 66, 80, 76, 76),
            p("real_sociedad", "Sergio Gómez", LW, 79, 78, 60, 82, 72, 72),
            p("real_sociedad", "Takefusa Kubo", RW, 83, 84, 46, 82, 79, 68),
            p("real_sociedad", "Ander Barrenetxea", LW, 78, 79, 48, 74, 75, 72),
            p("real_sociedad", "Mikel Oyarzabal", ST, 82, 83, 48, 78, 82, 74)
        ))

        // EINTRACHT FRANKFURT
        addAll(listOf(
            p("eintracht", "Kevin Trapp", GK, 79, 16, 22, 64, 14, 74, 80),
            p("eintracht", "Robin Koch", CB, 80, 44, 81, 70, 38, 82),
            p("eintracht", "Arthur Theate", CB, 80, 52, 80, 74, 46, 81),
            p("eintracht", "Rasmus Kristensen", RB, 78, 68, 76, 70, 56, 84),
            p("eintracht", "Nathaniel Brown", LB, 78, 74, 74, 75, 60, 76),
            p("eintracht", "Ellyes Skhiri", DM, 80, 62, 80, 76, 62, 80),
            p("eintracht", "Hugo Larsson", CM, 80, 74, 72, 81, 72, 78),
            p("eintracht", "Can Uzun", AM, 79, 80, 46, 78, 78, 72),
            p("eintracht", "Ansgar Knauff", RW, 78, 79, 52, 72, 74, 76),
            p("eintracht", "Jonathan Burkardt", ST, 81, 82, 44, 72, 82, 78)
        ))

        // MARSEILLE
        addAll(listOf(
            p("marseille", "Gerónimo Rulli", GK, 80, 18, 22, 66, 16, 74, 81),
            p("marseille", "Leonardo Balerdi", CB, 81, 46, 82, 72, 38, 82),
            p("marseille", "Michael Murillo", RB, 78, 68, 76, 72, 56, 80),
            p("marseille", "Pierre-Emile Højbjerg", DM, 82, 66, 81, 80, 66, 82),
            p("marseille", "Adrien Rabiot", CM, 83, 76, 78, 82, 74, 84),
            p("marseille", "Geoffrey Kondogbia", DM, 78, 62, 79, 74, 58, 84),
            p("marseille", "Mason Greenwood", RW, 83, 84, 42, 79, 84, 74),
            p("marseille", "Igor Paixão Jr", LW, 77, 78, 46, 75, 74, 72).copy(fullName = "Amine Harit", id = "marseille_amine_harit"),
            p("marseille", "Amine Gouiri", ST, 80, 81, 40, 76, 80, 74),
            p("marseille", "Pierre-Emerick Aubameyang", ST, 79, 80, 38, 70, 81, 76)
        ))

        // LYON
        addAll(listOf(
            p("lyon", "Lucas Perri", GK, 80, 18, 22, 66, 16, 76, 81),
            p("lyon", "Moussa Niakhaté", CB, 79, 44, 80, 68, 38, 84),
            p("lyon", "Clinton Mata", RB, 77, 64, 77, 70, 48, 80),
            p("lyon", "Nicolás Tagliafico", LB, 79, 68, 78, 74, 56, 78),
            p("lyon", "Corentin Tolisso", CM, 80, 74, 72, 81, 74, 78),
            p("lyon", "Nemanja Matić", DM, 77, 58, 78, 76, 56, 82),
            p("lyon", "Malick Fofana", LW, 80, 82, 44, 74, 78, 72),
            p("lyon", "Ernest Nuamah", RW, 78, 79, 44, 72, 74, 76),
            p("lyon", "Georges Mikautadze Jr", ST, 77, 78, 40, 70, 78, 78).copy(fullName = "Martin Satriano", id = "lyon_martin_satriano"),
            p("lyon", "Pavel Šulc", AM, 79, 78, 54, 79, 76, 74)
        ))

        // CELTIC
        addAll(listOf(
            p("celtic", "Kasper Schmeichel", GK, 77, 16, 22, 66, 14, 72, 78),
            p("celtic", "Cameron Carter-Vickers", CB, 79, 44, 80, 68, 38, 84),
            p("celtic", "Liam Scales", CB, 75, 44, 76, 68, 36, 78),
            p("celtic", "Alistair Johnston", RB, 77, 68, 76, 72, 54, 78),
            p("celtic", "Kieran Tierney", LB, 78, 70, 77, 74, 56, 78),
            p("celtic", "Callum McGregor", DM, 79, 68, 76, 81, 68, 76),
            p("celtic", "Reo Hatate", CM, 78, 76, 68, 80, 72, 72),
            p("celtic", "Arne Engels", CM, 77, 74, 66, 79, 70, 76),
            p("celtic", "Daizen Maeda", LW, 79, 80, 56, 70, 77, 84),
            p("celtic", "Adam Idah", ST, 76, 77, 38, 64, 77, 84)
        ))

        // RANGERS
        addAll(listOf(
            p("rangers", "Jack Butland", GK, 77, 16, 22, 62, 14, 74, 78),
            p("rangers", "John Souttar", CB, 75, 42, 76, 64, 36, 80),
            p("rangers", "James Tavernier", RB, 76, 74, 70, 79, 72, 74),
            p("rangers", "Jefté", LB, 74, 68, 71, 70, 54, 74),
            p("rangers", "Nicolas Raskin", CM, 76, 66, 75, 76, 62, 76),
            p("rangers", "Mohamed Diomandé", CM, 76, 70, 72, 76, 66, 78),
            p("rangers", "Václav Černý", RW, 77, 78, 44, 75, 76, 70),
            p("rangers", "Nedim Bajrami", AM, 75, 75, 48, 76, 72, 68),
            p("rangers", "Cyriel Dessers", ST, 75, 76, 38, 64, 76, 80),
            p("rangers", "Hamza Igamane Jr", ST, 74, 75, 38, 64, 75, 78).copy(fullName = "Danilo", id = "rangers_danilo")
        ))

        // UECL CLUBS (11 European clubs + Brighton = 12)
        addAll(listOf(
            // Fiorentina
            p("fiorentina", "David de Gea", GK, 82, 18, 24, 66, 16, 74, 83),
            p("fiorentina", "Luca Ranieri", CB, 78, 44, 79, 70, 38, 80),
            p("fiorentina", "Marin Pongračić", CB, 77, 44, 78, 68, 36, 82),
            p("fiorentina", "Dodô", RB, 79, 74, 73, 76, 58, 74),
            p("fiorentina", "Robin Gosens", LB, 79, 74, 74, 75, 68, 80),
            p("fiorentina", "Nicolò Fagioli", CM, 79, 72, 68, 82, 70, 70),
            p("fiorentina", "Rolando Mandragora", DM, 77, 66, 75, 76, 66, 76),
            p("fiorentina", "Albert Guðmundsson", AM, 81, 82, 48, 80, 81, 70),
            p("fiorentina", "Moise Kean", ST, 82, 83, 42, 68, 83, 84),
            p("fiorentina", "Edin Džeko", ST, 78, 79, 44, 74, 80, 80),

            // Olympiacos
            p("olympiacos", "Konstantinos Tzolakis", GK, 77, 16, 22, 62, 14, 74, 78),
            p("olympiacos", "Panagiotis Retsos", CB, 75, 44, 76, 68, 38, 78),
            p("olympiacos", "Rodinei", RB, 76, 70, 72, 72, 56, 76),
            p("olympiacos", "Francisco Ortega", LB, 75, 68, 72, 72, 54, 74),
            p("olympiacos", "Santiago Hezze", DM, 78, 64, 78, 76, 60, 80),
            p("olympiacos", "Christos Mouzakitis", CM, 75, 68, 70, 77, 64, 70),
            p("olympiacos", "Gelson Martins", RW, 76, 77, 44, 73, 72, 72),
            p("olympiacos", "Chiquinho", AM, 76, 74, 58, 76, 72, 72),
            p("olympiacos", "Ayoub El Kaabi", ST, 79, 80, 42, 66, 81, 80),
            p("olympiacos", "Mehdi Taremi", ST, 78, 79, 44, 74, 79, 78),

            // Sevilla
            p("sevilla", "Ørjan Nyland", GK, 77, 16, 22, 62, 14, 74, 78),
            p("sevilla", "Loïc Badé", CB, 80, 46, 81, 70, 38, 84),
            p("sevilla", "Kike Salas", CB, 76, 44, 77, 68, 36, 79),
            p("sevilla", "Juanlu Sánchez", RB, 76, 68, 72, 74, 58, 74),
            p("sevilla", "Nemanja Gudelj", DM, 77, 58, 78, 74, 62, 80),
            p("sevilla", "Djibril Sow", CM, 77, 70, 72, 76, 66, 78),
            p("sevilla", "Dodi Lukebakio", RW, 79, 81, 42, 74, 79, 74),
            p("sevilla", "Rubén Vargas", LW, 77, 78, 48, 73, 74, 72),
            p("sevilla", "Isaac Romero", ST, 76, 77, 44, 68, 77, 79),
            p("sevilla", "Akor Adams", ST, 76, 77, 38, 62, 77, 85),

            // Valencia
            p("valencia", "Stole Dimitrievski", GK, 77, 16, 22, 62, 14, 74, 78),
            p("valencia", "César Tárrega", CB, 77, 44, 78, 66, 36, 82),
            p("valencia", "José Gayà", LB, 80, 72, 78, 78, 56, 76),
            p("valencia", "Dimitri Foulquier", RB, 75, 62, 75, 68, 48, 78),
            p("valencia", "Pepelu", DM, 79, 66, 76, 81, 66, 76),
            p("valencia", "Javi Guerra", CM, 79, 74, 72, 79, 74, 78),
            p("valencia", "Diego López", RW, 76, 77, 48, 72, 74, 72),
            p("valencia", "Luis Rioja", LW, 76, 76, 48, 72, 72, 74),
            p("valencia", "Hugo Duro", ST, 78, 79, 44, 68, 80, 78),
            p("valencia", "André Almeida", AM, 77, 76, 56, 78, 72, 70),

            // AZ Alkmaar
            p("az_alkmaar", "Rome-Jayden Owusu-Oduro", GK, 75, 16, 20, 66, 14, 72, 76),
            p("az_alkmaar", "Wouter Goes", CB, 76, 44, 77, 70, 36, 78),
            p("az_alkmaar", "Alexandre Penetra", CB, 75, 44, 76, 68, 36, 77),
            p("az_alkmaar", "David Møller Wolfe", LB, 76, 70, 73, 73, 56, 76),
            p("az_alkmaar", "Jordy Clasie", DM, 77, 60, 76, 80, 56, 70),
            p("az_alkmaar", "Peer Koopmeiners", CM, 75, 66, 72, 76, 62, 74),
            p("az_alkmaar", "Sven Mijnans", AM, 77, 76, 58, 78, 74, 72),
            p("az_alkmaar", "Ernest Poku", RW, 75, 76, 42, 68, 72, 74),
            p("az_alkmaar", "Troy Parrott", ST, 78, 79, 40, 70, 80, 76),
            p("az_alkmaar", "Mexx Meerdink", ST, 74, 75, 38, 66, 75, 76),

            // Anderlecht
            p("anderlecht", "Colin Coosemans", GK, 75, 14, 20, 62, 14, 72, 76),
            p("anderlecht", "Jan-Carlo Simić", CB, 75, 44, 76, 66, 36, 80),
            p("anderlecht", "Killian Sardella", RB, 74, 66, 72, 70, 50, 74),
            p("anderlecht", "Leander Dendoncker", DM, 76, 58, 77, 72, 58, 82),
            p("anderlecht", "Mario Stroeykens", AM, 76, 75, 52, 76, 72, 72),
            p("anderlecht", "Yari Verschaeren", AM, 75, 74, 52, 77, 70, 66),
            p("anderlecht", "Anders Dreyer", RW, 77, 78, 48, 75, 77, 72),
            p("anderlecht", "Thorgan Hazard", LW, 76, 76, 46, 77, 74, 68),
            p("anderlecht", "Kasper Dolberg", ST, 77, 78, 38, 68, 79, 76),
            p("anderlecht", "Luis Vázquez", ST, 74, 75, 38, 62, 75, 80),

            // FC Copenhagen
            p("copenhagen", "Diant Ramaj", GK, 76, 16, 20, 68, 14, 72, 77),
            p("copenhagen", "Gabriel Pereira", CB, 76, 44, 77, 68, 36, 80),
            p("copenhagen", "Pantelis Hatzidiakos", CB, 75, 44, 76, 68, 36, 78),
            p("copenhagen", "Rodrigo Huescas", RB, 75, 68, 72, 72, 56, 74),
            p("copenhagen", "Thomas Delaney", DM, 76, 62, 76, 74, 60, 80),
            p("copenhagen", "Lukas Lerager", CM, 75, 66, 74, 72, 64, 78),
            p("copenhagen", "Mohamed Elyounoussi", LW, 77, 78, 50, 77, 76, 72),
            p("copenhagen", "Elias Achouri", RW, 76, 77, 44, 75, 72, 70),
            p("copenhagen", "Jordan Larsson", RW, 75, 76, 44, 72, 74, 72),
            p("copenhagen", "Andreas Cornelius", ST, 75, 76, 44, 64, 76, 86),

            // SC Braga
            p("braga", "Lukáš Horníček", GK, 76, 16, 20, 64, 14, 74, 77),
            p("braga", "Sikou Niakaté", CB, 77, 44, 78, 68, 38, 82),
            p("braga", "Víctor Gómez", RB, 76, 70, 72, 74, 54, 72),
            p("braga", "João Moutinho", CM, 77, 68, 68, 82, 66, 66),
            p("braga", "Vítor Carvalho", DM, 76, 60, 77, 72, 56, 78),
            p("braga", "Rodrigo Zalazar", AM, 79, 78, 58, 80, 76, 74),
            p("braga", "Ricardo Horta", LW, 80, 81, 48, 79, 80, 70),
            p("braga", "Bruma", LW, 78, 80, 42, 74, 76, 72),
            p("braga", "Fran Navarro", ST, 77, 78, 40, 66, 79, 76),
            p("braga", "Pau Víctor", ST, 77, 78, 40, 68, 78, 76),

            // Red Bull Salzburg
            p("rb_salzburg", "Alexander Schlager", GK, 76, 16, 20, 64, 14, 72, 77),
            p("rb_salzburg", "Samson Baidoo", CB, 76, 44, 77, 68, 36, 82),
            p("rb_salzburg", "Aleksa Terzić", LB, 75, 68, 72, 73, 54, 74),
            p("rb_salzburg", "Mads Bidstrup", CM, 77, 68, 75, 76, 62, 80),
            p("rb_salzburg", "Maurits Kjærgaard", CM, 77, 74, 66, 78, 72, 74),
            p("rb_salzburg", "Dorgeles Nene", LW, 77, 78, 46, 72, 75, 74),
            p("rb_salzburg", "Moussa Yeo", AM, 75, 76, 46, 74, 72, 70),
            p("rb_salzburg", "Karim Konaté", ST, 77, 78, 40, 66, 78, 78),
            p("rb_salzburg", "Petar Ratkov", ST, 75, 76, 38, 62, 76, 82),
            p("rb_salzburg", "Adam Daghim", RW, 74, 75, 42, 68, 72, 72),

            // Panathinaikos
            p("panathinaikos", "Bartłomiej Drągowski", GK, 76, 16, 20, 62, 14, 76, 77),
            p("panathinaikos", "Sverrir Ingi Ingason", CB, 75, 44, 76, 66, 38, 80),
            p("panathinaikos", "Georgios Vagiannidis", RB, 75, 68, 72, 70, 52, 76),
            p("panathinaikos", "Filip Mladenović", LB, 74, 68, 70, 74, 58, 72),
            p("panathinaikos", "Nemanja Maksimović", DM, 76, 62, 76, 74, 58, 78),
            p("panathinaikos", "Azzedine Ounahi", CM, 77, 74, 62, 80, 70, 68),
            p("panathinaikos", "Anastasios Bakasetas", AM, 77, 76, 54, 79, 77, 74),
            p("panathinaikos", "Tetê", RW, 77, 78, 42, 75, 74, 68),
            p("panathinaikos", "Facundo Pellistri", RW, 76, 77, 46, 72, 72, 70),
            p("panathinaikos", "Karol Świderski", ST, 76, 77, 40, 68, 77, 74),

            // Beşiktaş
            p("besiktas", "Mert Günok", GK, 77, 16, 22, 64, 14, 74, 78),
            p("besiktas", "Felix Uduokhai", CB, 76, 44, 77, 68, 36, 82),
            p("besiktas", "Gabriel Paulista", CB, 76, 44, 77, 66, 38, 80),
            p("besiktas", "Arthur Masuaku", LB, 76, 70, 72, 76, 58, 74),
            p("besiktas", "Gedson Fernandes", CM, 80, 76, 74, 78, 72, 80),
            p("besiktas", "Orkun Kökçü Jr", CM, 77, 72, 68, 78, 72, 76).copy(fullName = "Al-Musrati", id = "besiktas_al_musrati"),
            p("besiktas", "Rafa Silva", AM, 81, 82, 48, 81, 79, 70),
            p("besiktas", "Milot Rashica", RW, 77, 78, 48, 74, 75, 72),
            p("besiktas", "Semih Kılıçsoy", ST, 77, 78, 42, 68, 78, 76),
            p("besiktas", "Tammy Abraham", ST, 79, 80, 42, 68, 80, 84)
        ))
    }
}
