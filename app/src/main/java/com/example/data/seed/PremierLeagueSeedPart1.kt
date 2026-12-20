package com.example.data.seed

import com.example.data.model.ClubEntity
import com.example.data.model.PlayerEntity
import com.example.data.model.Position.*
import com.example.data.model.TacticalStyle.*

object PremierLeagueSeedPart1 {

    val clubs: List<ClubEntity> = listOf(
        club("arsenal", "Arsenal", "ARS", "England", "PL", 93, 90, 91, 92, POSSESSION, "#EF4444", inPL = true, inUCL = true),
        club("aston_villa", "Aston Villa", "AVL", "England", "PL", 86, 84, 84, 82, HIGH_PRESS, "#991B1B", inPL = true, inUCL = true),
        club("bournemouth", "AFC Bournemouth", "BOU", "England", "PL", 80, 79, 78, 78, HIGH_PRESS, "#DC2626", inPL = true, inUEL = true),
        club("brentford", "Brentford", "BRE", "England", "PL", 79, 78, 77, 77, COUNTER, "#DC2626", inPL = true),
        club("brighton", "Brighton & Hove Albion", "BHA", "England", "PL", 82, 81, 82, 79, POSSESSION, "#0284C7", inPL = true, inUECL = true),
        club("chelsea", "Chelsea FC", "CHE", "England", "PL", 88, 86, 85, 84, POSSESSION, "#3B82F6", isUser = true, inPL = true),
        club("coventry", "Coventry City", "COV", "England", "PL", 73, 73, 72, 71, BALANCED, "#38BDF8", inPL = true),
        club("crystal_palace", "Crystal Palace", "CRY", "England", "PL", 80, 79, 78, 79, COUNTER, "#2563EB", inPL = true, inUEL = true),
        club("everton", "Everton", "EVE", "England", "PL", 78, 75, 76, 79, COUNTER, "#1D4ED8", inPL = true),
        club("fulham", "Fulham", "FUL", "England", "PL", 79, 78, 78, 78, BALANCED, "#E2E8F0", inPL = true)
    )

    val players: List<PlayerEntity> = buildList {
        // ARSENAL (2026/27 UCL + PL Champions)
        addAll(listOf(
            p("arsenal", "David Raya", GK, 86, 22, 30, 74, 20, 74, 87),
            p("arsenal", "Kepa Arrizabalaga", GK, 79, 18, 25, 68, 16, 70, 80),
            p("arsenal", "William Saliba", CB, 89, 52, 91, 78, 42, 86),
            p("arsenal", "Gabriel Magalhães", CB, 88, 56, 89, 74, 52, 88),
            p("arsenal", "Riccardo Calafiori", CB, 82, 66, 82, 79, 60, 80),
            p("arsenal", "Jurriën Timber", RB, 84, 70, 84, 80, 58, 82),
            p("arsenal", "Ben White", RB, 83, 68, 82, 80, 55, 79),
            p("arsenal", "Myles Lewis-Skelly", LB, 80, 68, 79, 80, 60, 78),
            p("arsenal", "Piero Hincapié", LB, 82, 62, 83, 76, 50, 82),
            p("arsenal", "Declan Rice", DM, 89, 74, 87, 85, 72, 89),
            p("arsenal", "Martín Zubimendi", DM, 86, 68, 82, 87, 64, 79),
            p("arsenal", "Martin Ødegaard", AM, 89, 85, 62, 92, 82, 74),
            p("arsenal", "Mikel Merino", CM, 83, 76, 77, 81, 76, 84),
            p("arsenal", "Ethan Nwaneri", AM, 79, 80, 48, 79, 78, 69),
            p("arsenal", "Eberechi Eze", AM, 85, 86, 50, 84, 82, 74),
            p("arsenal", "Bukayo Saka", RW, 90, 90, 60, 87, 86, 78),
            p("arsenal", "Gabriel Martinelli", LW, 84, 85, 52, 78, 82, 79),
            p("arsenal", "Leandro Trossard", LW, 83, 84, 48, 82, 82, 70),
            p("arsenal", "Viktor Gyökeres", ST, 88, 90, 42, 74, 90, 90),
            p("arsenal", "Kai Havertz", ST, 84, 83, 58, 80, 82, 84),
            p("arsenal", "Noni Madueke", RW, 81, 82, 42, 76, 78, 74),
            p("arsenal", "Gabriel Jesus", ST, 80, 82, 48, 77, 79, 74),
            p("arsenal", "Cristhian Mosquera", CB, 79, 44, 80, 72, 38, 82),
            p("arsenal", "Tommy Setford", GK, 71, 14, 18, 60, 12, 70, 72)
        ))

        // ASTON VILLA (Emiliano Martínez moved to Chelsea per verified 2026/27 list)
        addAll(listOf(
            p("aston_villa", "Marco Bizot", GK, 79, 18, 26, 64, 16, 74, 80),
            p("aston_villa", "Robin Olsen", GK, 76, 16, 24, 60, 15, 76, 77),
            p("aston_villa", "Ezri Konsa", CB, 83, 46, 84, 73, 40, 81),
            p("aston_villa", "Pau Torres", CB, 83, 50, 82, 82, 42, 78),
            p("aston_villa", "Tyrone Mings", CB, 79, 44, 80, 68, 38, 86),
            p("aston_villa", "Matty Cash", RB, 80, 72, 78, 75, 62, 80),
            p("aston_villa", "Lucas Digne", LB, 80, 70, 77, 82, 60, 76),
            p("aston_villa", "Ian Maatsen", LB, 80, 76, 74, 79, 66, 73),
            p("aston_villa", "Boubacar Kamara", DM, 83, 62, 83, 81, 56, 82),
            p("aston_villa", "Amadou Onana", DM, 82, 66, 81, 76, 64, 88),
            p("aston_villa", "Youri Tielemans", CM, 84, 76, 68, 87, 78, 74),
            p("aston_villa", "John McGinn", CM, 81, 75, 74, 79, 74, 82),
            p("aston_villa", "Jacob Ramsey", AM, 80, 79, 60, 78, 75, 76),
            p("aston_villa", "Emiliano Buendía", AM, 79, 78, 52, 81, 74, 70),
            p("aston_villa", "Leon Bailey", RW, 81, 82, 40, 76, 78, 76),
            p("aston_villa", "Donyell Malen", RW, 82, 83, 44, 75, 82, 77),
            p("aston_villa", "Ollie Watkins", ST, 85, 86, 48, 76, 85, 83),
            p("aston_villa", "Evann Guessand", ST, 78, 79, 44, 71, 77, 82)
        ))

        // AFC BOURNEMOUTH
        addAll(listOf(
            p("bournemouth", "Đorđe Petrović", GK, 80, 18, 24, 65, 16, 76, 81),
            p("bournemouth", "Mark Travers", GK, 75, 16, 22, 60, 14, 72, 76),
            p("bournemouth", "Marcos Senesi", CB, 80, 48, 81, 72, 42, 81),
            p("bournemouth", "Bafodé Diakité", CB, 79, 52, 80, 70, 44, 82),
            p("bournemouth", "Adrien Truffert", LB, 79, 72, 75, 77, 60, 76),
            p("bournemouth", "Adam Smith", RB, 75, 62, 75, 70, 50, 75),
            p("bournemouth", "Julián Araujo", RB, 76, 68, 73, 72, 54, 78),
            p("bournemouth", "Tyler Adams", DM, 80, 62, 81, 77, 52, 82),
            p("bournemouth", "Lewis Cook", CM, 79, 64, 76, 79, 58, 78),
            p("bournemouth", "Ryan Christie", CM, 79, 74, 70, 79, 70, 78),
            p("bournemouth", "Alex Scott", CM, 78, 73, 66, 78, 69, 74),
            p("bournemouth", "Justin Kluivert", AM, 81, 82, 46, 78, 81, 72),
            p("bournemouth", "Marcus Tavernier", LW, 79, 78, 56, 76, 74, 78),
            p("bournemouth", "Antoine Semenyo", RW, 82, 83, 52, 75, 81, 84),
            p("bournemouth", "David Brooks", RW, 76, 76, 44, 77, 72, 66),
            p("bournemouth", "Evanilson", ST, 81, 82, 42, 72, 82, 80),
            p("bournemouth", "Enes Ünal", ST, 77, 77, 40, 70, 78, 80)
        ))

        // BRENTFORD
        addAll(listOf(
            p("brentford", "Caoimhín Kelleher", GK, 81, 18, 24, 72, 16, 73, 82),
            p("brentford", "Hákon Valdimarsson", GK, 75, 16, 22, 62, 14, 75, 76),
            p("brentford", "Nathan Collins", CB, 80, 48, 81, 70, 44, 83),
            p("brentford", "Sepp van den Berg", CB, 78, 46, 79, 68, 40, 81),
            p("brentford", "Ethan Pinnock", CB, 78, 44, 79, 64, 42, 85),
            p("brentford", "Michael Kayode", RB, 77, 68, 75, 71, 52, 81),
            p("brentford", "Rico Henry", LB, 78, 70, 76, 73, 54, 79),
            p("brentford", "Aaron Hickey", RB, 77, 66, 75, 74, 56, 75),
            p("brentford", "Christian Nørgaard", DM, 79, 60, 80, 76, 56, 82),
            p("brentford", "Vitaly Janelt", CM, 78, 66, 77, 76, 62, 80),
            p("brentford", "Mathias Jensen", CM, 78, 70, 66, 81, 68, 72),
            p("brentford", "Yehor Yarmolyuk", CM, 75, 68, 70, 74, 62, 76),
            p("brentford", "Mikkel Damsgaard", AM, 80, 79, 52, 83, 74, 68),
            p("brentford", "Fábio Carvalho", AM, 77, 77, 46, 77, 73, 66),
            p("brentford", "Kevin Schade", LW, 79, 80, 44, 71, 77, 81),
            p("brentford", "Keane Lewis-Potter", LW, 77, 77, 50, 73, 73, 75),
            p("brentford", "Igor Thiago", ST, 80, 81, 42, 68, 81, 86),
            p("brentford", "Dango Ouattara", RW, 78, 78, 52, 72, 74, 79)
        ))

        // BRIGHTON & HOVE ALBION
        addAll(listOf(
            p("brighton", "Bart Verbruggen", GK, 82, 20, 26, 74, 18, 76, 83),
            p("brighton", "Jason Steele", GK, 74, 16, 22, 70, 14, 68, 75),
            p("brighton", "Jan Paul van Hecke", CB, 81, 48, 82, 76, 40, 82),
            p("brighton", "Lewis Dunk", CB, 80, 48, 81, 76, 46, 83),
            p("brighton", "Olivier Boscagli", CB, 79, 54, 78, 80, 48, 76),
            p("brighton", "Ferdi Kadıoğlu", LB, 80, 76, 75, 79, 68, 78),
            p("brighton", "Maxim De Cuyper", LB, 79, 76, 73, 80, 68, 76),
            p("brighton", "Joël Veltman", RB, 78, 60, 79, 74, 48, 78),
            p("brighton", "Mats Wieffer", DM, 80, 64, 79, 78, 60, 82),
            p("brighton", "Yasin Ayari", CM, 78, 72, 68, 79, 66, 75),
            p("brighton", "Matt O'Riley", CM, 79, 76, 65, 81, 74, 76),
            p("brighton", "Jack Hinshelwood", CM, 77, 70, 73, 75, 64, 76),
            p("brighton", "Georginio Rutter", AM, 81, 82, 48, 79, 78, 79),
            p("brighton", "Brajan Gruda", AM, 78, 79, 44, 78, 73, 72),
            p("brighton", "Kaoru Mitoma", LW, 83, 84, 54, 80, 80, 74),
            p("brighton", "Yankuba Minteh", RW, 80, 82, 48, 73, 77, 79),
            p("brighton", "Simon Adingra", LW, 78, 79, 46, 74, 75, 73),
            p("brighton", "Stefanos Tzimas", ST, 76, 77, 36, 66, 77, 78)
        ))

        // CHELSEA FC — USER-CONTROLLED CLUB (NOTE: Enzo Fernández is at Manchester City per custom instruction!)
        addAll(listOf(
            p("chelsea", "Emiliano Martínez", GK, 86, 20, 28, 72, 18, 79, 87),
            p("chelsea", "Mike Penders", GK, 76, 16, 22, 66, 14, 76, 77),
            p("chelsea", "Teddy Sharman-Lowe", GK, 71, 14, 20, 58, 14, 72, 72),
            p("chelsea", "Gabriel Slonina", GK, 72, 16, 22, 60, 14, 74, 73),
            p("chelsea", "Wesley Fofana", CB, 83, 46, 84, 73, 38, 84),
            p("chelsea", "Maxence Lacroix", CB, 82, 48, 83, 72, 40, 84),
            p("chelsea", "Levi Colwill", CB, 83, 52, 83, 80, 44, 82),
            p("chelsea", "Jorrel Hato", CB, 81, 62, 80, 80, 50, 79),
            p("chelsea", "Aaron Anselmino", CB, 75, 42, 76, 68, 36, 78),
            p("chelsea", "Josh Acheampong", CB, 75, 58, 75, 72, 46, 77),
            p("chelsea", "Reece James", RB, 85, 76, 83, 84, 74, 83),
            p("chelsea", "Malo Gusto", RB, 81, 74, 78, 78, 58, 80),
            p("chelsea", "Marco Palestra", RB, 75, 68, 72, 72, 54, 75),
            p("chelsea", "Pep Chavarría", LB, 77, 70, 75, 74, 58, 76),
            p("chelsea", "Moisés Caicedo", DM, 87, 70, 86, 84, 64, 86),
            p("chelsea", "Roméo Lavia", DM, 81, 64, 80, 82, 58, 78),
            p("chelsea", "Jordan Henderson", CM, 78, 66, 76, 80, 62, 75),
            p("chelsea", "Valentín Barco", CM, 78, 74, 68, 80, 68, 71),
            p("chelsea", "Mahdi Nicoll-Jazuli", CM, 70, 66, 62, 72, 60, 66),
            p("chelsea", "Cole Palmer", AM, 89, 89, 52, 88, 88, 74),
            p("chelsea", "Morgan Rogers", AM, 83, 83, 56, 81, 80, 83),
            p("chelsea", "Pedro Neto", RW, 83, 83, 46, 80, 79, 76),
            p("chelsea", "Jamie Gittens", LW, 81, 82, 40, 76, 78, 75),
            p("chelsea", "Geovany Quenda", RW, 80, 81, 50, 78, 76, 75),
            p("chelsea", "Estêvão Willian", RW, 82, 84, 38, 80, 79, 68),
            p("chelsea", "João Pedro", ST, 83, 84, 48, 78, 83, 79),
            p("chelsea", "Emanuel Emegha", ST, 79, 80, 38, 68, 79, 84),
            p("chelsea", "Danny Welbeck", ST, 78, 78, 48, 72, 78, 78)
        ))

        // COVENTRY CITY (Promoted 2026/27)
        addAll(listOf(
            p("coventry", "Oliver Dovin", GK, 73, 14, 20, 60, 14, 72, 74),
            p("coventry", "Brad Collins", GK, 70, 14, 18, 56, 12, 70, 71),
            p("coventry", "Bobby Thomas", CB, 74, 44, 75, 63, 40, 80),
            p("coventry", "Liam Kitching", CB, 73, 42, 74, 64, 36, 79),
            p("coventry", "Luis Binks", CB, 72, 42, 73, 66, 36, 76),
            p("coventry", "Milan van Ewijk", RB, 76, 70, 73, 71, 56, 78),
            p("coventry", "Jake Bidwell", LB, 71, 60, 72, 66, 48, 75),
            p("coventry", "Jay Dasilva", LB, 72, 64, 70, 68, 50, 69),
            p("coventry", "Matt Grimes", DM, 76, 62, 74, 78, 58, 75),
            p("coventry", "Ben Sheaf", DM, 75, 60, 75, 73, 56, 78),
            p("coventry", "Victor Torp", CM, 74, 68, 65, 75, 66, 72),
            p("coventry", "Josh Eccles", CM, 72, 64, 68, 71, 60, 74),
            p("coventry", "Jack Rudoni", AM, 76, 75, 58, 76, 72, 74),
            p("coventry", "Tatsuhiro Sakamoto", RW, 75, 76, 48, 74, 70, 68),
            p("coventry", "Ephron Mason-Clark", LW, 74, 75, 44, 69, 72, 75),
            p("coventry", "Haji Wright", ST, 76, 77, 40, 66, 77, 81),
            p("coventry", "Ellis Simms", ST, 74, 74, 38, 62, 75, 84)
        ))

        // CRYSTAL PALACE (Maxence Lacroix moved to Chelsea)
        addAll(listOf(
            p("crystal_palace", "Dean Henderson", GK, 81, 18, 24, 66, 16, 74, 82),
            p("crystal_palace", "Matt Turner", GK, 75, 16, 22, 60, 14, 73, 76),
            p("crystal_palace", "Marc Guéhi", CB, 83, 46, 84, 75, 40, 81),
            p("crystal_palace", "Chris Richards", CB, 78, 44, 79, 68, 38, 80),
            p("crystal_palace", "Chadi Riad", CB, 76, 44, 77, 68, 36, 78),
            p("crystal_palace", "Daniel Muñoz", RB, 81, 74, 78, 74, 66, 83),
            p("crystal_palace", "Tyrick Mitchell", LB, 79, 66, 79, 72, 52, 80),
            p("crystal_palace", "Borna Sosa", LB, 76, 68, 72, 78, 56, 74),
            p("crystal_palace", "Adam Wharton", DM, 82, 68, 78, 85, 62, 76),
            p("crystal_palace", "Cheick Doucouré", DM, 80, 60, 81, 76, 56, 80),
            p("crystal_palace", "Jefferson Lerma", CM, 78, 62, 79, 72, 58, 82),
            p("crystal_palace", "Will Hughes", CM, 76, 64, 74, 76, 58, 74),
            p("crystal_palace", "Daichi Kamada", AM, 79, 77, 60, 80, 74, 72),
            p("crystal_palace", "Ismaïla Sarr", RW, 80, 81, 44, 74, 78, 79),
            p("crystal_palace", "Yéremy Pino", LW, 79, 79, 48, 76, 74, 70),
            p("crystal_palace", "Jean-Philippe Mateta", ST, 82, 82, 42, 68, 83, 86),
            p("crystal_palace", "Eddie Nketiah", ST, 77, 78, 40, 69, 78, 74)
        ))

        // EVERTON
        addAll(listOf(
            p("everton", "Jordan Pickford", GK, 83, 20, 26, 74, 18, 76, 84),
            p("everton", "Mark Travers Jr", GK, 71, 14, 18, 56, 12, 70, 72).copy(fullName = "Harry Tyrer", id = "everton_harry_tyrer"),
            p("everton", "Jarrad Branthwaite", CB, 83, 46, 84, 72, 40, 86),
            p("everton", "James Tarkowski", CB, 79, 44, 81, 64, 42, 85),
            p("everton", "Jake O'Brien", CB, 77, 46, 78, 65, 42, 84),
            p("everton", "Vitaliy Mykolenko", LB, 78, 62, 79, 70, 50, 78),
            p("everton", "Nathan Patterson", RB, 75, 66, 74, 68, 52, 75),
            p("everton", "Séamus Coleman", RB, 73, 58, 74, 66, 48, 72),
            p("everton", "Idrissa Gueye", DM, 78, 58, 81, 72, 54, 79),
            p("everton", "James Garner", CM, 78, 68, 74, 78, 64, 76),
            p("everton", "Tim Iroegbunam", CM, 75, 66, 73, 72, 60, 79),
            p("everton", "Kiernan Dewsbury-Hall", CM, 79, 76, 68, 79, 72, 77),
            p("everton", "Carlos Alcaraz", AM, 77, 77, 56, 76, 74, 76),
            p("everton", "Iliman Ndiaye", LW, 81, 82, 50, 77, 79, 76),
            p("everton", "Dwight McNeil", RW, 78, 76, 56, 79, 74, 75),
            p("everton", "Jack Grealish", LW, 81, 81, 48, 83, 75, 74),
            p("everton", "Beto", ST, 77, 78, 38, 62, 78, 86),
            p("everton", "Thierno Barry", ST, 77, 78, 40, 66, 77, 83)
        ))

        // FULHAM
        addAll(listOf(
            p("fulham", "Bernd Leno", GK, 82, 18, 26, 68, 16, 74, 83),
            p("fulham", "Benjamin Lecomte", GK, 75, 16, 22, 62, 14, 72, 76),
            p("fulham", "Joachim Andersen", CB, 80, 48, 81, 78, 44, 82),
            p("fulham", "Calvin Bassey", CB, 79, 50, 80, 70, 42, 86),
            p("fulham", "Issa Diop", CB, 77, 44, 78, 66, 38, 83),
            p("fulham", "Antonee Robinson", LB, 82, 74, 80, 76, 56, 86),
            p("fulham", "Kenny Tete", RB, 78, 64, 79, 70, 50, 79),
            p("fulham", "Timothy Castagne", RB, 78, 68, 77, 73, 56, 78),
            p("fulham", "Sander Berge", DM, 80, 66, 79, 78, 62, 86),
            p("fulham", "Saša Lukić", CM, 78, 66, 76, 76, 60, 79),
            p("fulham", "Harrison Reed", DM, 76, 60, 76, 72, 54, 78),
            p("fulham", "Emile Smith Rowe", AM, 80, 80, 52, 80, 77, 72),
            p("fulham", "Alex Iwobi", LW, 80, 79, 58, 79, 75, 78),
            p("fulham", "Harry Wilson", RW, 79, 79, 48, 78, 80, 70),
            p("fulham", "Kevin", LW, 77, 79, 40, 73, 74, 72),
            p("fulham", "Adama Traoré", RW, 77, 79, 44, 68, 70, 90),
            p("fulham", "Raúl Jiménez", ST, 78, 78, 46, 71, 79, 80),
            p("fulham", "Rodrigo Muniz", ST, 79, 79, 42, 66, 80, 83)
        ))
    }
}
