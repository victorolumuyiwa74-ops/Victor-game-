package com.example.data.seed

import com.example.data.model.ClubEntity
import com.example.data.model.PlayerEntity
import com.example.data.model.Position
import com.example.data.model.TacticalStyle

internal fun slugId(clubId: String, name: String): String {
    val clean = name.lowercase()
        .replace("á", "a").replace("à", "a").replace("â", "a").replace("ã", "a").replace("ä", "a").replace("å", "a")
        .replace("é", "e").replace("è", "e").replace("ê", "e").replace("ë", "e")
        .replace("í", "i").replace("ì", "i").replace("î", "i").replace("ï", "i")
        .replace("ó", "o").replace("ò", "o").replace("ô", "o").replace("õ", "o").replace("ö", "o").replace("ø", "o")
        .replace("ú", "u").replace("ù", "u").replace("û", "u").replace("ü", "u")
        .replace("ñ", "n").replace("ç", "c").replace("ć", "c").replace("č", "c")
        .replace("š", "s").replace("ş", "s").replace("ž", "z").replace("ğ", "g").replace("ı", "i")
        .replace("đ", "d").replace("ð", "d").replace("ß", "ss").replace("æ", "ae").replace("œ", "oe")
        .replace("'", "").replace("-", "_").replace(".", "").replace(" ", "_")
        .replace(Regex("[^a-z0-9_]"), "")
    return "${clubId}_$clean"
}

internal fun p(
    clubId: String,
    fullName: String,
    pos: Position,
    ovr: Int,
    att: Int,
    def: Int,
    pas: Int,
    sho: Int,
    phy: Int,
    gk: Int = 14
): PlayerEntity = PlayerEntity(
    id = slugId(clubId, fullName),
    fullName = fullName,
    clubId = clubId,
    positionName = pos.name,
    overall = ovr,
    attacking = att,
    defending = def,
    passing = pas,
    shooting = sho,
    physical = phy,
    goalkeeping = gk,
    form = 70 + ((ovr - 70).coerceIn(-6, 12)),
    fitness = 96
)

internal fun club(
    id: String,
    name: String,
    shortName: String,
    country: String,
    tier: String,
    rep: Int,
    att: Int,
    mid: Int,
    def: Int,
    style: TacticalStyle,
    accentHex: String = "#22C55E",
    isUser: Boolean = false,
    inPL: Boolean = false,
    inUCL: Boolean = false,
    inUEL: Boolean = false,
    inUECL: Boolean = false
): ClubEntity = ClubEntity(
    id = id,
    name = name,
    shortName = shortName,
    country = country,
    domesticTier = tier,
    reputation = rep,
    attackStrength = att,
    midfieldStrength = mid,
    defenseStrength = def,
    tacticalStyleName = style.name,
    accentHex = accentHex,
    isUserControlled = isUser,
    inPremierLeague = inPL,
    inChampionsLeague = inUCL,
    inEuropaLeague = inUEL,
    inConferenceLeague = inUECL
)
