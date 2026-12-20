package com.example.data.seed

import com.example.data.model.ClubEntity
import com.example.data.model.PlayerEntity
import com.example.data.model.Position.*
import com.example.data.model.TacticalStyle.*

object DomesticCupSeed {

    // 12 EFL Championship clubs (including relegated 2025/26 sides: West Ham, Burnley, Wolves)
    // Combined with the 20 Premier League clubs = 32 clubs for FA Cup & Carabao Cup!
    val clubs: List<ClubEntity> = listOf(
        club("west_ham", "West Ham United", "WHU", "England", "CHAMP", 79, 78, 77, 77, COUNTER, "#7C2D12"),
        club("burnley", "Burnley", "BUR", "England", "CHAMP", 74, 73, 73, 74, POSSESSION, "#881337"),
        club("wolves", "Wolverhampton Wanderers", "WOL", "England", "CHAMP", 77, 76, 76, 75, COUNTER, "#F59E0B"),
        club("leicester", "Leicester City", "LEI", "England", "CHAMP", 75, 74, 74, 73, POSSESSION, "#1D4ED8"),
        club("southampton", "Southampton", "SOU", "England", "CHAMP", 75, 74, 74, 73, POSSESSION, "#DC2626"),
        club("sheffield_utd", "Sheffield United", "SHU", "England", "CHAMP", 73, 72, 72, 73, BALANCED, "#DC2626"),
        club("middlesbrough", "Middlesbrough", "MID", "England", "CHAMP", 73, 73, 72, 71, HIGH_PRESS, "#EF4444"),
        club("norwich", "Norwich City", "NOR", "England", "CHAMP", 72, 72, 71, 70, POSSESSION, "#EAB308"),
        club("west_brom", "West Bromwich Albion", "WBA", "England", "CHAMP", 72, 71, 71, 72, BALANCED, "#1E3A8A"),
        club("millwall", "Millwall", "MILW", "England", "CHAMP", 70, 69, 69, 71, COUNTER, "#1E40AF"),
        club("blackburn", "Blackburn Rovers", "BLB", "England", "CHAMP", 71, 70, 70, 70, BALANCED, "#2563EB"),
        club("stoke", "Stoke City", "STK", "England", "CHAMP", 71, 70, 70, 70, BALANCED, "#DC2626")
    )

    val players: List<PlayerEntity> = buildList {
        // WEST HAM UNITED
        addAll(listOf(
            p("west_ham", "Alphonse Areola", GK, 79, 16, 22, 62, 14, 76, 80),
            p("west_ham", "Max Kilman", CB, 79, 46, 80, 72, 38, 82),
            p("west_ham", "Jean-Clair Todibo", CB, 79, 46, 80, 72, 38, 82),
            p("west_ham", "Aaron Wan-Bissaka", RB, 79, 64, 82, 68, 48, 78),
            p("west_ham", "Emerson Palmieri", LB, 77, 68, 75, 74, 56, 74),
            p("west_ham", "Edson Álvarez", DM, 80, 60, 81, 74, 56, 82),
            p("west_ham", "Tomáš Souček", CM, 78, 70, 76, 70, 72, 85),
            p("west_ham", "Lucas Paquetá", AM, 82, 80, 62, 84, 77, 76),
            p("west_ham", "Jarrod Bowen", RW, 83, 84, 54, 78, 83, 78),
            p("west_ham", "Crysencio Summerville", LW, 79, 80, 44, 74, 76, 70),
            p("west_ham", "Niclas Füllkrug", ST, 79, 80, 42, 68, 81, 84)
        ))

        // BURNLEY
        addAll(listOf(
            p("burnley", "Max Weiß", GK, 72, 14, 20, 60, 12, 72, 73),
            p("burnley", "Maxime Estève", CB, 76, 44, 77, 68, 36, 81),
            p("burnley", "Jordan Beyer", CB, 74, 42, 75, 68, 36, 78),
            p("burnley", "Connor Roberts", RB, 73, 64, 72, 68, 52, 76),
            p("burnley", "Quilindschy Hartman", LB, 76, 68, 74, 73, 52, 76),
            p("burnley", "Josh Cullen", DM, 74, 60, 74, 74, 54, 72),
            p("burnley", "Josh Laurent", CM, 72, 62, 71, 69, 58, 78),
            p("burnley", "Marcus Edwards", RW, 76, 77, 42, 74, 72, 66),
            p("burnley", "Jaidon Anthony", LW, 74, 75, 44, 70, 71, 70),
            p("burnley", "Zian Flemming", AM, 74, 74, 54, 72, 74, 76),
            p("burnley", "Lyle Foster", ST, 74, 75, 42, 66, 74, 78)
        ))

        // WOLVERHAMPTON WANDERERS
        addAll(listOf(
            p("wolves", "José Sá", GK, 78, 16, 22, 62, 14, 74, 79),
            p("wolves", "Santiago Bueno", CB, 76, 44, 77, 66, 36, 80),
            p("wolves", "Toti Gomes", CB, 76, 46, 77, 68, 38, 82),
            p("wolves", "Rayan Gomes", RB, 74, 68, 72, 70, 54, 74),
            p("wolves", "Hugo Bueno", LB, 75, 68, 72, 72, 52, 74),
            p("wolves", "João Gomes", DM, 80, 66, 81, 76, 60, 82),
            p("wolves", "André", DM, 79, 64, 79, 79, 58, 78),
            p("wolves", "Marshall Munetsi", CM, 75, 68, 73, 70, 66, 82),
            p("wolves", "Jhon Arias", RW, 79, 80, 50, 78, 75, 72),
            p("wolves", "Hwang Hee-chan", LW, 77, 78, 44, 72, 77, 74),
            p("wolves", "Jørgen Strand Larsen", ST, 79, 80, 42, 68, 80, 84)
        ))

        // LEICESTER CITY
        addAll(listOf(
            p("leicester", "Mads Hermansen", GK, 78, 16, 22, 68, 14, 74, 79),
            p("leicester", "Wout Faes", CB, 76, 44, 77, 68, 38, 80),
            p("leicester", "Caleb Okoli", CB, 75, 42, 76, 64, 36, 82),
            p("leicester", "Ricardo Pereira", RB, 76, 68, 74, 74, 58, 74),
            p("leicester", "Victor Kristiansen", LB, 75, 66, 74, 72, 52, 76),
            p("leicester", "Harry Winks", DM, 76, 60, 72, 80, 54, 68),
            p("leicester", "Boubakary Soumaré", CM, 75, 64, 75, 74, 58, 80),
            p("leicester", "Bilal El Khannouss", AM, 78, 78, 48, 80, 72, 68),
            p("leicester", "Abdul Fatawu", RW, 77, 79, 44, 73, 74, 74),
            p("leicester", "Stephy Mavididi", LW, 76, 77, 44, 72, 74, 74),
            p("leicester", "Patson Daka", ST, 75, 76, 40, 64, 75, 78)
        ))

        // SOUTHAMPTON
        addAll(listOf(
            p("southampton", "Gavin Bazunu", GK, 74, 14, 20, 64, 12, 72, 75),
            p("southampton", "Taylor Harwood-Bellis", CB, 76, 46, 77, 72, 40, 80),
            p("southampton", "Armel Bella-Kotchap", CB, 75, 42, 76, 64, 36, 82),
            p("southampton", "Yukinari Sugawara", RB, 75, 70, 71, 74, 58, 72),
            p("southampton", "Ryan Manning", LB, 73, 66, 70, 72, 56, 72),
            p("southampton", "Flynn Downes", DM, 76, 60, 76, 74, 54, 78),
            p("southampton", "Mateus Fernandes", CM, 77, 74, 68, 78, 70, 74),
            p("southampton", "Tyler Dibling", RW, 77, 78, 46, 76, 72, 72),
            p("southampton", "Kamaldeen Sulemana", LW, 75, 77, 40, 68, 72, 74),
            p("southampton", "Adam Armstrong", ST, 75, 76, 42, 68, 76, 72),
            p("southampton", "Cameron Archer", ST, 75, 76, 38, 66, 76, 74)
        ))

        // SHEFFIELD UNITED
        addAll(listOf(
            p("sheffield_utd", "Michael Cooper", GK, 74, 14, 20, 62, 12, 72, 75),
            p("sheffield_utd", "Harry Souttar", CB, 74, 42, 76, 60, 38, 86),
            p("sheffield_utd", "Jack Robinson", CB, 72, 42, 73, 62, 36, 78),
            p("sheffield_utd", "Alfie Gilchrist", RB, 73, 56, 74, 66, 42, 76),
            p("sheffield_utd", "Harrison Burrows", LB, 74, 68, 70, 74, 58, 72),
            p("sheffield_utd", "Vinícius Souza", DM, 76, 58, 78, 72, 54, 82),
            p("sheffield_utd", "Oliver Arblaster", CM, 74, 68, 70, 76, 64, 72),
            p("sheffield_utd", "Gustavo Hamer", AM, 77, 76, 62, 80, 75, 72),
            p("sheffield_utd", "Callum O'Hare", AM, 74, 74, 56, 74, 70, 72),
            p("sheffield_utd", "Jesurun Rak-Sakyi", RW, 74, 76, 42, 70, 72, 68),
            p("sheffield_utd", "Tyrese Campbell", ST, 73, 74, 38, 64, 74, 76)
        ))

        // MIDDLESBROUGH
        addAll(listOf(
            p("middlesbrough", "Seny Dieng", GK, 73, 14, 20, 60, 12, 72, 74),
            p("middlesbrough", "Rav van den Berg", CB, 74, 44, 75, 68, 36, 78),
            p("middlesbrough", "Luke Ayling", RB, 71, 60, 71, 66, 48, 74),
            p("middlesbrough", "Neto Borges", LB, 72, 64, 70, 68, 50, 74),
            p("middlesbrough", "Hayden Hackney", CM, 75, 68, 70, 77, 64, 72),
            p("middlesbrough", "Aidan Morris", DM, 73, 62, 73, 72, 56, 76),
            p("middlesbrough", "Finn Azaz", AM, 75, 75, 48, 77, 72, 68),
            p("middlesbrough", "Ben Doak", RW, 74, 76, 42, 68, 70, 70),
            p("middlesbrough", "Riley McGree", LW, 73, 73, 52, 74, 70, 70),
            p("middlesbrough", "Tommy Conway", ST, 74, 75, 40, 66, 75, 74)
        ))

        // NORWICH CITY
        addAll(listOf(
            p("norwich", "Angus Gunn", GK, 73, 14, 20, 62, 12, 74, 74),
            p("norwich", "Callum Doyle", CB, 74, 48, 74, 74, 40, 78),
            p("norwich", "Shane Duffy", CB, 72, 42, 74, 60, 38, 82),
            p("norwich", "Jack Stacey", RB, 72, 66, 70, 68, 50, 76),
            p("norwich", "Kenny McLean", DM, 73, 62, 72, 73, 58, 76),
            p("norwich", "Marcelino Núñez", CM, 74, 70, 64, 76, 70, 68),
            p("norwich", "Anis Ben Slimane", CM, 72, 68, 66, 72, 64, 74),
            p("norwich", "Borja Sainz Jr", LW, 72, 73, 44, 68, 70, 70).copy(fullName = "Oscar Schwartau", id = "norwich_oscar_schwartau"),
            p("norwich", "Ante Crnac", RW, 73, 74, 42, 66, 72, 78),
            p("norwich", "Josh Sargent", ST, 76, 77, 44, 68, 77, 78)
        ))

        // WEST BROMWICH ALBION
        addAll(listOf(
            p("west_brom", "Alex Palmer Jr", GK, 72, 14, 20, 58, 12, 72, 73).copy(fullName = "Josh Griffiths", id = "west_brom_josh_griffiths"),
            p("west_brom", "Torbjørn Heggem", CB, 73, 42, 74, 64, 36, 80),
            p("west_brom", "Kyle Bartley", CB, 72, 42, 74, 58, 36, 82),
            p("west_brom", "Darnell Furlong", RB, 73, 62, 73, 66, 52, 79),
            p("west_brom", "Alex Mowatt", DM, 73, 62, 72, 74, 60, 72),
            p("west_brom", "Jayson Molumby", CM, 72, 64, 71, 69, 58, 76),
            p("west_brom", "Tom Fellows", RW, 75, 76, 44, 72, 70, 70),
            p("west_brom", "Karlan Grant", LW, 72, 73, 44, 66, 72, 74),
            p("west_brom", "Mikey Johnston", LW, 73, 75, 40, 70, 70, 66),
            p("west_brom", "Josh Maja", ST, 74, 75, 40, 68, 75, 74)
        ))

        // MILLWALL
        addAll(listOf(
            p("millwall", "Lukas Jensen", GK, 71, 14, 18, 56, 12, 74, 72),
            p("millwall", "Japhet Tanganga", CB, 73, 44, 75, 62, 36, 80),
            p("millwall", "Jake Cooper", CB, 73, 44, 75, 60, 38, 86),
            p("millwall", "Ryan Leonard", RB, 71, 58, 72, 66, 50, 76),
            p("millwall", "Joe Bryan", LB, 70, 62, 70, 68, 52, 70),
            p("millwall", "Casper De Norre", DM, 71, 60, 72, 70, 56, 74),
            p("millwall", "George Saville", CM, 70, 60, 70, 69, 56, 74),
            p("millwall", "Duncan Watmore", LW, 70, 71, 44, 64, 69, 72),
            p("millwall", "Femi Azeez", RW, 71, 72, 44, 66, 68, 72),
            p("millwall", "Mihailo Ivanović", ST, 72, 73, 38, 62, 73, 80)
        ))

        // BLACKBURN ROVERS
        addAll(listOf(
            p("blackburn", "Aynsley Pears", GK, 71, 14, 18, 58, 12, 72, 72),
            p("blackburn", "Dom Hyam", CB, 72, 42, 73, 62, 36, 78),
            p("blackburn", "Hayden Carter", CB, 71, 42, 72, 62, 36, 78),
            p("blackburn", "Callum Brittain", RB, 72, 64, 70, 68, 50, 74),
            p("blackburn", "Lewis Travis", DM, 72, 58, 73, 68, 54, 78),
            p("blackburn", "Sondre Tronstad", DM, 72, 58, 72, 70, 52, 76),
            p("blackburn", "Todd Cantwell", AM, 73, 73, 46, 75, 69, 66),
            p("blackburn", "Tyrhys Dolan", RW, 72, 73, 44, 68, 69, 68),
            p("blackburn", "Ryan Hedges", LW, 71, 71, 48, 68, 68, 70),
            p("blackburn", "Yuki Ohashi", ST, 72, 73, 42, 66, 73, 74)
        ))

        // STOKE CITY
        addAll(listOf(
            p("stoke", "Viktor Johansson", GK, 74, 14, 20, 60, 12, 72, 75),
            p("stoke", "Ashley Phillips", CB, 72, 42, 73, 62, 36, 82),
            p("stoke", "Ben Gibson", CB, 71, 42, 72, 62, 34, 78),
            p("stoke", "Junior Tchamadeu", RB, 71, 64, 69, 66, 50, 76),
            p("stoke", "Wouter Burger", CM, 73, 64, 72, 74, 62, 78),
            p("stoke", "Ben Pearson", DM, 71, 54, 74, 68, 48, 74),
            p("stoke", "Andrew Moran", AM, 72, 72, 50, 73, 68, 68),
            p("stoke", "Million Manhoef", RW, 73, 74, 42, 68, 72, 70),
            p("stoke", "Bae Jun-ho", LW, 73, 74, 44, 74, 69, 68),
            p("stoke", "Tom Cannon", ST, 73, 74, 38, 64, 75, 74)
        ))
    }
}
