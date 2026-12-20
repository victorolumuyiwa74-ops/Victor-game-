package com.example.data.seed

import com.example.data.model.ClubEntity
import com.example.data.model.PlayerEntity
import com.example.data.model.Position.*
import com.example.data.model.TacticalStyle.*

object EuropeanClubsSeedUCL {

    val clubs: List<ClubEntity> = listOf(
        club("real_madrid", "Real Madrid", "RMA", "Spain", "EUROPE", 95, 95, 92, 90, COUNTER, "#F8FAFC", inUCL = true),
        club("barcelona", "FC Barcelona", "FCB", "Spain", "EUROPE", 94, 93, 93, 88, POSSESSION, "#DC2626", inUCL = true),
        club("psg", "Paris Saint-Germain", "PSG", "France", "EUROPE", 93, 93, 91, 88, POSSESSION, "#1D4ED8", inUCL = true),
        club("bayern", "Bayern Munich", "BAY", "Germany", "EUROPE", 93, 93, 90, 88, HIGH_PRESS, "#DC2626", inUCL = true),
        club("inter", "Inter Milan", "INT", "Italy", "EUROPE", 90, 88, 89, 89, BALANCED, "#2563EB", inUCL = true),
        club("atletico", "Atlético Madrid", "ATM", "Spain", "EUROPE", 89, 87, 86, 88, COUNTER, "#B91C1C", inUCL = true),
        club("dortmund", "Borussia Dortmund", "BVB", "Germany", "EUROPE", 86, 85, 83, 82, HIGH_PRESS, "#EAB308", inUCL = true),
        club("as_roma", "AS Roma", "ROM", "Italy", "EUROPE", 84, 82, 82, 83, BALANCED, "#991B1B", inUCL = true),
        club("sporting_cp", "Sporting CP", "SCP", "Portugal", "EUROPE", 84, 83, 82, 81, POSSESSION, "#16A34A", inUCL = true),
        club("porto", "FC Porto", "POR", "Portugal", "EUROPE", 83, 80, 81, 82, BALANCED, "#2563EB", inUCL = true),
        club("real_betis", "Real Betis", "BET", "Spain", "EUROPE", 82, 81, 81, 79, POSSESSION, "#16A34A", inUCL = true),
        club("psv", "PSV Eindhoven", "PSV", "Netherlands", "EUROPE", 82, 82, 80, 78, HIGH_PRESS, "#DC2626", inUCL = true),
        club("feyenoord", "Feyenoord", "FEY", "Netherlands", "EUROPE", 81, 80, 79, 78, HIGH_PRESS, "#DC2626", inUCL = true),
        club("lille", "LOSC Lille", "LIL", "France", "EUROPE", 81, 79, 79, 80, BALANCED, "#DC2626", inUCL = true),
        club("napoli", "Napoli", "NAP", "Italy", "EUROPE", 87, 85, 85, 85, HIGH_PRESS, "#38BDF8", inUCL = true),
        club("rb_leipzig", "RB Leipzig", "RBL", "Germany", "EUROPE", 85, 84, 83, 82, HIGH_PRESS, "#DC2626", inUCL = true),
        club("villarreal", "Villarreal", "VIL", "Spain", "EUROPE", 83, 82, 81, 80, POSSESSION, "#EAB308", inUCL = true),
        club("club_brugge", "Club Brugge", "BRU", "Belgium", "EUROPE", 79, 78, 78, 77, BALANCED, "#2563EB", inUCL = true),
        club("galatasaray", "Galatasaray", "GAL", "Turkey", "EUROPE", 83, 84, 81, 79, HIGH_PRESS, "#EAB308", inUCL = true),
        club("fenerbahce", "Fenerbahçe", "FEN", "Turkey", "EUROPE", 82, 82, 80, 80, BALANCED, "#FACC15", inUCL = true),
        club("shakhtar", "Shakhtar Donetsk", "SHK", "Ukraine", "EUROPE", 79, 78, 77, 76, POSSESSION, "#F97316", inUCL = true)
    )

    val players: List<PlayerEntity> = buildList {
        // REAL MADRID
        addAll(listOf(
            p("real_madrid", "Thibaut Courtois", GK, 89, 18, 26, 70, 16, 82, 90),
            p("real_madrid", "Andriy Lunin", GK, 81, 18, 24, 68, 16, 74, 82),
            p("real_madrid", "Éder Militão", CB, 86, 52, 87, 74, 48, 86),
            p("real_madrid", "Antonio Rüdiger", CB, 85, 48, 86, 70, 44, 88),
            p("real_madrid", "Dean Huijsen", CB, 83, 52, 83, 80, 46, 83),
            p("real_madrid", "Trent Alexander-Arnold", RB, 87, 80, 74, 92, 76, 74),
            p("real_madrid", "Dani Carvajal", RB, 83, 72, 81, 79, 60, 78),
            p("real_madrid", "Álvaro Carreras", LB, 81, 74, 78, 78, 62, 79),
            p("real_madrid", "Ferland Mendy", LB, 80, 62, 82, 72, 50, 82),
            p("real_madrid", "Aurélien Tchouaméni", DM, 86, 66, 86, 82, 66, 87),
            p("real_madrid", "Federico Valverde", CM, 89, 82, 82, 85, 83, 88),
            p("real_madrid", "Eduardo Camavinga", CM, 84, 74, 82, 82, 68, 82),
            p("real_madrid", "Jude Bellingham", AM, 91, 88, 76, 86, 87, 86),
            p("real_madrid", "Arda Güler", AM, 82, 82, 50, 84, 79, 68),
            p("real_madrid", "Vinícius Júnior", LW, 91, 93, 42, 83, 87, 76),
            p("real_madrid", "Rodrygo", RW, 86, 87, 46, 81, 84, 72),
            p("real_madrid", "Brahim Díaz", RW, 82, 83, 46, 81, 79, 70),
            p("real_madrid", "Kylian Mbappé", ST, 93, 95, 38, 82, 94, 84),
            p("real_madrid", "Raúl Asencio", CB, 79, 44, 80, 70, 38, 82),
            p("real_madrid", "Fran García", LB, 78, 70, 75, 74, 56, 76),
            p("real_madrid", "Dani Ceballos", CM, 79, 70, 70, 82, 66, 70),
            p("real_madrid", "David Alaba", CB, 82, 56, 82, 82, 62, 76),
            p("real_madrid", "Endrick", ST, 79, 82, 38, 70, 82, 79),
            p("real_madrid", "Franco Mastantuono", AM, 78, 80, 44, 79, 76, 68)
        ))

        // FC BARCELONA
        addAll(listOf(
            p("barcelona", "Joan García", GK, 84, 18, 24, 72, 16, 76, 85),
            p("barcelona", "Wojciech Szczęsny", GK, 82, 18, 24, 68, 16, 78, 83),
            p("barcelona", "Pau Cubarsí", CB, 85, 48, 85, 86, 40, 79),
            p("barcelona", "Ronald Araújo", CB, 84, 48, 85, 70, 44, 88),
            p("barcelona", "Jules Koundé", RB, 86, 72, 86, 80, 56, 82),
            p("barcelona", "Alejandro Balde", LB, 83, 76, 78, 79, 60, 80),
            p("barcelona", "Eric García", CB, 80, 52, 79, 82, 46, 76),
            p("barcelona", "Frenkie de Jong", CM, 86, 74, 76, 88, 68, 78),
            p("barcelona", "Pedri", CM, 90, 84, 68, 93, 76, 72),
            p("barcelona", "Gavi", CM, 84, 76, 74, 84, 68, 78),
            p("barcelona", "Dani Olmo", AM, 85, 85, 52, 86, 82, 72),
            p("barcelona", "Fermín López", AM, 81, 80, 62, 78, 79, 76),
            p("barcelona", "Lamine Yamal", RW, 90, 91, 40, 88, 84, 68),
            p("barcelona", "Raphinha", LW, 89, 90, 54, 85, 87, 79),
            p("barcelona", "Marcus Rashford", LW, 82, 83, 42, 76, 82, 78),
            p("barcelona", "Ferran Torres", ST, 81, 82, 44, 76, 82, 76),
            p("barcelona", "Robert Lewandowski", ST, 86, 87, 46, 78, 89, 82),
            p("barcelona", "Marc Casadó", DM, 80, 66, 79, 82, 60, 75),
            p("barcelona", "Andreas Christensen", CB, 81, 44, 82, 76, 40, 80),
            p("barcelona", "Gerard Martín", LB, 75, 62, 74, 72, 48, 74),
            p("barcelona", "Marc Bernal", DM, 76, 62, 75, 78, 56, 76),
            p("barcelona", "Roony Bardghji", RW, 76, 78, 38, 74, 75, 68)
        ))

        // PARIS SAINT-GERMAIN (Donnarumma moved to Man City)
        addAll(listOf(
            p("psg", "Lucas Chevalier", GK, 84, 18, 24, 72, 16, 76, 85),
            p("psg", "Matvey Safonov", GK, 79, 16, 22, 66, 14, 76, 80),
            p("psg", "Marquinhos", CB, 86, 52, 87, 80, 46, 80),
            p("psg", "Willian Pacho", CB, 85, 46, 86, 76, 38, 86),
            p("psg", "Lucas Hernández", CB, 82, 56, 83, 74, 46, 82),
            p("psg", "Achraf Hakimi", RB, 88, 84, 78, 84, 76, 85),
            p("psg", "Nuno Mendes", LB, 86, 80, 82, 80, 68, 82),
            p("psg", "Vitinha", CM, 89, 82, 70, 92, 78, 72),
            p("psg", "João Neves", CM, 86, 78, 78, 88, 72, 78),
            p("psg", "Fabián Ruiz", CM, 84, 76, 72, 86, 76, 79),
            p("psg", "Warren Zaïre-Emery", CM, 82, 74, 76, 82, 70, 80),
            p("psg", "Lee Kang-in", AM, 81, 80, 52, 83, 76, 68),
            p("psg", "Khvicha Kvaratskhelia", LW, 89, 90, 48, 85, 85, 76),
            p("psg", "Bradley Barcola", LW, 85, 86, 44, 80, 82, 74),
            p("psg", "Désiré Doué", RW, 84, 85, 48, 82, 80, 74),
            p("psg", "Ousmane Dembélé", ST, 89, 91, 40, 86, 85, 72),
            p("psg", "Gonçalo Ramos", ST, 81, 82, 46, 72, 82, 80),
            p("psg", "Illia Zabarnyi", CB, 82, 46, 83, 72, 38, 84),
            p("psg", "Lucas Beraldo", CB, 79, 48, 79, 76, 42, 78),
            p("psg", "Senny Mayulu", CM, 76, 72, 66, 76, 70, 73),
            p("psg", "Ibrahim Mbaye", RW, 73, 76, 38, 68, 70, 68),
            p("psg", "Presnel Kimpembe", CB, 78, 44, 79, 68, 36, 81)
        ))

        // BAYERN MUNICH
        addAll(listOf(
            p("bayern", "Manuel Neuer", GK, 85, 22, 26, 84, 18, 76, 86),
            p("bayern", "Jonas Urbig", GK, 77, 16, 22, 70, 14, 73, 78),
            p("bayern", "Dayot Upamecano", CB, 85, 48, 86, 76, 40, 86),
            p("bayern", "Jonathan Tah", CB, 85, 48, 86, 74, 42, 88),
            p("bayern", "Kim Min-jae", CB, 83, 46, 84, 72, 40, 86),
            p("bayern", "Alphonso Davies", LB, 84, 80, 78, 78, 66, 82),
            p("bayern", "Konrad Laimer", RB, 81, 70, 80, 76, 64, 83),
            p("bayern", "Joshua Kimmich", DM, 88, 76, 80, 91, 74, 78),
            p("bayern", "Aleksandar Pavlović", DM, 82, 70, 78, 84, 68, 77),
            p("bayern", "Leon Goretzka", CM, 81, 74, 76, 78, 76, 84),
            p("bayern", "Jamal Musiala", AM, 90, 91, 56, 88, 85, 72),
            p("bayern", "Michael Olise", RW, 87, 88, 46, 88, 84, 72),
            p("bayern", "Luis Díaz", LW, 85, 86, 52, 79, 82, 78),
            p("bayern", "Serge Gnabry", RW, 81, 82, 46, 78, 81, 74),
            p("bayern", "Lennart Karl", AM, 76, 77, 42, 76, 74, 66),
            p("bayern", "Harry Kane", ST, 91, 91, 48, 85, 94, 84),
            p("bayern", "Nicolas Jackson", ST, 81, 82, 42, 74, 80, 82),
            p("bayern", "Josip Stanišić", RB, 80, 60, 81, 74, 52, 80),
            p("bayern", "Raphaël Guerreiro", LB, 80, 76, 72, 83, 72, 70),
            p("bayern", "Hiroki Ito", CB, 79, 48, 80, 74, 42, 80),
            p("bayern", "Sacha Boey", RB, 78, 66, 77, 70, 52, 79),
            p("bayern", "Tom Bischof", CM, 77, 72, 66, 79, 70, 72)
        ))

        // INTER MILAN
        addAll(listOf(
            p("inter", "Yann Sommer", GK, 85, 18, 24, 76, 16, 72, 86),
            p("inter", "Josep Martínez", GK, 78, 16, 22, 68, 14, 74, 79),
            p("inter", "Alessandro Bastoni", CB, 88, 62, 88, 86, 50, 84),
            p("inter", "Manuel Akanji", CB, 84, 52, 84, 80, 44, 82),
            p("inter", "Stefan de Vrij", CB, 82, 46, 83, 74, 42, 80),
            p("inter", "Yann Bisseck", CB, 80, 56, 80, 72, 50, 86),
            p("inter", "Federico Dimarco", LB, 86, 82, 76, 87, 78, 76),
            p("inter", "Denzel Dumfries", RB, 83, 76, 78, 74, 66, 86),
            p("inter", "Hakan Çalhanoğlu", DM, 86, 76, 74, 90, 82, 74),
            p("inter", "Nicolò Barella", CM, 88, 80, 78, 87, 76, 82),
            p("inter", "Henrikh Mkhitaryan", CM, 81, 78, 66, 83, 75, 72),
            p("inter", "Petar Sučić", CM, 80, 74, 72, 80, 72, 78),
            p("inter", "Davide Frattesi", CM, 82, 80, 68, 76, 78, 80),
            p("inter", "Piotr Zieliński", AM, 82, 80, 60, 84, 78, 70),
            p("inter", "Lautaro Martínez", ST, 89, 90, 50, 78, 90, 84),
            p("inter", "Marcus Thuram", ST, 86, 87, 46, 78, 85, 86),
            p("inter", "Francesco Pio Esposito", ST, 78, 79, 40, 68, 78, 82),
            p("inter", "Francesco Acerbi", CB, 82, 44, 84, 70, 40, 82),
            p("inter", "Carlos Augusto", LB, 80, 74, 78, 76, 66, 82),
            p("inter", "Matteo Darmian", RB, 79, 64, 80, 72, 54, 76),
            p("inter", "Luis Henrique", RW, 80, 81, 56, 75, 76, 79),
            p("inter", "Ange-Yoan Bonny", ST, 78, 79, 40, 70, 78, 83)
        ))

        // ATLÉTICO MADRID
        addAll(listOf(
            p("atletico", "Jan Oblak", GK, 87, 18, 26, 66, 16, 78, 88),
            p("atletico", "Juan Musso", GK, 79, 16, 22, 62, 14, 74, 80),
            p("atletico", "Robin Le Normand", CB, 83, 44, 84, 72, 38, 83),
            p("atletico", "José María Giménez", CB, 83, 46, 85, 68, 42, 84),
            p("atletico", "Dávid Hancko", CB, 83, 56, 83, 78, 52, 82),
            p("atletico", "Marcos Llorente", RB, 83, 78, 76, 78, 72, 86),
            p("atletico", "Matteo Ruggeri", LB, 79, 72, 75, 76, 58, 78),
            p("atletico", "Johnny Cardoso", DM, 80, 62, 80, 76, 58, 82),
            p("atletico", "Pablo Barrios", CM, 82, 74, 74, 83, 70, 76),
            p("atletico", "Koke", CM, 80, 68, 74, 84, 64, 72),
            p("atletico", "Álex Baena", AM, 84, 83, 56, 87, 79, 72),
            p("atletico", "Giuliano Simeone", RW, 80, 80, 62, 74, 76, 82),
            p("atletico", "Thiago Almada", AM, 81, 82, 46, 83, 78, 68),
            p("atletico", "Julián Álvarez", ST, 88, 89, 54, 83, 88, 80),
            p("atletico", "Alexander Sørloth", ST, 83, 84, 42, 72, 85, 88),
            p("atletico", "Antoine Griezmann", ST, 83, 83, 58, 84, 82, 72),
            p("atletico", "Conor Gallagher", CM, 81, 74, 78, 76, 72, 85),
            p("atletico", "Clément Lenglet", CB, 79, 44, 80, 74, 38, 79),
            p("atletico", "Nahuel Molina", RB, 79, 72, 76, 75, 62, 79),
            p("atletico", "Javi Galán", LB, 77, 68, 74, 73, 54, 76)
        ))

        // BORUSSIA DORTMUND
        addAll(listOf(
            p("dortmund", "Gregor Kobel", GK, 86, 18, 24, 68, 16, 78, 87),
            p("dortmund", "Alexander Meyer", GK, 75, 16, 22, 62, 14, 72, 76),
            p("dortmund", "Nico Schlotterbeck", CB, 85, 52, 85, 80, 44, 83),
            p("dortmund", "Waldemar Anton", CB, 81, 44, 82, 72, 38, 82),
            p("dortmund", "Emre Can", CB, 79, 56, 80, 74, 58, 84),
            p("dortmund", "Julian Ryerson", RB, 80, 70, 79, 74, 56, 82),
            p("dortmund", "Daniel Svensson", LB, 79, 72, 76, 76, 58, 78),
            p("dortmund", "Felix Nmecha", CM, 81, 74, 74, 80, 74, 83),
            p("dortmund", "Pascal Groß", CM, 80, 72, 68, 84, 72, 72),
            p("dortmund", "Jobe Bellingham", CM, 79, 74, 72, 78, 72, 80),
            p("dortmund", "Marcel Sabitzer", CM, 80, 74, 72, 80, 76, 78),
            p("dortmund", "Julian Brandt", AM, 83, 82, 50, 85, 78, 70),
            p("dortmund", "Karim Adeyemi", RW, 81, 83, 46, 74, 79, 78),
            p("dortmund", "Maximilian Beier", LW, 80, 82, 44, 74, 80, 76),
            p("dortmund", "Serhou Guirassy", ST, 86, 87, 42, 74, 88, 85),
            p("dortmund", "Fábio Silva", ST, 77, 78, 38, 68, 78, 78),
            p("dortmund", "Niklas Süle", CB, 80, 44, 81, 70, 42, 88),
            p("dortmund", "Ramy Bensebaini", LB, 79, 68, 78, 73, 62, 81),
            p("dortmund", "Yan Couto", RB, 79, 76, 72, 78, 60, 74),
            p("dortmund", "Carney Chukwuemeka", CM, 77, 74, 62, 76, 70, 78)
        ))

        // AS ROMA
        addAll(listOf(
            p("as_roma", "Mile Svilar", GK, 83, 18, 24, 66, 16, 75, 84),
            p("as_roma", "Evan Ndicka", CB, 82, 46, 83, 72, 40, 84),
            p("as_roma", "Gianluca Mancini", CB, 81, 50, 82, 70, 46, 82),
            p("as_roma", "Mario Hermoso", CB, 79, 50, 80, 76, 44, 78),
            p("as_roma", "Zeki Çelik", RB, 78, 66, 78, 72, 52, 78),
            p("as_roma", "Angeliño", LB, 80, 74, 74, 82, 64, 72),
            p("as_roma", "Manu Koné", DM, 82, 70, 80, 79, 66, 84),
            p("as_roma", "Bryan Cristante", CM, 79, 68, 77, 78, 66, 80),
            p("as_roma", "Lorenzo Pellegrini", AM, 81, 80, 62, 83, 78, 72),
            p("as_roma", "Matías Soulé", RW, 81, 82, 48, 80, 79, 68),
            p("as_roma", "Stephan El Shaarawy", LW, 78, 79, 50, 76, 76, 70),
            p("as_roma", "Paulo Dybala", AM, 84, 86, 40, 86, 86, 66),
            p("as_roma", "Artem Dovbyk", ST, 82, 83, 40, 70, 84, 86),
            p("as_roma", "Evan Ferguson", ST, 79, 80, 40, 68, 80, 82)
        ))

        // SPORTING CP
        addAll(listOf(
            p("sporting_cp", "Rui Silva", GK, 80, 18, 24, 64, 16, 74, 81),
            p("sporting_cp", "Gonçalo Inácio", CB, 83, 52, 83, 81, 44, 80),
            p("sporting_cp", "Ousmane Diomande", CB, 82, 46, 83, 74, 40, 86),
            p("sporting_cp", "Zeno Debast", CB, 79, 50, 79, 78, 44, 78),
            p("sporting_cp", "Iván Fresneda", RB, 77, 68, 76, 72, 54, 76),
            p("sporting_cp", "Maximiliano Araújo", LB, 79, 76, 73, 75, 68, 78),
            p("sporting_cp", "Morten Hjulmand", DM, 83, 64, 83, 81, 62, 84),
            p("sporting_cp", "Hidemasa Morita", CM, 80, 72, 74, 81, 68, 76),
            p("sporting_cp", "Daniel Bragança", CM, 79, 74, 66, 82, 70, 68),
            p("sporting_cp", "Pedro Gonçalves", AM, 84, 85, 56, 84, 83, 72),
            p("sporting_cp", "Francisco Trincão", RW, 83, 84, 46, 82, 80, 72),
            p("sporting_cp", "Geny Catamo", RW, 79, 80, 56, 75, 75, 73),
            p("sporting_cp", "Luis Suárez", ST, 81, 82, 42, 72, 82, 81),
            p("sporting_cp", "Fotis Ioannidis", ST, 79, 80, 42, 71, 80, 83)
        ))

        // FC PORTO
        addAll(listOf(
            p("porto", "Diogo Costa", GK, 85, 20, 26, 76, 18, 76, 86),
            p("porto", "Jan Bednarek", CB, 79, 44, 80, 66, 38, 82),
            p("porto", "Nehuén Pérez", CB, 79, 46, 80, 70, 40, 81),
            p("porto", "Martim Fernandes", RB, 78, 72, 75, 76, 58, 74),
            p("porto", "Francisco Moura", LB, 78, 72, 74, 77, 58, 75),
            p("porto", "Alan Varela", DM, 82, 66, 81, 82, 62, 80),
            p("porto", "Victor Froholdt", CM, 79, 74, 72, 78, 70, 79),
            p("porto", "Gabri Veiga", AM, 81, 80, 58, 80, 78, 74),
            p("porto", "Rodrigo Mora", AM, 80, 82, 40, 81, 77, 64),
            p("porto", "Pepê", RW, 81, 82, 54, 79, 77, 74),
            p("porto", "Borja Sainz", LW, 80, 81, 46, 75, 79, 74),
            p("porto", "William Gomes", LW, 76, 78, 40, 73, 73, 70),
            p("porto", "Samu Aghehowa", ST, 83, 84, 40, 68, 84, 88),
            p("porto", "Deniz Gül", ST, 76, 77, 38, 66, 77, 81)
        ))

        // REAL BETIS
        addAll(listOf(
            p("real_betis", "Álvaro Valles", GK, 79, 16, 22, 68, 14, 74, 80),
            p("real_betis", "Diego Llorente", CB, 80, 46, 81, 72, 40, 80),
            p("real_betis", "Natan", CB, 79, 44, 80, 68, 38, 83),
            p("real_betis", "Héctor Bellerín", RB, 77, 66, 75, 73, 52, 74),
            p("real_betis", "Romain Perraud", LB, 77, 68, 75, 73, 56, 76),
            p("real_betis", "Marc Roca", DM, 79, 64, 78, 80, 60, 78),
            p("real_betis", "Pablo Fornals", CM, 80, 78, 62, 81, 75, 74),
            p("real_betis", "Giovani Lo Celso", AM, 83, 82, 58, 85, 79, 72),
            p("real_betis", "Isco", AM, 84, 84, 52, 87, 79, 68),
            p("real_betis", "Antony", RW, 81, 82, 46, 79, 78, 72),
            p("real_betis", "Abde Ezzalzouli", LW, 79, 81, 44, 73, 76, 74),
            p("real_betis", "Cucho Hernández", ST, 80, 81, 46, 74, 81, 78),
            p("real_betis", "Cédric Bakambu", ST, 77, 78, 40, 68, 78, 78)
        ))

        // PSV EINDHOVEN
        addAll(listOf(
            p("psv", "Matej Kovář", GK, 79, 16, 22, 68, 14, 74, 80),
            p("psv", "Ryan Flamingo", CB, 78, 46, 79, 72, 40, 80),
            p("psv", "Yarek Gasiorowski", CB, 77, 44, 78, 72, 38, 80),
            p("psv", "Sergiño Dest", RB, 80, 76, 72, 78, 64, 76),
            p("psv", "Mauro Júnior", LB, 77, 68, 75, 75, 56, 74),
            p("psv", "Jerdy Schouten", DM, 81, 64, 80, 83, 60, 78),
            p("psv", "Joey Veerman", CM, 82, 74, 68, 87, 74, 72),
            p("psv", "Ismael Saibari", CM, 80, 78, 66, 78, 75, 80),
            p("psv", "Guus Til", AM, 79, 79, 60, 76, 78, 78),
            p("psv", "Ivan Perišić", LW, 79, 79, 58, 79, 77, 76),
            p("psv", "Dennis Man", RW, 79, 80, 44, 76, 78, 72),
            p("psv", "Ricardo Pepi", ST, 80, 81, 40, 70, 82, 79),
            p("psv", "Alassane Pléa", ST, 78, 79, 44, 74, 79, 76)
        ))

        // FEYENOORD
        addAll(listOf(
            p("feyenoord", "Timon Wellenreuther", GK, 78, 16, 22, 66, 14, 74, 79),
            p("feyenoord", "Tsuyoshi Watanabe", CB, 78, 44, 79, 68, 38, 80),
            p("feyenoord", "Anel Ahmedhodžić", CB, 78, 46, 79, 70, 42, 82),
            p("feyenoord", "Givairo Read", RB, 77, 70, 74, 74, 54, 74),
            p("feyenoord", "Jordan Bos", LB, 76, 70, 73, 73, 56, 75),
            p("feyenoord", "Quinten Timber", CM, 81, 76, 74, 80, 74, 80),
            p("feyenoord", "In-beom Hwang", CM, 80, 74, 70, 82, 74, 74),
            p("feyenoord", "Sem Steijn", AM, 80, 81, 52, 78, 81, 74),
            p("feyenoord", "Jakub Moder", CM, 78, 72, 72, 78, 70, 78),
            p("feyenoord", "Anis Hadj Moussa", RW, 79, 80, 42, 75, 76, 68),
            p("feyenoord", "Igor Paixão", LW, 80, 81, 48, 76, 78, 74),
            p("feyenoord", "Ayase Ueda", ST, 79, 80, 42, 68, 81, 78)
        ))

        // LOSC LILLE
        addAll(listOf(
            p("lille", "Berke Özer", GK, 78, 16, 22, 62, 14, 74, 79),
            p("lille", "Alexsandro", CB, 80, 46, 81, 72, 42, 83),
            p("lille", "Chancel Mbemba", CB, 79, 48, 80, 68, 42, 84),
            p("lille", "Thomas Meunier", RB, 77, 68, 75, 74, 58, 80),
            p("lille", "Romain Perraud Jr", LB, 76, 68, 74, 74, 54, 76).copy(fullName = "Ismaily", id = "lille_ismaily"),
            p("lille", "Benjamin André", DM, 80, 62, 81, 76, 56, 80),
            p("lille", "Ayyoub Bouaddi", CM, 78, 70, 72, 80, 66, 76),
            p("lille", "Hákon Arnar Haraldsson", AM, 79, 78, 56, 79, 74, 74),
            p("lille", "Ngal'ayel Mukau", CM, 77, 70, 74, 74, 66, 78),
            p("lille", "Edon Zhegrova", RW, 81, 82, 42, 79, 79, 70),
            p("lille", "Osame Sahraoui", LW, 78, 79, 42, 75, 74, 70),
            p("lille", "Olivier Giroud", ST, 78, 78, 48, 70, 80, 82),
            p("lille", "Hamza Igamane", ST, 78, 79, 42, 70, 78, 78)
        ))

        // NAPOLI
        addAll(listOf(
            p("napoli", "Alex Meret", GK, 82, 18, 24, 64, 16, 74, 83),
            p("napoli", "Alessandro Buongiorno", CB, 84, 46, 85, 74, 40, 85),
            p("napoli", "Amir Rrahmani", CB, 81, 46, 82, 72, 42, 82),
            p("napoli", "Giovanni Di Lorenzo", RB, 82, 72, 81, 78, 60, 81),
            p("napoli", "Mathías Olivera", LB, 80, 68, 79, 74, 54, 80),
            p("napoli", "Stanislav Lobotka", DM, 84, 68, 78, 86, 62, 74),
            p("napoli", "André-Frank Zambo Anguissa", CM, 83, 74, 80, 78, 72, 86),
            p("napoli", "Scott McTominay", CM, 85, 82, 74, 78, 83, 86),
            p("napoli", "Kevin De Bruyne", AM, 87, 84, 60, 93, 84, 72),
            p("napoli", "Matteo Politano", RW, 81, 80, 56, 79, 77, 70),
            p("napoli", "David Neres", LW, 82, 83, 44, 80, 78, 70),
            p("napoli", "Noa Lang", LW, 80, 81, 44, 77, 77, 72),
            p("napoli", "Romelu Lukaku", ST, 83, 84, 42, 72, 84, 89),
            p("napoli", "Rasmus Højlund", ST, 81, 82, 42, 68, 82, 84)
        ))

        // RB LEIPZIG (Šeško moved to Man Utd, Xavi Simons moved to Tottenham)
        addAll(listOf(
            p("rb_leipzig", "Péter Gulácsi", GK, 82, 18, 24, 66, 16, 74, 83),
            p("rb_leipzig", "Willi Orbán", CB, 82, 48, 83, 70, 44, 83),
            p("rb_leipzig", "Castello Lukeba", CB, 82, 48, 83, 76, 40, 81),
            p("rb_leipzig", "Ridle Baku", RB, 79, 72, 76, 74, 60, 78),
            p("rb_leipzig", "David Raum", LB, 81, 76, 75, 82, 64, 78),
            p("rb_leipzig", "Xaver Schlager", DM, 80, 68, 79, 76, 66, 82),
            p("rb_leipzig", "Nicolas Seiwald", CM, 79, 66, 76, 78, 62, 78),
            p("rb_leipzig", "Christoph Baumgartner", AM, 80, 80, 58, 78, 78, 76),
            p("rb_leipzig", "Johan Bakayoko", RW, 81, 82, 44, 76, 79, 76),
            p("rb_leipzig", "Antonio Nusa", LW, 80, 82, 44, 76, 77, 72),
            p("rb_leipzig", "Rômulo", ST, 79, 80, 40, 68, 80, 84),
            p("rb_leipzig", "Conrad Harder", ST, 78, 79, 40, 66, 79, 82),
            p("rb_leipzig", "Loïs Openda", ST, 83, 85, 42, 72, 83, 82)
        ))

        // VILLARREAL
        addAll(listOf(
            p("villarreal", "Luiz Júnior", GK, 79, 16, 22, 64, 14, 74, 80),
            p("villarreal", "Juan Foyth", RB, 80, 62, 81, 74, 50, 78),
            p("villarreal", "Logan Costa", CB, 79, 44, 80, 68, 38, 83),
            p("villarreal", "Renato Veiga", CB, 80, 56, 80, 76, 52, 83),
            p("villarreal", "Sergi Cardona", LB, 79, 70, 77, 75, 54, 79),
            p("villarreal", "Dani Parejo", CM, 81, 72, 68, 88, 74, 68),
            p("villarreal", "Pape Gueye", DM, 80, 66, 79, 76, 62, 84),
            p("villarreal", "Santi Comesaña", CM, 79, 68, 75, 78, 66, 78),
            p("villarreal", "Alberto Moleiro", AM, 81, 81, 46, 82, 76, 68),
            p("villarreal", "Nicolas Pépé", RW, 80, 81, 42, 76, 79, 74),
            p("villarreal", "Tajon Buchanan", RW, 78, 79, 54, 73, 73, 76),
            p("villarreal", "Ayoze Pérez", ST, 81, 82, 46, 75, 82, 74),
            p("villarreal", "Georges Mikautadze", ST, 81, 82, 40, 74, 82, 74)
        ))

        // CLUB BRUGGE
        addAll(listOf(
            p("club_brugge", "Simon Mignolet", GK, 79, 16, 22, 64, 14, 74, 80),
            p("club_brugge", "Joel Ordóñez", CB, 79, 46, 80, 70, 38, 82),
            p("club_brugge", "Brandon Mechele", CB, 76, 42, 77, 66, 36, 80),
            p("club_brugge", "Joaquin Seys", RB, 77, 70, 74, 73, 56, 76),
            p("club_brugge", "Bjorn Meijer", LB, 77, 68, 75, 73, 56, 78),
            p("club_brugge", "Raphael Onyedika", DM, 79, 64, 79, 76, 60, 82),
            p("club_brugge", "Ardon Jashari", CM, 79, 68, 76, 80, 64, 78),
            p("club_brugge", "Hans Vanaken", AM, 81, 79, 58, 83, 78, 76),
            p("club_brugge", "Christos Tzolis", LW, 80, 81, 44, 76, 79, 74),
            p("club_brugge", "Hugo Vetlesen", CM, 76, 72, 66, 76, 68, 74),
            p("club_brugge", "Gustaf Nilsson", ST, 77, 78, 40, 66, 78, 85),
            p("club_brugge", "Nicolò Tresoldi", ST, 76, 77, 38, 66, 77, 78)
        ))

        // GALATASARAY
        addAll(listOf(
            p("galatasaray", "Uğurcan Çakır", GK, 80, 16, 22, 64, 14, 74, 81),
            p("galatasaray", "Davinson Sánchez", CB, 82, 46, 83, 70, 40, 85),
            p("galatasaray", "Abdülkerim Bardakcı", CB, 79, 48, 80, 72, 44, 82),
            p("galatasaray", "Eren Elmalı", LB, 77, 68, 75, 72, 54, 76),
            p("galatasaray", "Lucas Torreira", DM, 82, 66, 83, 78, 62, 78),
            p("galatasaray", "Mario Lemina", CM, 79, 68, 78, 75, 64, 82),
            p("galatasaray", "Gabriel Sara", CM, 81, 78, 68, 83, 76, 76),
            p("galatasaray", "Leroy Sané", RW, 83, 84, 44, 79, 82, 74),
            p("galatasaray", "Barış Alper Yılmaz", LW, 80, 81, 56, 72, 77, 86),
            p("galatasaray", "Yunus Akgün", RW, 79, 80, 48, 77, 76, 70),
            p("galatasaray", "Victor Osimhen", ST, 88, 90, 44, 70, 89, 88),
            p("galatasaray", "Mauro Icardi", ST, 81, 82, 40, 70, 84, 78)
        ))

        // FENERBAHÇE
        addAll(listOf(
            p("fenerbahce", "Ederson", GK, 85, 22, 26, 88, 20, 74, 85),
            p("fenerbahce", "Milan Škriniar", CB, 83, 46, 84, 72, 40, 85),
            p("fenerbahce", "Çağlar Söyüncü", CB, 78, 44, 79, 66, 38, 82),
            p("fenerbahce", "Nélson Semedo", RB, 79, 72, 76, 74, 58, 78),
            p("fenerbahce", "Jayden Oosterwolde", LB, 79, 70, 77, 72, 56, 84),
            p("fenerbahce", "İsmail Yüksek", DM, 79, 64, 79, 76, 60, 80),
            p("fenerbahce", "Fred", CM, 81, 74, 76, 80, 68, 78),
            p("fenerbahce", "Sebastian Szymański", AM, 80, 79, 58, 80, 77, 72),
            p("fenerbahce", "Marco Asensio", RW, 81, 81, 44, 82, 81, 70),
            p("fenerbahce", "İrfan Can Kahveci", RW, 79, 78, 52, 81, 76, 72),
            p("fenerbahce", "Youssef En-Nesyri", ST, 82, 83, 42, 66, 83, 84),
            p("fenerbahce", "Jhon Durán", ST, 81, 82, 42, 68, 83, 85)
        ))

        // SHAKHTAR DONETSK
        addAll(listOf(
            p("shakhtar", "Dmytro Riznyk", GK, 78, 16, 22, 66, 14, 74, 79),
            p("shakhtar", "Mykola Matviyenko", CB, 79, 48, 79, 76, 40, 78),
            p("shakhtar", "Valeriy Bondar", CB, 76, 44, 77, 68, 36, 79),
            p("shakhtar", "Yukhym Konoplia", RB, 76, 68, 74, 72, 56, 76),
            p("shakhtar", "Pedro Henrique", LB, 75, 68, 72, 72, 54, 74),
            p("shakhtar", "Taras Stepanenko", DM, 76, 56, 78, 72, 52, 78),
            p("shakhtar", "Artem Bondarenko", CM, 78, 74, 68, 79, 72, 72),
            p("shakhtar", "Heorhiy Sudakov", AM, 81, 81, 56, 83, 77, 70),
            p("shakhtar", "Alisson Santana", RW, 77, 78, 42, 74, 73, 70),
            p("shakhtar", "Eguinaldo", LW, 76, 77, 40, 71, 74, 74),
            p("shakhtar", "Lassina Traoré", ST, 77, 78, 38, 66, 78, 84),
            p("shakhtar", "Kauã Elias", ST, 76, 77, 38, 68, 77, 76)
        ))
    }
}
