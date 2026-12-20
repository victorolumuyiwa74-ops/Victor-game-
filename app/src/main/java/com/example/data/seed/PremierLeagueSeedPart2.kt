package com.example.data.seed

import com.example.data.model.ClubEntity
import com.example.data.model.PlayerEntity
import com.example.data.model.Position.*
import com.example.data.model.TacticalStyle.*

object PremierLeagueSeedPart2 {

    val clubs: List<ClubEntity> = listOf(
        club("hull", "Hull City", "HUL", "England", "PL", 71, 71, 70, 70, BALANCED, "#F59E0B", inPL = true),
        club("ipswich", "Ipswich Town", "IPS", "England", "PL", 74, 74, 73, 72, HIGH_PRESS, "#2563EB", inPL = true),
        club("leeds", "Leeds United", "LEE", "England", "PL", 77, 77, 76, 76, HIGH_PRESS, "#EAB308", inPL = true),
        club("liverpool", "Liverpool", "LIV", "England", "PL", 91, 91, 89, 89, HIGH_PRESS, "#DC2626", inPL = true, inUCL = true),
        club("man_city", "Manchester City", "MCI", "England", "PL", 92, 92, 91, 89, POSSESSION, "#38BDF8", inPL = true, inUCL = true),
        club("man_utd", "Manchester United", "MUN", "England", "PL", 86, 85, 84, 83, COUNTER, "#B91C1C", inPL = true, inUCL = true),
        club("newcastle", "Newcastle United", "NEW", "England", "PL", 83, 81, 83, 82, HIGH_PRESS, "#CBD5E1", inPL = true),
        club("nottingham_forest", "Nottingham Forest", "NFO", "England", "PL", 80, 79, 78, 80, COUNTER, "#DC2626", inPL = true),
        club("sunderland", "Sunderland", "SUN", "England", "PL", 78, 76, 78, 77, HIGH_PRESS, "#EF4444", inPL = true, inUEL = true),
        club("tottenham", "Tottenham Hotspur", "TOT", "England", "PL", 84, 83, 82, 81, HIGH_PRESS, "#E2E8F0", inPL = true)
    )

    val players: List<PlayerEntity> = buildList {
        // HULL CITY (Promoted 2026/27)
        addAll(listOf(
            p("hull", "Ivor Pandur", GK, 73, 14, 20, 62, 14, 72, 74),
            p("hull", "Carl Rushworth", GK, 72, 14, 20, 60, 14, 71, 73),
            p("hull", "Alfie Jones", CB, 73, 42, 74, 65, 36, 78),
            p("hull", "Charlie Hughes", CB, 73, 44, 74, 66, 38, 77),
            p("hull", "Sean McLoughlin", CB, 71, 40, 72, 62, 34, 77),
            p("hull", "Lewie Coyle", RB, 72, 60, 72, 68, 48, 74),
            p("hull", "Ryan Giles", LB, 73, 68, 68, 75, 56, 73),
            p("hull", "Cody Drameh", RB, 72, 64, 70, 66, 48, 76),
            p("hull", "Gustavo Puerta", DM, 73, 62, 72, 74, 60, 74),
            p("hull", "Steven Alzate", CM, 73, 64, 70, 75, 60, 72),
            p("hull", "Regan Slater", CM, 72, 64, 69, 71, 60, 76),
            p("hull", "Kasey Palmer", AM, 73, 72, 50, 74, 68, 70),
            p("hull", "Mohamed Belloumi", RW, 74, 76, 42, 71, 72, 70),
            p("hull", "Liam Millar", LW, 73, 74, 46, 68, 70, 74),
            p("hull", "Abu Kamara", RW, 72, 73, 40, 67, 70, 72),
            p("hull", "João Pedro Galvão", ST, 72, 73, 40, 66, 73, 74),
            p("hull", "Kyle Joseph", ST, 71, 72, 42, 62, 72, 77)
        ))

        // IPSWICH TOWN (Promoted 2026/27)
        addAll(listOf(
            p("ipswich", "Alex Palmer", GK, 75, 16, 22, 62, 14, 74, 76),
            p("ipswich", "Arijanet Muric", GK, 74, 16, 22, 64, 14, 78, 75),
            p("ipswich", "Dara O'Shea", CB, 76, 46, 77, 68, 40, 80),
            p("ipswich", "Jacob Greaves", CB, 76, 44, 77, 68, 38, 82),
            p("ipswich", "Luke Woolfenden", CB, 73, 42, 74, 68, 36, 77),
            p("ipswich", "Leif Davis", LB, 77, 72, 71, 80, 60, 76),
            p("ipswich", "Ben Johnson", RB, 74, 62, 74, 68, 48, 77),
            p("ipswich", "Axel Tuanzebe", RB, 74, 56, 75, 66, 42, 80),
            p("ipswich", "Jens Cajuste", DM, 76, 64, 75, 74, 60, 80),
            p("ipswich", "Sam Morsy", DM, 74, 58, 75, 72, 54, 78),
            p("ipswich", "Massimo Luongo", CM, 72, 60, 72, 72, 56, 74),
            p("ipswich", "Jack Taylor", CM, 73, 66, 68, 72, 66, 76),
            p("ipswich", "Sammie Szmodics", AM, 77, 78, 48, 72, 78, 73),
            p("ipswich", "Omari Hutchinson", RW, 78, 79, 44, 75, 75, 72),
            p("ipswich", "Jaden Philogene", LW, 77, 78, 46, 73, 75, 73),
            p("ipswich", "Jack Clarke", LW, 76, 77, 44, 73, 74, 73),
            p("ipswich", "George Hirst", ST, 75, 75, 42, 64, 75, 81),
            p("ipswich", "Chuba Akpom", ST, 75, 76, 40, 67, 76, 77)
        ))

        // LEEDS UNITED
        addAll(listOf(
            p("leeds", "Illan Meslier", GK, 77, 16, 22, 66, 14, 74, 78),
            p("leeds", "Karl Darlow", GK, 72, 14, 20, 58, 12, 72, 73),
            p("leeds", "Joe Rodon", CB, 78, 44, 79, 68, 38, 82),
            p("leeds", "Pascal Struijk", CB, 78, 46, 78, 72, 42, 82),
            p("leeds", "Jaka Bijol", CB, 79, 46, 80, 68, 44, 84),
            p("leeds", "Jayden Bogle", RB, 77, 70, 74, 72, 60, 78),
            p("leeds", "Gabriel Gudmundsson", LB, 76, 68, 74, 72, 56, 78),
            p("leeds", "Sam Byram", LB, 72, 60, 72, 68, 48, 72),
            p("leeds", "Ethan Ampadu", DM, 79, 58, 80, 76, 54, 80),
            p("leeds", "Anton Stach", DM, 79, 66, 78, 78, 64, 83),
            p("leeds", "Ao Tanaka", CM, 78, 70, 72, 79, 66, 74),
            p("leeds", "Sean Longstaff", CM, 77, 68, 74, 75, 64, 79),
            p("leeds", "Brenden Aaronson", AM, 77, 76, 58, 76, 71, 74),
            p("leeds", "Daniel James", RW, 78, 79, 52, 72, 74, 77),
            p("leeds", "Wilfried Gnonto", LW, 77, 79, 42, 72, 75, 72),
            p("leeds", "Noah Okafor", LW, 78, 80, 40, 72, 78, 78),
            p("leeds", "Dominic Calvert-Lewin", ST, 78, 78, 42, 65, 79, 82),
            p("leeds", "Joël Piroe", ST, 77, 78, 40, 71, 79, 75)
        ))

        // LIVERPOOL (Alexander Isak + Florian Wirtz verified 2026/27)
        addAll(listOf(
            p("liverpool", "Alisson Becker", GK, 89, 22, 30, 80, 18, 78, 90),
            p("liverpool", "Giorgi Mamardashvili", GK, 84, 18, 24, 68, 16, 80, 85),
            p("liverpool", "Virgil van Dijk", CB, 89, 52, 90, 80, 52, 88),
            p("liverpool", "Ibrahima Konaté", CB, 85, 48, 86, 72, 42, 88),
            p("liverpool", "Joe Gomez", CB, 80, 48, 81, 72, 38, 81),
            p("liverpool", "Jeremie Frimpong", RB, 84, 80, 75, 79, 72, 80),
            p("liverpool", "Conor Bradley", RB, 80, 72, 78, 76, 62, 80),
            p("liverpool", "Milos Kerkez", LB, 82, 76, 79, 78, 62, 84),
            p("liverpool", "Andrew Robertson", LB, 82, 72, 80, 81, 56, 80),
            p("liverpool", "Ryan Gravenberch", DM, 86, 74, 83, 84, 70, 85),
            p("liverpool", "Wataru Endo", DM, 79, 58, 81, 74, 56, 80),
            p("liverpool", "Alexis Mac Allister", CM, 87, 78, 76, 88, 78, 78),
            p("liverpool", "Dominik Szoboszlai", CM, 85, 82, 68, 85, 82, 82),
            p("liverpool", "Curtis Jones", CM, 81, 75, 72, 81, 72, 76),
            p("liverpool", "Florian Wirtz", AM, 90, 91, 54, 92, 87, 74),
            p("liverpool", "Mohamed Salah", RW, 89, 91, 46, 84, 90, 78),
            p("liverpool", "Cody Gakpo", LW, 84, 85, 50, 79, 84, 82),
            p("liverpool", "Federico Chiesa", RW, 81, 82, 46, 76, 80, 76),
            p("liverpool", "Alexander Isak", ST, 89, 92, 44, 78, 91, 83),
            p("liverpool", "Hugo Ekitiké", ST, 82, 83, 42, 74, 82, 80),
            p("liverpool", "Giovanni Leoni", CB, 77, 42, 78, 68, 36, 82),
            p("liverpool", "Trey Nyoni", CM, 74, 68, 66, 75, 64, 68)
        ))

        // MANCHESTER CITY (*** CUSTOM ASSIGNMENT: Enzo Fernández assigned here per user request! ***)
        addAll(listOf(
            p("man_city", "Gianluigi Donnarumma", GK, 89, 20, 28, 70, 18, 80, 90),
            p("man_city", "James Trafford", GK, 79, 18, 24, 68, 16, 74, 80),
            p("man_city", "Rúben Dias", CB, 88, 48, 89, 78, 44, 86),
            p("man_city", "Joško Gvardiol", CB, 86, 68, 86, 82, 64, 84),
            p("man_city", "John Stones", CB, 84, 58, 84, 84, 50, 79),
            p("man_city", "Abdukodir Khusanov", CB, 80, 50, 81, 72, 42, 84),
            p("man_city", "Rayan Aït-Nouri", LB, 82, 78, 76, 80, 68, 77),
            p("man_city", "Rico Lewis", RB, 79, 72, 75, 81, 60, 74),
            p("man_city", "Matheus Nunes", RB, 80, 74, 74, 79, 64, 80),
            p("man_city", "Rodri", DM, 91, 74, 88, 90, 74, 86),
            p("man_city", "Tijjani Reijnders", CM, 85, 80, 72, 86, 78, 79),
            p("man_city", "Enzo Fernández", CM, 86, 78, 75, 89, 76, 78), // CUSTOM USER INSTRUCTION
            p("man_city", "Mateo Kovačić", CM, 82, 72, 74, 84, 66, 76),
            p("man_city", "Nico González", DM, 81, 68, 79, 82, 64, 82),
            p("man_city", "Bernardo Silva", AM, 86, 83, 66, 89, 76, 74),
            p("man_city", "Phil Foden", AM, 88, 88, 56, 87, 86, 73),
            p("man_city", "Rayan Cherki", AM, 84, 86, 42, 86, 80, 72),
            p("man_city", "Savinho", RW, 83, 84, 44, 81, 76, 72),
            p("man_city", "Jérémy Doku", LW, 83, 85, 42, 78, 76, 76),
            p("man_city", "Omar Marmoush", ST, 84, 86, 46, 78, 85, 80),
            p("man_city", "Erling Haaland", ST, 92, 94, 46, 70, 95, 92),
            p("man_city", "Nathan Aké", CB, 82, 46, 83, 76, 40, 80),
            p("man_city", "Stefan Ortega", GK, 80, 18, 22, 74, 16, 72, 81),
            p("man_city", "Oscar Bobb", RW, 79, 80, 46, 79, 75, 69),
            p("man_city", "Vitor Reis", CB, 76, 42, 77, 70, 38, 78)
        ))

        // MANCHESTER UNITED
        addAll(listOf(
            p("man_utd", "Senne Lammens", GK, 80, 18, 24, 68, 16, 76, 81),
            p("man_utd", "Altay Bayındır", GK, 77, 16, 22, 62, 14, 75, 78),
            p("man_utd", "Leny Yoro", CB, 82, 48, 83, 76, 40, 81),
            p("man_utd", "Lisandro Martínez", CB, 83, 52, 84, 80, 44, 80),
            p("man_utd", "Matthijs de Ligt", CB, 83, 48, 84, 72, 46, 86),
            p("man_utd", "Harry Maguire", CB, 79, 46, 80, 68, 46, 85),
            p("man_utd", "Diogo Dalot", RB, 81, 72, 79, 78, 62, 81),
            p("man_utd", "Noussair Mazraoui", RB, 81, 72, 80, 80, 60, 76),
            p("man_utd", "Patrick Dorgu", LB, 79, 74, 75, 74, 64, 81),
            p("man_utd", "Luke Shaw", LB, 80, 70, 79, 79, 56, 78),
            p("man_utd", "Manuel Ugarte", DM, 81, 60, 83, 75, 56, 84),
            p("man_utd", "Carlos Baleba", DM, 82, 68, 81, 78, 64, 85),
            p("man_utd", "Kobbie Mainoo", CM, 82, 76, 74, 83, 72, 77),
            p("man_utd", "Mason Mount", AM, 79, 78, 62, 79, 76, 74),
            p("man_utd", "Bruno Fernandes", AM, 88, 86, 62, 91, 84, 76),
            p("man_utd", "Bryan Mbeumo", RW, 84, 85, 54, 80, 84, 80),
            p("man_utd", "Matheus Cunha", LW, 84, 85, 50, 81, 83, 81),
            p("man_utd", "Amad Diallo", RW, 81, 82, 52, 79, 79, 71),
            p("man_utd", "Benjamin Šeško", ST, 83, 84, 42, 70, 85, 86),
            p("man_utd", "Joshua Zirkzee", ST, 79, 79, 44, 76, 78, 80),
            p("man_utd", "Casemiro", DM, 80, 62, 81, 76, 68, 82),
            p("man_utd", "Tyrell Malacia", LB, 76, 66, 75, 72, 52, 74),
            p("man_utd", "Ayden Heaven", CB, 74, 44, 75, 68, 38, 78),
            p("man_utd", "Tom Heaton", GK, 71, 14, 18, 56, 12, 68, 72)
        ))

        // NEWCASTLE UNITED (Isak moved to Liverpool)
        addAll(listOf(
            p("newcastle", "Nick Pope", GK, 82, 18, 24, 60, 16, 78, 83),
            p("newcastle", "Aaron Ramsdale", GK, 79, 18, 24, 70, 16, 72, 80),
            p("newcastle", "Sven Botman", CB, 83, 44, 84, 74, 38, 84),
            p("newcastle", "Fabian Schär", CB, 81, 54, 81, 78, 56, 80),
            p("newcastle", "Dan Burn", CB, 79, 46, 81, 66, 42, 88),
            p("newcastle", "Malick Thiaw", CB, 80, 46, 81, 72, 40, 84),
            p("newcastle", "Tino Livramento", RB, 81, 72, 79, 76, 56, 80),
            p("newcastle", "Lewis Hall", LB, 80, 74, 76, 80, 62, 76),
            p("newcastle", "Kieran Trippier", RB, 79, 70, 76, 84, 62, 72),
            p("newcastle", "Bruno Guimarães", CM, 86, 78, 78, 87, 74, 81),
            p("newcastle", "Sandro Tonali", DM, 84, 72, 81, 83, 70, 82),
            p("newcastle", "Joelinton", CM, 82, 76, 80, 76, 72, 88),
            p("newcastle", "Lewis Miley", CM, 76, 70, 70, 76, 66, 75),
            p("newcastle", "Anthony Gordon", LW, 83, 84, 54, 79, 80, 79),
            p("newcastle", "Anthony Elanga", RW, 80, 81, 46, 74, 76, 79),
            p("newcastle", "Harvey Barnes", LW, 80, 81, 46, 74, 80, 75),
            p("newcastle", "Jacob Murphy", RW, 77, 76, 56, 76, 72, 76),
            p("newcastle", "Nick Woltemade", ST, 81, 82, 42, 75, 81, 83),
            p("newcastle", "Yoane Wissa", ST, 81, 82, 46, 72, 82, 80)
        ))

        // NOTTINGHAM FOREST
        addAll(listOf(
            p("nottingham_forest", "Matz Sels", GK, 82, 18, 24, 64, 16, 76, 83),
            p("nottingham_forest", "John Victor", GK, 75, 16, 22, 60, 14, 74, 76),
            p("nottingham_forest", "Murillo", CB, 83, 52, 84, 74, 50, 85),
            p("nottingham_forest", "Nikola Milenković", CB, 82, 48, 83, 66, 46, 87),
            p("nottingham_forest", "Morato", CB, 78, 44, 79, 68, 38, 83),
            p("nottingham_forest", "Ola Aina", RB, 80, 72, 78, 73, 60, 82),
            p("nottingham_forest", "Neco Williams", LB, 79, 72, 76, 74, 62, 79),
            p("nottingham_forest", "Ibrahim Sangaré", DM, 79, 62, 80, 74, 60, 85),
            p("nottingham_forest", "Elliot Anderson", CM, 80, 74, 72, 80, 70, 78),
            p("nottingham_forest", "Nicolás Domínguez", CM, 78, 68, 76, 76, 62, 78),
            p("nottingham_forest", "Ryan Yates", DM, 76, 60, 77, 68, 56, 83),
            p("nottingham_forest", "Morgan Gibbs-White", AM, 83, 83, 58, 85, 79, 77),
            p("nottingham_forest", "James McAtee", AM, 77, 77, 48, 78, 74, 69),
            p("nottingham_forest", "Callum Hudson-Odoi", LW, 80, 81, 44, 77, 78, 74),
            p("nottingham_forest", "Dan Ndoye", RW, 80, 81, 52, 75, 77, 81),
            p("nottingham_forest", "Chris Wood", ST, 80, 81, 44, 66, 83, 84),
            p("nottingham_forest", "Igor Jesus", ST, 78, 79, 44, 70, 79, 82)
        ))

        // SUNDERLAND (Stayed up & UEL 2026/27!)
        addAll(listOf(
            p("sunderland", "Robin Roefs", GK, 77, 16, 22, 66, 14, 74, 78),
            p("sunderland", "Anthony Patterson", GK, 75, 16, 22, 62, 14, 74, 76),
            p("sunderland", "Dan Ballard", CB, 77, 44, 78, 64, 40, 83),
            p("sunderland", "Omar Alderete", CB, 77, 44, 78, 68, 38, 81),
            p("sunderland", "Nordi Mukiele", RB, 78, 66, 78, 71, 52, 83),
            p("sunderland", "Trai Hume", RB, 77, 66, 77, 72, 54, 80),
            p("sunderland", "Reinildo Mandava", LB, 77, 62, 79, 70, 48, 80),
            p("sunderland", "Granit Xhaka", DM, 82, 72, 76, 84, 74, 80),
            p("sunderland", "Habib Diarra", CM, 78, 72, 74, 76, 68, 80),
            p("sunderland", "Noah Sadiki", CM, 77, 68, 75, 75, 62, 79),
            p("sunderland", "Enzo Le Fée", CM, 78, 74, 68, 81, 68, 72),
            p("sunderland", "Chris Rigg", AM, 76, 75, 62, 76, 70, 73),
            p("sunderland", "Chemsdine Talbi", RW, 77, 79, 44, 73, 74, 74),
            p("sunderland", "Simon Adingra Jr", RW, 76, 77, 46, 72, 73, 75).copy(fullName = "Romaine Mundle", id = "sunderland_romaine_mundle"),
            p("sunderland", "Patrick Roberts", RW, 74, 74, 44, 75, 68, 68),
            p("sunderland", "Brian Brobbey", ST, 78, 79, 40, 66, 79, 86),
            p("sunderland", "Wilson Isidor", ST, 76, 77, 38, 66, 77, 79)
        ))

        // TOTTENHAM HOTSPUR
        addAll(listOf(
            p("tottenham", "Guglielmo Vicario", GK, 83, 18, 24, 68, 16, 75, 84),
            p("tottenham", "Antonín Kinský", GK, 77, 16, 22, 72, 14, 73, 78),
            p("tottenham", "Cristian Romero", CB, 85, 52, 86, 76, 46, 85),
            p("tottenham", "Micky van de Ven", CB, 84, 52, 84, 74, 44, 88),
            p("tottenham", "Radu Drăgușin", CB, 79, 44, 80, 66, 38, 83),
            p("tottenham", "Pedro Porro", RB, 83, 78, 76, 82, 72, 78),
            p("tottenham", "Destiny Udogie", LB, 82, 76, 79, 77, 62, 84),
            p("tottenham", "Djed Spence", RB, 78, 72, 76, 72, 58, 80),
            p("tottenham", "João Palhinha", DM, 83, 60, 86, 72, 62, 86),
            p("tottenham", "Rodrigo Bentancur", CM, 81, 70, 77, 81, 66, 80),
            p("tottenham", "Pape Matar Sarr", CM, 80, 74, 75, 78, 68, 82),
            p("tottenham", "Lucas Bergvall", CM, 79, 75, 68, 80, 70, 76),
            p("tottenham", "James Maddison", AM, 83, 83, 52, 86, 80, 70),
            p("tottenham", "Dejan Kulusevski", RW, 84, 84, 60, 84, 80, 82),
            p("tottenham", "Mohammed Kudus", RW, 83, 84, 54, 79, 80, 82),
            p("tottenham", "Brennan Johnson", RW, 80, 82, 46, 73, 79, 78),
            p("tottenham", "Xavi Simons", AM, 85, 86, 52, 86, 82, 73),
            p("tottenham", "Dominic Solanke", ST, 82, 83, 48, 74, 83, 84),
            p("tottenham", "Richarlison", ST, 79, 80, 48, 70, 80, 80)
        ))
    }
}
