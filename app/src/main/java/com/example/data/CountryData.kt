package com.example.data

import androidx.compose.ui.graphics.Color

sealed interface FlagBase {
    data class Solid(val color: Color) : FlagBase
    data class Horizontal(val colors: List<Color>, val weights: List<Float>? = null) : FlagBase
    data class Vertical(val colors: List<Color>, val weights: List<Float>? = null) : FlagBase
}

sealed interface FlagShape {
    data class Rect(val x: Float, val y: Float, val w: Float, val h: Float, val color: Color) : FlagShape
    data class Circle(val cx: Float, val cy: Float, val r: Float, val color: Color) : FlagShape
    data class Ring(val cx: Float, val cy: Float, val r: Float, val color: Color, val stroke: Float) : FlagShape
    data class HalfCircle(val cx: Float, val cy: Float, val r: Float, val color: Color) : FlagShape
    data class Star(val cx: Float, val cy: Float, val r: Float, val color: Color, val points: Int = 5) : FlagShape
    data class Poly(val pts: List<Float>, val color: Color) : FlagShape
    data class Line(val x1: Float, val y1: Float, val x2: Float, val y2: Float, val color: Color, val width: Float) : FlagShape
    data class Union(val x: Float, val y: Float, val w: Float, val h: Float) : FlagShape
}

data class CountryInfo(
    val index: Int,
    val name: String,
    val code: String,
    val capital: String,
    val fact: String,
    val base: FlagBase,
    val shapes: List<FlagShape>,
    val mainColor: Color
)

private fun c(hex: Long): Color = Color(hex)
private fun cStr(s: String): Color {
    val clean = s.removePrefix("#")
    val expanded = if (clean.length == 3) "${clean[0]}${clean[0]}${clean[1]}${clean[1]}${clean[2]}${clean[2]}" else clean
    return Color(("FF$expanded").toLong(16))
}

private fun st(cols: List<String>, n: Int): List<Color> =
    List(n) { i -> cStr(cols[i % cols.size]) }

object CountryCatalog {
    val countries: List<CountryInfo> = buildList {
        fun f(
            name: String,
            code: String,
            cap: String,
            fact: String,
            base: FlagBase,
            shapes: List<FlagShape> = emptyList()
        ) {
            val main = when (base) {
                is FlagBase.Solid -> base.color
                is FlagBase.Horizontal -> base.colors[base.colors.size / 2]
                is FlagBase.Vertical -> base.colors[base.colors.size / 2]
            }
            add(CountryInfo(size, name, code, cap, fact, base, shapes, main))
        }

        fun s(col: String) = FlagBase.Solid(cStr(col))
        fun h(cols: List<String>, w: List<Float>? = null) = FlagBase.Horizontal(cols.map(::cStr), w)
        fun hCols(cols: List<Color>, w: List<Float>? = null) = FlagBase.Horizontal(cols, w)
        fun v(cols: List<String>, w: List<Float>? = null) = FlagBase.Vertical(cols.map(::cStr), w)

        fun r(x: Float, y: Float, w: Float, h: Float, col: String) = FlagShape.Rect(x, y, w, h, cStr(col))
        fun ci(x: Float, y: Float, r: Float, col: String) = FlagShape.Circle(x, y, r, cStr(col))
        fun o(x: Float, y: Float, r: Float, col: String, sw: Float) = FlagShape.Ring(x, y, r, cStr(col), sw)
        fun hc(x: Float, y: Float, r: Float, col: String) = FlagShape.HalfCircle(x, y, r, cStr(col))
        fun stShape(x: Float, y: Float, r: Float, col: String, pts: Int = 5) = FlagShape.Star(x, y, r, cStr(col), pts)
        fun p(pts: List<Float>, col: String) = FlagShape.Poly(pts, cStr(col))
        fun l(x1: Float, y1: Float, x2: Float, y2: Float, col: String, w: Float) = FlagShape.Line(x1, y1, x2, y2, cStr(col), w)
        fun u(x: Float, y: Float, w: Float, h: Float) = FlagShape.Union(x, y, w, h)

        val usaDots = buildList<FlagShape> {
            add(r(0f, 0f, 0.4f, 7f / 13f, "#3C3B6E"))
            for (row in 0 until 4) for (col in 0 until 5) {
                add(ci(0.045f + col * 0.075f, 0.07f + row * 0.13f, 0.02f, "#FFFFFF"))
            }
        }
        val korea = buildList<FlagShape> {
            add(ci(0.5f, 0.5f, 0.2f, "#CD2E3A"))
            add(hc(0.5f, 0.5f, 0.2f, "#0047A0"))
            listOf(0.1f to 0.12f, 0.78f to 0.12f, 0.1f to 0.72f, 0.78f to 0.72f).forEach { (ux, vy) ->
                for (i in 0 until 3) add(r(ux, vy + i * 0.06f, 0.12f, 0.035f, "#000000"))
            }
        }

        f("India", "IND", "New Delhi", "India is the most populous country in the world.", h(listOf("#FF9933", "#FFFFFF", "#138808")), listOf(o(0.5f, 0.5f, 0.13f, "#000080", 0.03f)))
        f("Japan", "JPN", "Tokyo", "Japan is made up of more than 6,800 islands.", s("#FFFFFF"), listOf(ci(0.5f, 0.5f, 0.3f, "#BC002D")))
        f("France", "FRA", "Paris", "France is the most visited country in the world.", v(listOf("#0055A4", "#FFFFFF", "#EF4135")))
        f("Germany", "GER", "Berlin", "Germany shares borders with nine other countries.", h(listOf("#000000", "#DD0000", "#FFCE00")))
        f("Italy", "ITA", "Rome", "Vatican City, the smallest country in the world, sits inside Rome.", v(listOf("#009246", "#FFFFFF", "#CE2B37")))
        f("Brazil", "BRA", "Brasilia", "Brazil holds most of the Amazon rainforest.", s("#009C3B"), listOf(p(listOf(0.5f, 0.12f, 0.9f, 0.5f, 0.5f, 0.88f, 0.1f, 0.5f), "#FFDF00"), ci(0.5f, 0.5f, 0.2f, "#002776")))
        f("Canada", "CAN", "Ottawa", "Canada has the longest coastline of any country.", v(listOf("#D52B1E", "#FFFFFF", "#D52B1E"), listOf(1f, 2f, 1f)), listOf(stShape(0.5f, 0.5f, 0.3f, "#D52B1E", 7)))
        f("USA", "USA", "Washington, D.C.", "The United States has 50 states.", hCols(st(listOf("#B22234", "#FFFFFF"), 13)), usaDots)
        f("United Kingdom", "UK", "London", "Big Ben is the name of the bell, not the clock tower.", s("#012169"), listOf(u(0f, 0f, 1f, 1f)))
        f("Australia", "AUS", "Canberra", "Sydney is not the capital of Australia. Canberra is.", s("#00247D"), listOf(u(0f, 0f, 0.5f, 0.5f), stShape(0.25f, 0.78f, 0.12f, "#FFFFFF", 7), stShape(0.75f, 0.2f, 0.05f, "#FFFFFF", 7), stShape(0.62f, 0.48f, 0.05f, "#FFFFFF", 7), stShape(0.88f, 0.42f, 0.05f, "#FFFFFF", 7), stShape(0.75f, 0.78f, 0.05f, "#FFFFFF", 7)))
        f("China", "CHN", "Beijing", "China is home to the Great Wall, built over many centuries.", s("#DE2910"), listOf(stShape(0.17f, 0.27f, 0.16f, "#FFDE00"), stShape(0.34f, 0.1f, 0.045f, "#FFDE00"), stShape(0.4f, 0.2f, 0.045f, "#FFDE00"), stShape(0.4f, 0.34f, 0.045f, "#FFDE00"), stShape(0.34f, 0.44f, 0.045f, "#FFDE00")))
        f("Russia", "RUS", "Moscow", "Russia spans eleven time zones.", h(listOf("#FFFFFF", "#0039A6", "#D52B1E")))
        f("Mexico", "MEX", "Mexico City", "Mexico City is built on top of an ancient lake.", v(listOf("#006847", "#FFFFFF", "#CE1126")), listOf(ci(0.5f, 0.5f, 0.1f, "#8B5A2B")))
        f("Spain", "ESP", "Madrid", "Spain holds the La Tomatina tomato-throwing festival every year.", h(listOf("#AA151B", "#F1BF00", "#AA151B"), listOf(1f, 2f, 1f)))
        f("Argentina", "ARG", "Buenos Aires", "The tango began in the Buenos Aires region.", h(listOf("#74ACDF", "#FFFFFF", "#74ACDF")), listOf(ci(0.5f, 0.5f, 0.1f, "#F6B40E")))
        f("Nigeria", "NGA", "Abuja", "Nigeria is the most populous country in Africa.", v(listOf("#008751", "#FFFFFF", "#008751")))
        f("Egypt", "EGY", "Cairo", "The Great Pyramid of Giza is in Egypt.", h(listOf("#CE1126", "#FFFFFF", "#000000")), listOf(ci(0.5f, 0.5f, 0.09f, "#C09300")))
        f("Turkey", "TUR", "Ankara", "Istanbul spans two continents, but Ankara is the capital.", s("#E30A17"), listOf(ci(0.38f, 0.5f, 0.25f, "#FFFFFF"), ci(0.46f, 0.5f, 0.2f, "#E30A17"), stShape(0.62f, 0.5f, 0.1f, "#FFFFFF")))
        f("Saudi Arabia", "KSA", "Riyadh", "Saudi Arabia has no permanent rivers.", s("#006C35"), listOf(r(0.2f, 0.62f, 0.6f, 0.07f, "#FFFFFF"), r(0.25f, 0.36f, 0.5f, 0.07f, "#FFFFFF")))
        f("South Korea", "KOR", "Seoul", "South Korea is the home of K-pop and kimchi.", s("#FFFFFF"), korea)
        f("Thailand", "THA", "Bangkok", "Bangkok has one of the longest city names in the world.", h(listOf("#A51931", "#F4F5F8", "#2D2A4A", "#F4F5F8", "#A51931"), listOf(1f, 1f, 2f, 1f, 1f)))
        f("Pakistan", "PAK", "Islamabad", "K2, the second highest mountain on Earth, is on the Pakistan border.", s("#01411C"), listOf(r(0f, 0f, 0.25f, 1f, "#FFFFFF"), ci(0.62f, 0.5f, 0.2f, "#FFFFFF"), ci(0.68f, 0.46f, 0.17f, "#01411C"), stShape(0.74f, 0.36f, 0.07f, "#FFFFFF")))
        f("Bangladesh", "BAN", "Dhaka", "Cox's Bazar in Bangladesh is one of the longest natural sea beaches.", s("#006A4E"), listOf(ci(0.45f, 0.5f, 0.22f, "#F42A41")))
        f("Sweden", "SWE", "Stockholm", "The Nobel Prizes are presented in Stockholm each year.", s("#006AA7"), listOf(r(0f, 0.4f, 1f, 0.2f, "#FECC00"), r(0.27f, 0f, 0.14f, 1f, "#FECC00")))
        f("Norway", "NOR", "Oslo", "Norway is famous for its deep fjords.", s("#BA0C2F"), listOf(r(0f, 0.36f, 1f, 0.28f, "#FFFFFF"), r(0.22f, 0f, 0.2f, 1f, "#FFFFFF"), r(0f, 0.43f, 1f, 0.14f, "#00205B"), r(0.27f, 0f, 0.1f, 1f, "#00205B")))
        f("Finland", "FIN", "Helsinki", "Finland has nearly 188,000 lakes.", s("#FFFFFF"), listOf(r(0f, 0.36f, 1f, 0.28f, "#003580"), r(0.25f, 0f, 0.2f, 1f, "#003580")))
        f("Denmark", "DEN", "Copenhagen", "The flag of Denmark is one of the oldest national flags still in use.", s("#C8102E"), listOf(r(0f, 0.4f, 1f, 0.2f, "#FFFFFF"), r(0.28f, 0f, 0.14f, 1f, "#FFFFFF")))
        f("Switzerland", "SUI", "Bern", "Switzerland has four national languages.", s("#DA291C"), listOf(r(0.42f, 0.2f, 0.16f, 0.6f, "#FFFFFF"), r(0.2f, 0.42f, 0.6f, 0.16f, "#FFFFFF")))
        f("Netherlands", "NED", "Amsterdam", "A large part of the Netherlands lies below sea level.", h(listOf("#AE1C28", "#FFFFFF", "#21468B")))
        f("Belgium", "BEL", "Brussels", "Belgium is famous for chocolate, waffles and fries.", v(listOf("#000000", "#FAE042", "#ED2939")))
        f("Poland", "POL", "Warsaw", "Marie Curie was born in Warsaw.", h(listOf("#FFFFFF", "#DC143C")))
        f("Greece", "GRE", "Athens", "The first modern Olympic Games were held in Athens in 1896.", hCols(st(listOf("#0D5EAF", "#FFFFFF"), 9)), listOf(r(0f, 0f, 0.37f, 5f / 9f, "#0D5EAF"), r(0.14f, 0f, 0.09f, 5f / 9f, "#FFFFFF"), r(0f, 0.23f, 0.37f, 0.09f, "#FFFFFF")))
        f("Portugal", "POR", "Lisbon", "Lisbon is one of the oldest capital cities in Europe.", v(listOf("#006600", "#FF0000"), listOf(2f, 3f)), listOf(ci(0.4f, 0.5f, 0.14f, "#FFE000"), ci(0.4f, 0.5f, 0.09f, "#FFFFFF")))
        f("Ireland", "IRL", "Dublin", "Ireland is known as the Emerald Isle.", v(listOf("#169B62", "#FFFFFF", "#FF883E")))
        f("Austria", "AUT", "Vienna", "Vienna is known as the City of Music.", h(listOf("#ED2939", "#FFFFFF", "#ED2939")))
        f("Ukraine", "UKR", "Kyiv", "Ukraine is the second largest country in Europe by area.", h(listOf("#0057B7", "#FFD700")))
        f("Colombia", "COL", "Bogota", "Colombia is one of the world's top coffee producers.", h(listOf("#FCD116", "#003893", "#CE1126"), listOf(2f, 1f, 1f)))
        f("Peru", "PER", "Lima", "Machu Picchu, the ancient Inca city, is in Peru.", v(listOf("#D91023", "#FFFFFF", "#D91023")))
        f("Chile", "CHL", "Santiago", "Chile is one of the longest and thinnest countries on Earth.", h(listOf("#FFFFFF", "#D52B1E")), listOf(r(0f, 0f, 0.33f, 0.5f, "#0039A6"), stShape(0.165f, 0.25f, 0.1f, "#FFFFFF")))
        f("Cuba", "CUB", "Havana", "Cuba is the largest island in the Caribbean.", h(listOf("#002A8F", "#FFFFFF", "#002A8F", "#FFFFFF", "#002A8F")), listOf(p(listOf(0f, 0f, 0.43f, 0.5f, 0f, 1f), "#CF142B"), stShape(0.14f, 0.5f, 0.09f, "#FFFFFF")))
        f("Kenya", "KEN", "Nairobi", "Every year, huge herds of wildebeest cross into Kenya's Maasai Mara.", h(listOf("#000000", "#FFFFFF", "#BB0000", "#FFFFFF", "#006600"), listOf(3f, 0.4f, 3.2f, 0.4f, 3f)), listOf(ci(0.5f, 0.5f, 0.15f, "#BB0000"), ci(0.5f, 0.5f, 0.06f, "#000000")))
        f("Ethiopia", "ETH", "Addis Ababa", "Ethiopia is regarded as the birthplace of coffee.", h(listOf("#078930", "#FCDD09", "#DA121A")), listOf(ci(0.5f, 0.5f, 0.2f, "#0F47AF"), stShape(0.5f, 0.5f, 0.12f, "#FCDD09")))
        f("Morocco", "MAR", "Rabat", "The University of al-Qarawiyyin in Fez, Morocco, is one of the oldest in the world.", s("#C1272D"), listOf(stShape(0.5f, 0.5f, 0.2f, "#006233", 5)))
        f("New Zealand", "NZL", "Wellington", "New Zealand has long had more sheep than people.", s("#00247D"), listOf(u(0f, 0f, 0.5f, 0.5f), stShape(0.75f, 0.28f, 0.06f, "#CC142B", 5), stShape(0.65f, 0.55f, 0.06f, "#CC142B", 5), stShape(0.85f, 0.52f, 0.06f, "#CC142B", 5), stShape(0.75f, 0.8f, 0.07f, "#CC142B", 5)))
        f("Vietnam", "VIE", "Hanoi", "Vietnam is one of the biggest coffee exporters in the world.", s("#DA251D"), listOf(stShape(0.5f, 0.5f, 0.3f, "#FFFF00")))
        f("Philippines", "PHI", "Manila", "The Philippines is made up of more than 7,000 islands.", h(listOf("#0038A8", "#CE1126")), listOf(p(listOf(0f, 0f, 0.45f, 0.5f, 0f, 1f), "#FFFFFF"), ci(0.14f, 0.5f, 0.07f, "#FCD116")))
        f("UAE", "UAE", "Abu Dhabi", "The Burj Khalifa in Dubai, UAE, is the tallest building in the world.", h(listOf("#00732F", "#FFFFFF", "#000000")), listOf(r(0f, 0f, 0.25f, 1f, "#FF0000")))
        f("Jamaica", "JAM", "Kingston", "Jamaica is the home of reggae music.", s("#000000"), listOf(p(listOf(0f, 0f, 1f, 0f, 0.5f, 0.5f), "#009B3A"), p(listOf(0f, 1f, 1f, 1f, 0.5f, 0.5f), "#009B3A"), l(0f, 0f, 1f, 1f, "#FED100", 0.22f), l(0f, 1f, 1f, 0f, "#FED100", 0.22f)))
        f("Hungary", "HUN", "Budapest", "The Danube splits Budapest into two parts, Buda and Pest.", h(listOf("#CD2A3E", "#FFFFFF", "#436F4D")))
        f("Czechia", "CZE", "Prague", "Prague Castle is one of the largest castle complexes in the world.", h(listOf("#FFFFFF", "#D7141A")), listOf(p(listOf(0f, 0f, 0.5f, 0.5f, 0f, 1f), "#11457E")))
        f("Iceland", "ISL", "Reykjavik", "Reykjavik is the northernmost capital of a sovereign country.", s("#02529C"), listOf(r(0f, 0.36f, 1f, 0.28f, "#FFFFFF"), r(0.22f, 0f, 0.2f, 1f, "#FFFFFF"), r(0f, 0.43f, 1f, 0.14f, "#DC1E35"), r(0.27f, 0f, 0.1f, 1f, "#DC1E35")))
        f("Indonesia", "IDN", "Jakarta", "Indonesia is made up of more than 17,000 islands.", h(listOf("#FF0000", "#FFFFFF")))
        f("Romania", "ROU", "Bucharest", "The Palace of the Parliament in Bucharest is one of the largest administrative buildings in the world.", v(listOf("#002B7F", "#FCD116", "#CE1126")))
        f("Bulgaria", "BUL", "Sofia", "The Cyrillic alphabet was developed in medieval Bulgaria.", h(listOf("#FFFFFF", "#00966E", "#D62612")))
        f("Lithuania", "LTU", "Vilnius", "Lithuania is the largest of the three Baltic countries.", h(listOf("#FDB913", "#006A44", "#C1272D")))
        f("Estonia", "EST", "Tallinn", "In Estonia, people can even vote over the internet.", h(listOf("#0072CE", "#000000", "#FFFFFF")))
        f("Latvia", "LAT", "Riga", "Riga has one of the largest collections of Art Nouveau buildings in Europe.", h(listOf("#9E3039", "#FFFFFF", "#9E3039"), listOf(2f, 1f, 2f)))
        f("Luxembourg", "LUX", "Luxembourg City", "Luxembourg is one of the smallest countries in Europe.", h(listOf("#EF3340", "#FFFFFF", "#00A3E0")))
        f("Niger", "NIG", "Niamey", "Niger is named after the Niger River.", h(listOf("#E05206", "#FFFFFF", "#0DB02B")), listOf(ci(0.5f, 0.5f, 0.1f, "#E05206")))
        f("Armenia", "ARM", "Yerevan", "Armenia was the first country to make Christianity its state religion, in 301.", h(listOf("#D90012", "#0033A0", "#F2A800")))
        f("Sierra Leone", "SLE", "Freetown", "Freetown was founded in 1792 as a home for freed slaves.", h(listOf("#1EB53A", "#FFFFFF", "#0072C6")))
        f("Mali", "MLI", "Bamako", "Timbuktu in Mali was a famous centre of learning in the Middle Ages.", v(listOf("#14B53A", "#FCD116", "#CE1126")))
        f("Guinea", "GUI", "Conakry", "The Niger River begins in Guinea.", v(listOf("#CE1126", "#FCD116", "#009460")))
        f("Senegal", "SEN", "Dakar", "Dakar is the westernmost capital on mainland Africa.", v(listOf("#00853F", "#FDEF42", "#E31B23")), listOf(stShape(0.5f, 0.5f, 0.12f, "#00853F")))
        f("Ghana", "GHA", "Accra", "Ghana was the first country in sub-Saharan Africa to gain independence from colonial rule, in 1957.", h(listOf("#CE1126", "#FCD116", "#006B3F")), listOf(stShape(0.5f, 0.5f, 0.14f, "#000000")))
        f("Cameroon", "CMR", "Yaounde", "Cameroon is called Africa in miniature because of its varied landscapes.", v(listOf("#007A5E", "#CE1126", "#FCD116")), listOf(stShape(0.5f, 0.5f, 0.12f, "#FCD116")))
        f("Ivory Coast", "CIV", "Yamoussoukro", "Yamoussoukro is the capital, but Abidjan is the biggest city.", v(listOf("#F77F00", "#FFFFFF", "#009E60")))
        f("Chad", "CHA", "N'Djamena", "Lake Chad, which gave the country its name, has shrunk a lot in recent decades.", v(listOf("#002664", "#FECB00", "#C60C30")))
        f("Gabon", "GAB", "Libreville", "Libreville means free town in French.", h(listOf("#009E60", "#FCD116", "#3A75C4")))
        f("Madagascar", "MAD", "Antananarivo", "Madagascar is the fourth largest island in the world.", h(listOf("#FC3D32", "#007E3A")), listOf(r(0f, 0f, 0.33f, 1f, "#FFFFFF")))
        f("Burkina Faso", "BFA", "Ouagadougou", "Burkina Faso means land of upright people.", h(listOf("#EF2B2D", "#009E49")), listOf(stShape(0.5f, 0.5f, 0.14f, "#FCD116")))
        f("Mauritius", "MRI", "Port Louis", "Mauritius was the only home of the dodo, a bird that is now extinct.", h(listOf("#EA2839", "#1A206D", "#FFD500", "#00A551")))
        f("Bolivia", "BOL", "Sucre", "Sucre is the constitutional capital, while La Paz is the seat of government.", h(listOf("#D52B1E", "#F9E300", "#007934")))
        f("Ecuador", "ECU", "Quito", "Ecuador is named after the equator, which passes through it.", h(listOf("#FFDD00", "#034EA2", "#ED1C24"), listOf(2f, 1f, 1f)))
        f("Venezuela", "VEN", "Caracas", "Angel Falls in Venezuela is the tallest waterfall in the world.", h(listOf("#FFCC00", "#00247D", "#CF142B")), listOf(stShape(0.5f, 0.5f, 0.06f, "#FFFFFF")))
        f("Paraguay", "PAR", "Asuncion", "Paraguay is one of only two landlocked countries in South America.", h(listOf("#D52B1E", "#FFFFFF", "#0038A8")), listOf(o(0.5f, 0.5f, 0.09f, "#2A7A3B", 0.025f)))
        f("Costa Rica", "CRC", "San Jose", "Costa Rica abolished its army in 1948.", h(listOf("#002B7F", "#FFFFFF", "#CE1126", "#FFFFFF", "#002B7F"), listOf(1f, 1f, 2f, 1f, 1f)))
        f("Guatemala", "GUA", "Guatemala City", "Guatemala is home to the ancient Maya city of Tikal.", v(listOf("#4997D0", "#FFFFFF", "#4997D0")), listOf(o(0.5f, 0.5f, 0.1f, "#7A9A3A", 0.025f)))
        f("Kuwait", "KUW", "Kuwait City", "The Kuwaiti dinar is one of the most valuable currencies in the world.", h(listOf("#007A3D", "#FFFFFF", "#CE1126")), listOf(p(listOf(0f, 0f, 0.25f, 0.33f, 0.25f, 0.67f, 0f, 1f), "#000000")))
        f("Yemen", "YEM", "Sanaa", "Sanaa is one of the oldest continuously inhabited cities in the world.", h(listOf("#CE1126", "#FFFFFF", "#000000")))
        f("Myanmar", "MYA", "Naypyidaw", "Myanmar moved its capital to Naypyidaw in 2006.", h(listOf("#FECB00", "#34B233", "#EA2839")), listOf(stShape(0.5f, 0.5f, 0.3f, "#FFFFFF")))
        f("Afghanistan", "AFG", "Kabul", "The Hindu Kush mountains run through Afghanistan.", v(listOf("#000000", "#BE0000", "#007A36")), listOf(ci(0.5f, 0.5f, 0.1f, "#FFFFFF")))
        f("Bahrain", "BRN", "Manama", "Bahrain is an island country made up of more than 30 islands.", s("#CE1126"), listOf(r(0f, 0f, 0.22f, 1f, "#FFFFFF"), p(listOf(0.22f, 0.0f, 0.36f, 0.1f, 0.22f, 0.2f), "#FFFFFF"), p(listOf(0.22f, 0.2f, 0.36f, 0.3f, 0.22f, 0.4f), "#FFFFFF"), p(listOf(0.22f, 0.4f, 0.36f, 0.5f, 0.22f, 0.6f), "#FFFFFF"), p(listOf(0.22f, 0.6f, 0.36f, 0.7f, 0.22f, 0.8f), "#FFFFFF"), p(listOf(0.22f, 0.8f, 0.36f, 0.9f, 0.22f, 1.0f), "#FFFFFF")))
        f("Bhutan", "BTN", "Thimphu", "Bhutan measures its success with Gross National Happiness.", s("#FF8000"), listOf(p(listOf(0f, 0f, 1f, 0f, 0f, 1f), "#FFD520"), ci(0.5f, 0.5f, 0.14f, "#FFFFFF")))
        f("Brunei", "BRU", "Bandar Seri Begawan", "Brunei is on the island of Borneo and is ruled by a sultan.", s("#F7E017"), listOf(p(listOf(0f, 0.1f, 0f, 0.35f, 1f, 0.9f, 1f, 0.65f), "#FFFFFF"), p(listOf(0f, 0.35f, 0f, 0.5f, 1f, 1f, 1f, 0.9f), "#000000"), ci(0.5f, 0.5f, 0.12f, "#CF1126")))
        f("Cambodia", "KHM", "Phnom Penh", "Angkor Wat in Cambodia is the largest religious monument in the world.", h(listOf("#032EA1", "#E00025", "#032EA1"), listOf(1f, 2f, 1f)), listOf(r(0.37f, 0.37f, 0.26f, 0.26f, "#FFFFFF")))
        f("Georgia", "GEO", "Tbilisi", "Georgia is one of the oldest wine-making regions in the world.", s("#FFFFFF"), listOf(r(0.44f, 0f, 0.12f, 1f, "#FF0000"), r(0f, 0.44f, 1f, 0.12f, "#FF0000"), r(0.175f, 0.208f, 0.09f, 0.024f, "#FF0000"), r(0.208f, 0.175f, 0.024f, 0.09f, "#FF0000"), r(0.735f, 0.208f, 0.09f, 0.024f, "#FF0000"), r(0.768f, 0.175f, 0.024f, 0.09f, "#FF0000"), r(0.175f, 0.768f, 0.09f, 0.024f, "#FF0000"), r(0.208f, 0.735f, 0.024f, 0.09f, "#FF0000"), r(0.735f, 0.768f, 0.09f, 0.024f, "#FF0000"), r(0.768f, 0.735f, 0.024f, 0.09f, "#FF0000")))
        f("Iran", "IRN", "Tehran", "Iran was once known as Persia.", h(listOf("#239F40", "#FFFFFF", "#DA0000")), listOf(o(0.5f, 0.5f, 0.06f, "#DA0000", 0.02f)))
        f("Iraq", "IRQ", "Baghdad", "Ancient Mesopotamia, one of the first civilisations, was in what is now Iraq.", h(listOf("#CE1126", "#FFFFFF", "#000000")), listOf(r(0.34f, 0.45f, 0.32f, 0.09f, "#007A3D")))
        f("Israel", "ISR", "Jerusalem", "The Dead Sea, shared by Israel and Jordan, is the lowest point on land.", s("#FFFFFF"), listOf(r(0f, 0.1f, 1f, 0.12f, "#0038B8"), r(0f, 0.78f, 1f, 0.12f, "#0038B8"), p(listOf(0.5f, 0.3f, 0.66f, 0.58f, 0.34f, 0.58f), "#0038B8"), p(listOf(0.34f, 0.42f, 0.66f, 0.42f, 0.5f, 0.7f), "#0038B8")))
        f("Jordan", "JOR", "Amman", "Petra, the rose-red city carved into rock, is in Jordan.", h(listOf("#000000", "#FFFFFF", "#007A3D")), listOf(p(listOf(0f, 0f, 0.5f, 0.5f, 0f, 1f), "#CE1126"), stShape(0.17f, 0.5f, 0.06f, "#FFFFFF", 7)))
        f("Kazakhstan", "KAZ", "Astana", "Kazakhstan is the largest landlocked country in the world.", s("#00AFCA"), listOf(ci(0.5f, 0.42f, 0.17f, "#FEC50C"), r(0.2f, 0.8f, 0.6f, 0.05f, "#FEC50C")))
        f("Kyrgyzstan", "KGZ", "Bishkek", "About 90 percent of Kyrgyzstan is covered by mountains.", s("#E8112D"), listOf(ci(0.5f, 0.5f, 0.22f, "#FFEF00"), ci(0.5f, 0.5f, 0.12f, "#E8112D")))
        f("Laos", "LAO", "Vientiane", "Laos is the only landlocked country in Southeast Asia.", h(listOf("#CE1126", "#002868", "#CE1126"), listOf(1f, 2f, 1f)), listOf(ci(0.5f, 0.5f, 0.17f, "#FFFFFF")))
        f("Lebanon", "LBN", "Beirut", "The cedar tree on the flag of Lebanon is a symbol of the country.", h(listOf("#ED1C24", "#FFFFFF", "#ED1C24"), listOf(1f, 2f, 1f)), listOf(p(listOf(0.5f, 0.25f, 0.62f, 0.55f, 0.38f, 0.55f), "#00A651"), p(listOf(0.5f, 0.35f, 0.66f, 0.68f, 0.34f, 0.68f), "#00A651"), r(0.48f, 0.68f, 0.04f, 0.08f, "#6B3E1A")))
        f("Malaysia", "MYS", "Kuala Lumpur", "The Petronas Towers in Kuala Lumpur were the tallest buildings in the world from 1998 to 2004.", hCols(st(listOf("#CC0001", "#FFFFFF"), 14)), listOf(r(0f, 0f, 0.5f, 8f / 14f, "#010066"), ci(0.2f, 0.28f, 0.14f, "#FFCC00"), ci(0.24f, 0.28f, 0.115f, "#010066"), stShape(0.34f, 0.28f, 0.09f, "#FFCC00", 8)))
        f("Maldives", "MDV", "Male", "The Maldives is the lowest country in the world, only about 1.5 metres above sea level on average.", s("#D21034"), listOf(r(0.2f, 0.2f, 0.6f, 0.6f, "#007E3A"), ci(0.5f, 0.5f, 0.14f, "#FFFFFF"), ci(0.55f, 0.5f, 0.12f, "#007E3A")))
        f("Mongolia", "MNG", "Ulaanbaatar", "Ulaanbaatar is the coldest capital city in the world.", v(listOf("#C4272F", "#015197", "#C4272F")), listOf(ci(0.17f, 0.3f, 0.04f, "#F9CF02"), r(0.14f, 0.38f, 0.06f, 0.3f, "#F9CF02")))
        f("Nepal", "NPL", "Kathmandu", "Mount Everest, the highest mountain on Earth, is on the border of Nepal.", s("#003893"), listOf(p(listOf(0.12f, 0.06f, 0.12f, 0.94f, 0.6f, 0.94f, 0.33f, 0.62f, 0.66f, 0.62f), "#DC143C"), ci(0.25f, 0.3f, 0.05f, "#FFFFFF"), ci(0.25f, 0.75f, 0.06f, "#FFFFFF")))
        f("North Korea", "PRK", "Pyongyang", "North Korea and South Korea share the Korean peninsula.", h(listOf("#024FA2", "#FFFFFF", "#ED1C27", "#FFFFFF", "#024FA2"), listOf(6f, 1f, 18f, 1f, 6f)), listOf(ci(0.35f, 0.5f, 0.2f, "#FFFFFF"), stShape(0.35f, 0.5f, 0.16f, "#ED1C27")))
        f("Oman", "OMN", "Muscat", "Oman is known for frankincense, a sweet-smelling resin.", h(listOf("#FFFFFF", "#DB161B", "#008000")), listOf(r(0f, 0f, 0.25f, 1f, "#DB161B")))
        f("Qatar", "QAT", "Doha", "Qatar hosted the FIFA World Cup in 2022.", s("#8D1B3D"), listOf(r(0f, 0f, 0.3f, 1f, "#FFFFFF"), p(listOf(0.3f, 0f, 0.42f, 0.0555f, 0.3f, 0.1111f), "#FFFFFF"), p(listOf(0.3f, 0.1111f, 0.42f, 0.1667f, 0.3f, 0.2222f), "#FFFFFF"), p(listOf(0.3f, 0.2222f, 0.42f, 0.2778f, 0.3f, 0.3333f), "#FFFFFF"), p(listOf(0.3f, 0.3333f, 0.42f, 0.3889f, 0.3f, 0.4444f), "#FFFFFF"), p(listOf(0.3f, 0.4444f, 0.42f, 0.5f, 0.3f, 0.5556f), "#FFFFFF"), p(listOf(0.3f, 0.5556f, 0.42f, 0.6111f, 0.3f, 0.6667f), "#FFFFFF"), p(listOf(0.3f, 0.6667f, 0.42f, 0.7222f, 0.3f, 0.7778f), "#FFFFFF"), p(listOf(0.3f, 0.7778f, 0.42f, 0.8333f, 0.3f, 0.8889f), "#FFFFFF"), p(listOf(0.3f, 0.8889f, 0.42f, 0.9444f, 0.3f, 1f), "#FFFFFF")))
        f("Singapore", "SGP", "Singapore", "Singapore is both a city and a country.", h(listOf("#EF3340", "#FFFFFF")), listOf(ci(0.17f, 0.25f, 0.14f, "#FFFFFF"), ci(0.21f, 0.25f, 0.12f, "#EF3340"), stShape(0.34f, 0.16f, 0.03f, "#FFFFFF"), stShape(0.4f, 0.25f, 0.03f, "#FFFFFF"), stShape(0.34f, 0.34f, 0.03f, "#FFFFFF"), stShape(0.28f, 0.28f, 0.03f, "#FFFFFF"), stShape(0.28f, 0.16f, 0.03f, "#FFFFFF")))
        f("Sri Lanka", "LKA", "Sri Jayawardenepura Kotte", "Sri Lanka is famous for its tea, once known as Ceylon tea.", s("#FFBE29"), listOf(r(0.03f, 0.04f, 0.94f, 0.92f, "#8D153A"), r(0.06f, 0.08f, 0.1f, 0.84f, "#00534E"), r(0.18f, 0.08f, 0.1f, 0.84f, "#EB7400"), ci(0.62f, 0.5f, 0.13f, "#FFBE29")))
        f("Syria", "SYR", "Damascus", "Damascus is one of the oldest continuously inhabited cities in the world.", h(listOf("#007A3D", "#FFFFFF", "#000000")), listOf(stShape(0.34f, 0.5f, 0.07f, "#CE1126"), stShape(0.5f, 0.5f, 0.07f, "#CE1126"), stShape(0.66f, 0.5f, 0.07f, "#CE1126")))
        f("Tajikistan", "TJK", "Dushanbe", "More than 90 percent of Tajikistan is mountains.", h(listOf("#CC0000", "#FFFFFF", "#006600"), listOf(2f, 3f, 2f)), listOf(ci(0.5f, 0.5f, 0.07f, "#F8C300")))
        f("Timor-Leste", "TLS", "Dili", "Timor-Leste is one of the youngest countries in the world, independent since 2002.", s("#DC241F"), listOf(p(listOf(0f, 0f, 0.5f, 0.5f, 0f, 1f), "#FFC72C"), p(listOf(0f, 0f, 0.33f, 0.5f, 0f, 1f), "#000000"), stShape(0.1f, 0.5f, 0.07f, "#FFFFFF")))
        f("Turkmenistan", "TKM", "Ashgabat", "Turkmenistan is famous for its Akhal-Teke horses.", s("#00843D"), listOf(r(0.1f, 0f, 0.12f, 1f, "#D22630"), ci(0.55f, 0.2f, 0.1f, "#FFFFFF"), ci(0.58f, 0.2f, 0.085f, "#00843D")))
        f("Uzbekistan", "UZB", "Tashkent", "The Silk Road cities of Samarkand and Bukhara are in Uzbekistan.", h(listOf("#0099B5", "#CE1126", "#FFFFFF", "#CE1126", "#1EB53A"), listOf(8f, 1f, 8f, 1f, 8f)), listOf(ci(0.15f, 0.14f, 0.07f, "#FFFFFF"), ci(0.17f, 0.14f, 0.06f, "#0099B5")))
        f("Azerbaijan", "AZE", "Baku", "Baku is called the City of Winds.", h(listOf("#00B5E2", "#EF3340", "#509E2F")), listOf(ci(0.47f, 0.5f, 0.09f, "#FFFFFF"), ci(0.49f, 0.5f, 0.075f, "#EF3340"), stShape(0.56f, 0.5f, 0.04f, "#FFFFFF", 8)))
        f("Cyprus", "CYP", "Nicosia", "Cyprus is the third largest island in the Mediterranean Sea.", s("#FFFFFF"), listOf(p(listOf(0.22f, 0.5f, 0.35f, 0.38f, 0.55f, 0.4f, 0.78f, 0.4f, 0.7f, 0.52f, 0.5f, 0.58f, 0.3f, 0.58f), "#D57800"), l(0.35f, 0.72f, 0.5f, 0.8f, "#4E8B3A", 0.025f), l(0.5f, 0.8f, 0.65f, 0.72f, "#4E8B3A", 0.025f)))
        f("Albania", "ALB", "Tirana", "Albania is nicknamed the Land of the Eagles.", s("#E41E20"), listOf(p(listOf(0.5f, 0.25f, 0.65f, 0.5f, 0.5f, 0.75f, 0.35f, 0.5f), "#000000")))
        f("Andorra", "AND", "Andorra la Vella", "Andorra la Vella is one of the highest capital cities in Europe.", v(listOf("#10069F", "#FEDD00", "#D50032")), listOf(r(0.44f, 0.4f, 0.12f, 0.2f, "#B22222")))
        f("Belarus", "BLR", "Minsk", "The Belovezhskaya Forest in Belarus is home to the European bison.", h(listOf("#C8313E", "#4AA657"), listOf(2f, 1f)), listOf(r(0f, 0f, 0.1f, 1f, "#FFFFFF"), r(0.03f, 0.1f, 0.04f, 0.8f, "#C8313E")))
        f("Bosnia and Herzegovina", "BIH", "Sarajevo", "Sarajevo hosted the 1984 Winter Olympics.", s("#002395"), listOf(p(listOf(0.3f, 0f, 0.8f, 0f, 0.8f, 1f), "#FECB00"), stShape(0.35f, 0.1f, 0.03f, "#FFFFFF"), stShape(0.45f, 0.3f, 0.03f, "#FFFFFF"), stShape(0.55f, 0.5f, 0.03f, "#FFFFFF"), stShape(0.65f, 0.7f, 0.03f, "#FFFFFF"), stShape(0.75f, 0.9f, 0.03f, "#FFFFFF")))
        f("Croatia", "HRV", "Zagreb", "Croatia has more than 1,000 islands.", h(listOf("#FF0000", "#FFFFFF", "#171796")), listOf(r(0.4f, 0.3f, 0.2f, 0.28f, "#FF0000"), r(0.4f, 0.3f, 0.05f, 0.07f, "#FFFFFF"), r(0.5f, 0.3f, 0.05f, 0.07f, "#FFFFFF"), r(0.45f, 0.37f, 0.05f, 0.07f, "#FFFFFF"), r(0.55f, 0.37f, 0.05f, 0.07f, "#FFFFFF"), r(0.4f, 0.44f, 0.05f, 0.07f, "#FFFFFF"), r(0.5f, 0.44f, 0.05f, 0.07f, "#FFFFFF"), r(0.45f, 0.51f, 0.05f, 0.07f, "#FFFFFF"), r(0.55f, 0.51f, 0.05f, 0.07f, "#FFFFFF")))
        f("Malta", "MLT", "Valletta", "Malta is one of the smallest and most densely populated countries in the world.", v(listOf("#FFFFFF", "#CF142B")), listOf(r(0.09f, 0.16f, 0.12f, 0.04f, "#9A9A9A"), r(0.13f, 0.12f, 0.04f, 0.12f, "#9A9A9A")))
        f("Moldova", "MDA", "Chisinau", "Moldova has one of the largest underground wine cellars in the world.", v(listOf("#0046AE", "#FFD200", "#CC092F")), listOf(ci(0.5f, 0.5f, 0.08f, "#A0522D")))
        f("Monaco", "MCO", "Monaco", "Monaco is the second smallest country in the world, after Vatican City.", h(listOf("#CE1126", "#FFFFFF")))
        f("Montenegro", "MNE", "Podgorica", "Montenegro means Black Mountain.", s("#C40308"), listOf(r(0.03f, 0.04f, 0.94f, 0.92f, "#D4AF37"), r(0.06f, 0.08f, 0.88f, 0.84f, "#C40308"), ci(0.5f, 0.5f, 0.12f, "#D4AF37")))
        f("North Macedonia", "MKD", "Skopje", "Mother Teresa was born in Skopje.", s("#D20000"), listOf(l(0.5f, 0.5f, 0.5f, 0f, "#F8E92E", 0.06f), l(0.5f, 0.5f, 0.5f, 1f, "#F8E92E", 0.06f), l(0.5f, 0.5f, 0f, 0.5f, "#F8E92E", 0.06f), l(0.5f, 0.5f, 1f, 0.5f, "#F8E92E", 0.06f), l(0.5f, 0.5f, 0f, 0f, "#F8E92E", 0.06f), l(0.5f, 0.5f, 1f, 0f, "#F8E92E", 0.06f), l(0.5f, 0.5f, 0f, 1f, "#F8E92E", 0.06f), l(0.5f, 0.5f, 1f, 1f, "#F8E92E", 0.06f), ci(0.5f, 0.5f, 0.14f, "#F8E92E"), ci(0.5f, 0.5f, 0.09f, "#D20000")))
        f("San Marino", "SMR", "San Marino", "San Marino is one of the oldest republics in the world.", h(listOf("#FFFFFF", "#5EB6E4")), listOf(ci(0.5f, 0.5f, 0.07f, "#C9A227")))
        f("Serbia", "SRB", "Belgrade", "Belgrade is one of the oldest cities in Europe.", h(listOf("#C6363C", "#0C4076", "#FFFFFF")), listOf(r(0.17f, 0.28f, 0.14f, 0.4f, "#C6363C"), ci(0.24f, 0.4f, 0.03f, "#EDB92E")))
        f("Slovakia", "SVK", "Bratislava", "Bratislava is the only capital city that borders two other countries.", h(listOf("#FFFFFF", "#0B4EA2", "#EE1C25")), listOf(r(0.17f, 0.28f, 0.2f, 0.4f, "#EE1C25"), r(0.265f, 0.32f, 0.02f, 0.28f, "#FFFFFF"), r(0.22f, 0.4f, 0.12f, 0.02f, "#FFFFFF")))
        f("Slovenia", "SVN", "Ljubljana", "More than half of Slovenia is covered by forest.", h(listOf("#FFFFFF", "#005DA4", "#ED1C24")), listOf(r(0.15f, 0.2f, 0.14f, 0.28f, "#005DA4"), ci(0.22f, 0.3f, 0.03f, "#FFFFFF")))
        f("Liechtenstein", "LIE", "Vaduz", "Liechtenstein is one of only two doubly landlocked countries in the world.", h(listOf("#002B7F", "#CE1126")), listOf(ci(0.2f, 0.25f, 0.07f, "#FFD83D")))
        f("Vatican City", "VAT", "Vatican City", "Vatican City is the smallest country in the world.", v(listOf("#FFE000", "#FFFFFF")), listOf(l(0.65f, 0.3f, 0.82f, 0.7f, "#B8860B", 0.025f), l(0.82f, 0.3f, 0.65f, 0.7f, "#9E9E9E", 0.025f), ci(0.73f, 0.25f, 0.06f, "#CE1126")))
        f("Algeria", "DZA", "Algiers", "Algeria is the largest country in Africa.", v(listOf("#006233", "#FFFFFF")), listOf(ci(0.5f, 0.5f, 0.2f, "#D21034"), ci(0.56f, 0.5f, 0.165f, "#FFFFFF"), stShape(0.55f, 0.5f, 0.07f, "#D21034")))
        f("Angola", "AGO", "Luanda", "The official language of Angola is Portuguese.", h(listOf("#CC092F", "#000000")), listOf(ci(0.5f, 0.5f, 0.11f, "#FFCB00")))
        f("Benin", "BEN", "Porto-Novo", "Porto-Novo is the capital of Benin, but Cotonou is the biggest city.", h(listOf("#FCD116", "#E8112D")), listOf(r(0f, 0f, 0.4f, 1f, "#008751")))
        f("Botswana", "BWA", "Gaborone", "Botswana is home to the Okavango Delta, a huge inland delta.", h(listOf("#75AADB", "#FFFFFF", "#000000", "#FFFFFF", "#75AADB"), listOf(9f, 1f, 4f, 1f, 9f)))
        f("Burundi", "BDI", "Gitega", "Burundi is one of the smallest countries in Africa.", s("#1EB53A"), listOf(p(listOf(0f, 0f, 1f, 0f, 0.5f, 0.5f), "#CE1126"), p(listOf(0f, 1f, 1f, 1f, 0.5f, 0.5f), "#CE1126"), l(0f, 0f, 1f, 1f, "#FFFFFF", 0.08f), l(1f, 0f, 0f, 1f, "#FFFFFF", 0.08f), ci(0.5f, 0.5f, 0.18f, "#FFFFFF"), stShape(0.5f, 0.45f, 0.04f, "#CE1126"), stShape(0.44f, 0.55f, 0.04f, "#CE1126"), stShape(0.56f, 0.55f, 0.04f, "#CE1126")))
        f("Cape Verde", "CPV", "Praia", "Cape Verde is a group of islands in the Atlantic Ocean.", h(listOf("#003893", "#FFFFFF", "#CF2027", "#FFFFFF", "#003893"), listOf(5f, 1f, 1f, 1f, 3f)), listOf(o(0.4f, 0.58f, 0.18f, "#F7D116", 0.03f)))
        f("Central African Republic", "CAF", "Bangui", "The Central African Republic is in the middle of Africa.", h(listOf("#003082", "#FFFFFF", "#289728", "#FFCE00")), listOf(r(0.45f, 0f, 0.1f, 1f, "#D21034"), stShape(0.1f, 0.12f, 0.06f, "#FFCE00")))
        f("Comoros", "COM", "Moroni", "Comoros is a volcanic island nation in the Indian Ocean.", h(listOf("#FFC61E", "#FFFFFF", "#CE1126", "#3A75C4")), listOf(p(listOf(0f, 0f, 0.5f, 0.5f, 0f, 1f), "#3D8E33"), ci(0.15f, 0.5f, 0.1f, "#FFFFFF"), ci(0.18f, 0.5f, 0.085f, "#3D8E33")))
        f("Republic of the Congo", "COG", "Brazzaville", "Brazzaville and Kinshasa are two of the closest capital cities in the world, facing each other across a river.", s("#FBDE4A"), listOf(p(listOf(0f, 0f, 0.67f, 0f, 0f, 1f), "#009543"), p(listOf(1f, 1f, 0.33f, 1f, 1f, 0f), "#DC241F")))
        f("DR Congo", "COD", "Kinshasa", "The Democratic Republic of the Congo has one of the largest rainforests in the world.", s("#007FFF"), listOf(l(0f, 1f, 1f, 0f, "#F7D618", 0.22f), l(0f, 1f, 1f, 0f, "#CE1021", 0.14f), stShape(0.15f, 0.18f, 0.1f, "#F7D618")))
        f("Djibouti", "DJI", "Djibouti", "Lake Assal in Djibouti is one of the saltiest lakes on Earth.", h(listOf("#6AB2E7", "#12AD2B")), listOf(p(listOf(0f, 0f, 0.5f, 0.5f, 0f, 1f), "#FFFFFF"), stShape(0.17f, 0.5f, 0.07f, "#D7141A")))
        f("Equatorial Guinea", "GNQ", "Malabo", "Equatorial Guinea is the only country in Africa where Spanish is an official language.", h(listOf("#3E9A00", "#FFFFFF", "#E32118")), listOf(p(listOf(0f, 0f, 0.25f, 0.5f, 0f, 1f), "#0073CE")))
        f("Eritrea", "ERI", "Asmara", "Asmara is a UNESCO World Heritage city known for its Art Deco buildings.", s("#FFFFFF"), listOf(p(listOf(0f, 0f, 1f, 0f, 1f, 0.5f), "#12AD2B"), p(listOf(0f, 1f, 1f, 1f, 1f, 0.5f), "#4189DD"), p(listOf(0f, 0f, 1f, 0.5f, 0f, 1f), "#EA0437")))
        f("Eswatini", "SWZ", "Mbabane", "Eswatini was called Swaziland until 2018.", h(listOf("#3E5EB9", "#FFD900", "#B10C0C", "#FFD900", "#3E5EB9"), listOf(3f, 1f, 6f, 1f, 3f)), listOf(r(0.38f, 0.43f, 0.24f, 0.14f, "#000000"), r(0.5f, 0.43f, 0.12f, 0.14f, "#FFFFFF")))
        f("Gambia", "GMB", "Banjul", "The Gambia is the smallest country on mainland Africa.", h(listOf("#CE1126", "#FFFFFF", "#0C1C8C", "#FFFFFF", "#3A7728"), listOf(6f, 1f, 4f, 1f, 6f)))
        f("Guinea-Bissau", "GNB", "Bissau", "Guinea-Bissau was once a Portuguese colony.", h(listOf("#FCD116", "#009E49")), listOf(r(0f, 0f, 0.33f, 1f, "#CE1126"), stShape(0.16f, 0.5f, 0.09f, "#000000")))
        f("Lesotho", "LSO", "Maseru", "Lesotho is completely surrounded by South Africa.", h(listOf("#00209F", "#FFFFFF", "#009543"), listOf(3f, 4f, 3f)), listOf(p(listOf(0.5f, 0.35f, 0.6f, 0.62f, 0.4f, 0.62f), "#000000")))
        f("Liberia", "LBR", "Monrovia", "Monrovia is named after US president James Monroe.", hCols(st(listOf("#BF0A30", "#FFFFFF"), 11)), listOf(r(0f, 0f, 0.3f, 5f / 11f, "#002868"), stShape(0.15f, 0.23f, 0.09f, "#FFFFFF")))
        f("Libya", "LBY", "Tripoli", "Libya is mostly covered by the Sahara Desert.", h(listOf("#E70013", "#000000", "#239E46"), listOf(1f, 2f, 1f)), listOf(ci(0.5f, 0.5f, 0.14f, "#FFFFFF"), ci(0.54f, 0.5f, 0.12f, "#000000"), stShape(0.58f, 0.5f, 0.05f, "#FFFFFF")))
        f("Malawi", "MWI", "Lilongwe", "Lake Malawi has more fish species than any other lake in the world.", h(listOf("#000000", "#CE1126", "#339E35")), listOf(ci(0.5f, 0.33f, 0.12f, "#CE1126")))
        f("Mauritania", "MRT", "Nouakchott", "Mauritania has a famous iron ore train that is more than two kilometres long.", h(listOf("#C8102E", "#00A95C", "#C8102E"), listOf(1f, 8f, 1f)), listOf(hc(0.5f, 0.42f, 0.18f, "#FFC400"), hc(0.5f, 0.38f, 0.16f, "#00A95C"), stShape(0.5f, 0.3f, 0.05f, "#FFC400")))
        f("Mozambique", "MOZ", "Maputo", "Mozambique has a long coast on the Indian Ocean.", h(listOf("#007168", "#FFFFFF", "#000000", "#FFFFFF", "#FCE100"), listOf(3f, 0.3f, 3f, 0.3f, 3f)), listOf(p(listOf(0f, 0f, 0.4f, 0.5f, 0f, 1f), "#D21034"), stShape(0.14f, 0.5f, 0.08f, "#FCE100")))
        f("Namibia", "NAM", "Windhoek", "Namibia has the oldest desert in the world, the Namib.", s("#009543"), listOf(p(listOf(0f, 0f, 1f, 0f, 0f, 1f), "#003580"), l(0f, 1f, 1f, 0f, "#FFFFFF", 0.2f), l(0f, 1f, 1f, 0f, "#D21034", 0.13f), ci(0.17f, 0.2f, 0.09f, "#FFCE00")))
        f("Rwanda", "RWA", "Kigali", "Rwanda is known as the Land of a Thousand Hills.", h(listOf("#00A1DE", "#FAD201", "#20603D"), listOf(2f, 1f, 1f)), listOf(ci(0.8f, 0.25f, 0.09f, "#FAD201")))
        f("Sao Tome and Principe", "STP", "Sao Tome", "Sao Tome and Principe is one of the smallest countries in Africa and is made of islands.", h(listOf("#12AD2B", "#FFCE00", "#12AD2B"), listOf(1f, 2f, 1f)), listOf(p(listOf(0f, 0f, 0.3f, 0.5f, 0f, 1f), "#D21034"), stShape(0.5f, 0.5f, 0.08f, "#000000"), stShape(0.7f, 0.5f, 0.08f, "#000000")))
        f("Seychelles", "SYC", "Victoria", "Seychelles is made up of 115 islands in the Indian Ocean.", s("#FFFFFF"), listOf(p(listOf(0f, 1f, 0f, 0f, 0.33f, 0f), "#003F87"), p(listOf(0f, 1f, 0.33f, 0f, 0.66f, 0f), "#FCD856"), p(listOf(0f, 1f, 0.66f, 0f, 1f, 0f, 1f, 0.33f), "#D62828"), p(listOf(0f, 1f, 1f, 0.33f, 1f, 0.67f), "#FFFFFF"), p(listOf(0f, 1f, 1f, 0.67f, 1f, 1f), "#007A3D")))
        f("Somalia", "SOM", "Mogadishu", "Somalia has the longest coastline on mainland Africa.", s("#4189DD"), listOf(stShape(0.5f, 0.5f, 0.2f, "#FFFFFF")))
        f("South Africa", "ZAF", "Pretoria", "South Africa has three capital cities: Pretoria, Cape Town and Bloemfontein.", h(listOf("#E03C31", "#001489")), listOf(l(0f, 0f, 0.45f, 0.5f, "#FFFFFF", 0.2f), l(0f, 1f, 0.45f, 0.5f, "#FFFFFF", 0.2f), l(0.45f, 0.5f, 1f, 0.5f, "#FFFFFF", 0.2f), l(0f, 0f, 0.45f, 0.5f, "#007749", 0.13f), l(0f, 1f, 0.45f, 0.5f, "#007749", 0.13f), l(0.45f, 0.5f, 1f, 0.5f, "#007749", 0.13f), p(listOf(0f, 0f, 0.4f, 0.5f, 0f, 1f), "#000000")))
        f("South Sudan", "SSD", "Juba", "South Sudan is the youngest country in the world, independent since 2011.", h(listOf("#000000", "#FFFFFF", "#DA121A", "#FFFFFF", "#078930"), listOf(3f, 0.4f, 3f, 0.4f, 3f)), listOf(p(listOf(0f, 0f, 0.4f, 0.5f, 0f, 1f), "#0F47AF"), stShape(0.14f, 0.5f, 0.07f, "#FCDD09")))
        f("Sudan", "SDN", "Khartoum", "The two Niles, the Blue Nile and the White Nile, meet in Khartoum.", h(listOf("#D21034", "#FFFFFF", "#000000")), listOf(p(listOf(0f, 0f, 0.4f, 0.5f, 0f, 1f), "#007229")))
        f("Tanzania", "TZA", "Dodoma", "Mount Kilimanjaro, the highest mountain in Africa, is in Tanzania.", s("#1EB53A"), listOf(p(listOf(1f, 1f, 0f, 1f, 1f, 0f), "#00A3DD"), l(0f, 1f, 1f, 0f, "#FCD116", 0.3f), l(0f, 1f, 1f, 0f, "#000000", 0.2f)))
        f("Togo", "TGO", "Lome", "Togo is one of the narrowest countries in the world.", h(listOf("#006A4E", "#FFCE00", "#006A4E", "#FFCE00", "#006A4E")), listOf(r(0f, 0f, 0.4f, 0.6f, "#D21034"), stShape(0.17f, 0.3f, 0.1f, "#FFFFFF")))
        f("Tunisia", "TUN", "Tunis", "Ancient Carthage was located near modern Tunis.", s("#E70013"), listOf(ci(0.5f, 0.5f, 0.22f, "#FFFFFF"), ci(0.48f, 0.5f, 0.15f, "#E70013"), ci(0.52f, 0.5f, 0.12f, "#FFFFFF"), stShape(0.53f, 0.5f, 0.07f, "#E70013")))
        f("Uganda", "UGA", "Kampala", "The source of the Nile River is traditionally placed near Jinja in Uganda.", h(listOf("#000000", "#FCDC04", "#D90000", "#000000", "#FCDC04", "#D90000")), listOf(ci(0.5f, 0.5f, 0.17f, "#FFFFFF"), ci(0.5f, 0.5f, 0.08f, "#555555")))
        f("Zambia", "ZMB", "Lusaka", "Victoria Falls, one of the largest waterfalls in the world, is shared by Zambia and Zimbabwe.", s("#198A00"), listOf(r(0.65f, 0.5f, 0.1f, 0.5f, "#DE2010"), r(0.75f, 0.5f, 0.1f, 0.5f, "#000000"), r(0.85f, 0.5f, 0.1f, 0.5f, "#EF7D00"), ci(0.8f, 0.25f, 0.08f, "#EF7D00")))
        f("Zimbabwe", "ZWE", "Harare", "Great Zimbabwe was a huge medieval stone city.", h(listOf("#006400", "#FFD200", "#D40000", "#000000", "#D40000", "#FFD200", "#006400")), listOf(p(listOf(0f, 0f, 0.4f, 0.5f, 0f, 1f), "#FFFFFF"), stShape(0.14f, 0.5f, 0.08f, "#D40000")))
        f("Antigua and Barbuda", "ATG", "Saint John's", "Antigua and Barbuda is said to have 365 beaches, one for every day of the year.", s("#CE1126"), listOf(p(listOf(0f, 0f, 1f, 0f, 0.5f, 0.65f), "#000000"), p(listOf(0.2f, 0.4f, 0.8f, 0.4f, 0.5f, 0.65f), "#0072C6"), p(listOf(0.3f, 0.52f, 0.7f, 0.52f, 0.5f, 0.65f), "#FFFFFF"), ci(0.5f, 0.2f, 0.1f, "#FCD116")))
        f("Bahamas", "BHS", "Nassau", "The Bahamas has more than 700 islands.", h(listOf("#00ABC9", "#FCD116", "#00ABC9")), listOf(p(listOf(0f, 0f, 0.4f, 0.5f, 0f, 1f), "#000000")))
        f("Barbados", "BRB", "Bridgetown", "The singer Rihanna was born in Barbados.", v(listOf("#00267F", "#FFC726", "#00267F")), listOf(r(0.485f, 0.25f, 0.03f, 0.5f, "#000000"), r(0.44f, 0.25f, 0.12f, 0.03f, "#000000")))
        f("Belize", "BLZ", "Belmopan", "Belize has the largest barrier reef in the Northern Hemisphere.", s("#003F87"), listOf(r(0f, 0f, 1f, 0.1f, "#CE1126"), r(0f, 0.9f, 1f, 0.1f, "#CE1126"), ci(0.5f, 0.5f, 0.25f, "#FFFFFF"), o(0.5f, 0.5f, 0.2f, "#3D8E33", 0.04f)))
        f("Dominica", "DMA", "Roseau", "Dominica is known as the Nature Island of the Caribbean.", s("#006B3F"), listOf(r(0f, 0.4f, 1f, 0.04f, "#FCD116"), r(0f, 0.44f, 1f, 0.04f, "#000000"), r(0f, 0.48f, 1f, 0.04f, "#FFFFFF"), r(0.4f, 0f, 0.04f, 1f, "#FCD116"), r(0.44f, 0f, 0.04f, 1f, "#000000"), r(0.48f, 0f, 0.04f, 1f, "#FFFFFF"), ci(0.5f, 0.5f, 0.2f, "#D41C30"), ci(0.5f, 0.5f, 0.1f, "#006B3F")))
        f("Dominican Republic", "DOM", "Santo Domingo", "Santo Domingo is the oldest permanent European settlement in the Americas.", s("#FFFFFF"), listOf(r(0f, 0f, 0.4f, 0.4f, "#002D62"), r(0.6f, 0.6f, 0.4f, 0.4f, "#002D62"), r(0.6f, 0f, 0.4f, 0.4f, "#CE1126"), r(0f, 0.6f, 0.4f, 0.4f, "#CE1126")))
        f("El Salvador", "SLV", "San Salvador", "El Salvador is the smallest country in Central America.", h(listOf("#0F47AF", "#FFFFFF", "#0F47AF")), listOf(ci(0.5f, 0.5f, 0.08f, "#F7C600")))
        f("Grenada", "GRD", "St. George's", "Grenada is called the Spice Island because it grows lots of nutmeg.", s("#CE1126"), listOf(p(listOf(0.15f, 0.2f, 0.85f, 0.2f, 0.5f, 0.5f), "#FCD116"), p(listOf(0.15f, 0.8f, 0.85f, 0.8f, 0.5f, 0.5f), "#FCD116"), p(listOf(0.15f, 0.2f, 0.5f, 0.5f, 0.15f, 0.8f), "#007A5E"), p(listOf(0.85f, 0.2f, 0.5f, 0.5f, 0.85f, 0.8f), "#007A5E"), ci(0.5f, 0.5f, 0.12f, "#CE1126"), stShape(0.5f, 0.5f, 0.07f, "#FCD116")))
        f("Guyana", "GUY", "Georgetown", "Guyana is known as the Land of Many Waters.", s("#009E49"), listOf(p(listOf(0f, 0f, 1f, 0.5f, 0f, 1f), "#FFFFFF"), p(listOf(0f, 0.04f, 0.93f, 0.5f, 0f, 0.96f), "#FCD116"), p(listOf(0f, 0f, 0.43f, 0.5f, 0f, 1f), "#000000"), p(listOf(0f, 0.07f, 0.38f, 0.5f, 0f, 0.93f), "#CE1126")))
        f("Haiti", "HTI", "Port-au-Prince", "Haiti was the first Black-led republic in the world, independent in 1804.", h(listOf("#00209F", "#D21034")), listOf(r(0.38f, 0.4f, 0.24f, 0.2f, "#FFFFFF"), ci(0.5f, 0.5f, 0.04f, "#016A16")))
        f("Honduras", "HND", "Tegucigalpa", "The Maya city of Copan is in Honduras.", h(listOf("#0073CF", "#FFFFFF", "#0073CF")), listOf(stShape(0.5f, 0.5f, 0.035f, "#0073CF"), stShape(0.42f, 0.46f, 0.035f, "#0073CF"), stShape(0.42f, 0.54f, 0.035f, "#0073CF"), stShape(0.58f, 0.46f, 0.035f, "#0073CF"), stShape(0.58f, 0.54f, 0.035f, "#0073CF")))
        f("Nicaragua", "NIC", "Managua", "Nicaragua has the largest lake in Central America, Lake Nicaragua.", h(listOf("#0067C6", "#FFFFFF", "#0067C6")), listOf(ci(0.5f, 0.5f, 0.07f, "#F2A500")))
        f("Panama", "PAN", "Panama City", "The Panama Canal connects the Atlantic and Pacific oceans.", s("#FFFFFF"), listOf(r(0.5f, 0f, 0.5f, 0.5f, "#D21034"), r(0f, 0.5f, 0.5f, 0.5f, "#005293"), stShape(0.25f, 0.25f, 0.1f, "#005293"), stShape(0.75f, 0.75f, 0.1f, "#D21034")))
        f("Saint Kitts and Nevis", "KNA", "Basseterre", "Saint Kitts and Nevis is the smallest country in the Americas.", s("#D52B1E"), listOf(p(listOf(0f, 0f, 1f, 0f, 0f, 1f), "#009E49"), l(0f, 1f, 1f, 0f, "#FCD116", 0.3f), l(0f, 1f, 1f, 0f, "#000000", 0.22f), stShape(0.35f, 0.65f, 0.06f, "#FFFFFF"), stShape(0.65f, 0.35f, 0.06f, "#FFFFFF")))
        f("Saint Lucia", "LCA", "Castries", "Saint Lucia is the only country in the world named after a woman.", s("#65CFFF"), listOf(p(listOf(0.5f, 0.2f, 0.8f, 0.78f, 0.2f, 0.78f), "#FFFFFF"), p(listOf(0.5f, 0.28f, 0.75f, 0.74f, 0.25f, 0.74f), "#000000"), p(listOf(0.5f, 0.5f, 0.75f, 0.74f, 0.25f, 0.74f), "#FCD116")))
        f("Saint Vincent and the Grenadines", "VCT", "Kingstown", "Saint Vincent and the Grenadines is made of one main island and many small ones.", v(listOf("#0072C6", "#FCD116", "#009E60"), listOf(1f, 2f, 1f)), listOf(p(listOf(0.44f, 0.3f, 0.5f, 0.4f, 0.44f, 0.5f, 0.38f, 0.4f), "#009E60"), p(listOf(0.56f, 0.3f, 0.62f, 0.4f, 0.56f, 0.5f, 0.5f, 0.4f), "#009E60"), p(listOf(0.5f, 0.45f, 0.56f, 0.55f, 0.5f, 0.65f, 0.44f, 0.55f), "#009E60")))
        f("Suriname", "SUR", "Paramaribo", "Suriname is the smallest country in South America.", h(listOf("#377E3F", "#FFFFFF", "#B40A2D", "#FFFFFF", "#377E3F"), listOf(2f, 1f, 4f, 1f, 2f)), listOf(stShape(0.5f, 0.5f, 0.12f, "#ECC81D")))
        f("Trinidad and Tobago", "TTO", "Port of Spain", "Trinidad and Tobago is the birthplace of the steelpan, an instrument made from oil drums.", s("#CE1126"), listOf(l(0f, 0f, 1f, 1f, "#FFFFFF", 0.32f), l(0f, 0f, 1f, 1f, "#000000", 0.2f)))
        f("Uruguay", "URY", "Montevideo", "Uruguay won the first FIFA World Cup in 1930.", hCols(st(listOf("#FFFFFF", "#0038A8"), 9)), listOf(r(0f, 0f, 0.4f, 5f / 9f, "#FFFFFF"), ci(0.2f, 0.28f, 0.1f, "#FCD116"), o(0.2f, 0.28f, 0.14f, "#FCD116", 0.02f)))
        f("Fiji", "FJI", "Suva", "Fiji is made up of more than 330 islands.", s("#68BFE5"), listOf(u(0f, 0f, 0.5f, 0.5f), r(0.62f, 0.3f, 0.2f, 0.3f, "#CE1126"), r(0.66f, 0.34f, 0.12f, 0.12f, "#FFFFFF")))
        f("Kiribati", "KIR", "Tarawa", "Kiribati is the only country in all four hemispheres.", h(listOf("#CE1126", "#003F87")), listOf(ci(0.5f, 0.4f, 0.14f, "#FCD116"), l(0f, 0.62f, 1f, 0.62f, "#FFFFFF", 0.03f), l(0f, 0.72f, 1f, 0.72f, "#FFFFFF", 0.03f), l(0f, 0.82f, 1f, 0.82f, "#FFFFFF", 0.03f)))
        f("Marshall Islands", "MHL", "Majuro", "The Marshall Islands is made up of 29 coral atolls.", s("#003893"), listOf(p(listOf(0f, 1f, 1f, 0.15f, 1f, 0.4f), "#FF8C00"), p(listOf(0f, 1f, 1f, 0.4f, 1f, 0.6f), "#FFFFFF"), stShape(0.17f, 0.25f, 0.12f, "#FFFFFF", 16)))
        f("Micronesia", "FSM", "Palikir", "Micronesia is made up of more than 600 islands.", s("#75B2DD"), listOf(stShape(0.5f, 0.25f, 0.07f, "#FFFFFF"), stShape(0.75f, 0.5f, 0.07f, "#FFFFFF"), stShape(0.5f, 0.75f, 0.07f, "#FFFFFF"), stShape(0.25f, 0.5f, 0.07f, "#FFFFFF")))
        f("Nauru", "NRU", "Yaren", "Nauru is the smallest island country in the world.", s("#002B7F"), listOf(r(0f, 0.47f, 1f, 0.06f, "#FFC61E"), stShape(0.25f, 0.75f, 0.1f, "#FFFFFF", 12)))
        f("Palau", "PLW", "Ngerulmud", "Palau has a lake full of harmless jellyfish you can swim with.", s("#4AADD6"), listOf(ci(0.43f, 0.5f, 0.28f, "#FFDE00")))
        f("Papua New Guinea", "PNG", "Port Moresby", "Papua New Guinea has more than 800 languages.", s("#000000"), listOf(p(listOf(0f, 0f, 1f, 0f, 1f, 1f), "#CE1126"), ci(0.75f, 0.3f, 0.1f, "#FCD116"), stShape(0.22f, 0.62f, 0.05f, "#FFFFFF"), stShape(0.3f, 0.8f, 0.05f, "#FFFFFF"), stShape(0.14f, 0.82f, 0.05f, "#FFFFFF")))
        f("Samoa", "WSM", "Apia", "Samoa skipped a whole day in 2011 by moving across the International Date Line.", s("#CE1126"), listOf(r(0f, 0f, 0.5f, 0.5f, "#002B7F"), stShape(0.12f, 0.12f, 0.045f, "#FFFFFF"), stShape(0.36f, 0.12f, 0.045f, "#FFFFFF"), stShape(0.24f, 0.25f, 0.06f, "#FFFFFF"), stShape(0.12f, 0.38f, 0.045f, "#FFFFFF"), stShape(0.36f, 0.38f, 0.045f, "#FFFFFF")))
        f("Solomon Islands", "SLB", "Honiara", "The Solomon Islands has almost 1,000 islands.", s("#215B33"), listOf(p(listOf(0f, 0f, 1f, 0f, 0f, 1f), "#0051BA"), l(0f, 1f, 1f, 0f, "#FCD116", 0.06f), stShape(0.12f, 0.12f, 0.04f, "#FFFFFF"), stShape(0.28f, 0.12f, 0.04f, "#FFFFFF"), stShape(0.2f, 0.22f, 0.04f, "#FFFFFF"), stShape(0.12f, 0.32f, 0.04f, "#FFFFFF"), stShape(0.28f, 0.32f, 0.04f, "#FFFFFF")))
        f("Tonga", "TON", "Nuku'alofa", "Tonga is the only monarchy in the Pacific Islands.", s("#C10000"), listOf(r(0f, 0f, 0.4f, 0.5f, "#FFFFFF"), r(0.17f, 0.08f, 0.06f, 0.34f, "#C10000"), r(0.08f, 0.2f, 0.24f, 0.1f, "#C10000")))
        f("Tuvalu", "TUV", "Funafuti", "Tuvalu is one of the smallest countries in the world.", s("#009FCA"), listOf(u(0f, 0f, 0.5f, 0.5f), stShape(0.7f, 0.3f, 0.05f, "#FFD100"), stShape(0.82f, 0.5f, 0.05f, "#FFD100"), stShape(0.66f, 0.72f, 0.05f, "#FFD100"), stShape(0.88f, 0.78f, 0.05f, "#FFD100"), stShape(0.58f, 0.5f, 0.05f, "#FFD100")))
        f("Vanuatu", "VUT", "Port Vila", "Vanuatu is the home of bungee jumping, which grew from the tradition of land diving.", h(listOf("#D21034", "#009543")), listOf(p(listOf(0f, 0f, 0.45f, 0.5f, 0f, 1f), "#000000"), l(0f, 0f, 0.4f, 0.5f, "#FDCE12", 0.08f), l(0f, 1f, 0.4f, 0.5f, "#FDCE12", 0.08f), l(0.4f, 0.5f, 1f, 0.5f, "#FDCE12", 0.08f)))
    }

    val continentOf: Map<String, Int> by lazy {
        val m = HashMap<String, Int>()
        val groups = mapOf(
            0 to "IND JPN CHN KSA KOR THA PAK BAN VIE PHI UAE IDN KUW YEM MYA AFG BRN BTN BRU KHM IRN IRQ ISR JOR KAZ KGZ LAO LBN MYS MDV MNG NPL PRK OMN QAT SGP LKA SYR TJK TLS TKM UZB",
            1 to "FRA GER ITA UK ESP SWE NOR FIN DEN SUI NED BEL POL GRE POR IRL AUT UKR HUN CZE ISL ROU BUL LTU EST LAT LUX ALB AND BLR BIH HRV MLT MDA MCO MNE MKD SMR SRB SVK SVN LIE VAT",
            2 to "NGA EGY KEN ETH MAR NIG SLE MLI GUI SEN GHA CMR CIV CHA GAB MAD BFA MRI DZA AGO BEN BWA BDI CPV CAF COM COG COD DJI GNQ ERI SWZ GMB GNB LSO LBR LBY MWI MRT MOZ NAM RWA STP SYC SOM ZAF SSD SDN TZA TGO TUN UGA ZMB ZWE",
            3 to "CAN USA MEX CUB JAM CRC GUA ATG BHS BRB BLZ DMA DOM SLV GRD HTI HND NIC PAN KNA LCA VCT TTO",
            4 to "BRA ARG COL PER CHL BOL ECU VEN PAR GUY SUR URY",
            5 to "AUS NZL FJI KIR MHL FSM NRU PLW PNG WSM SLB TON TUV VUT"
        )
        groups.forEach { (idx, codes) ->
            codes.split(' ').forEach { code -> if (code.isNotBlank()) m[code] = idx }
        }
        m
    }

    val currencyOf: Map<String, String> by lazy {
        val m = HashMap<String, String>()
        val map = mapOf(
            "Euro (EUR)" to "FRA GER ITA ESP FIN NED BEL GRE POR IRL AUT LTU EST LAT LUX AND HRV MLT MCO MNE SMR SVK SVN VAT CYP",
            "Indian rupee (INR)" to "IND",
            "Yen (JPY)" to "JPN",
            "Real (BRL)" to "BRA",
            "Canadian dollar (CAD)" to "CAN",
            "US dollar (USD)" to "USA ECU TLS SLV MHL FSM PLW",
            "Pound sterling (GBP)" to "UK",
            "Australian dollar (AUD)" to "AUS KIR NRU TUV",
            "Yuan (CNY)" to "CHN",
            "Ruble (RUB)" to "RUS",
            "Mexican peso (MXN)" to "MEX",
            "Argentine peso (ARS)" to "ARG",
            "Naira (NGN)" to "NGA",
            "Egyptian pound (EGP)" to "EGY",
            "Turkish lira (TRY)" to "TUR",
            "Saudi riyal (SAR)" to "KSA",
            "Won (KRW)" to "KOR",
            "Baht (THB)" to "THA",
            "Pakistani rupee (PKR)" to "PAK",
            "Taka (BDT)" to "BAN",
            "Swedish krona (SEK)" to "SWE",
            "Norwegian krone (NOK)" to "NOR",
            "Danish krone (DKK)" to "DEN",
            "Swiss franc (CHF)" to "SUI LIE",
            "Zloty (PLN)" to "POL",
            "Hryvnia (UAH)" to "UKR",
            "Colombian peso (COP)" to "COL",
            "Sol (PEN)" to "PER",
            "Chilean peso (CLP)" to "CHL",
            "Cuban peso (CUP)" to "CUB",
            "Kenyan shilling (KES)" to "KEN",
            "Birr (ETB)" to "ETH",
            "Moroccan dirham (MAD)" to "MAR",
            "New Zealand dollar (NZD)" to "NZL",
            "Dong (VND)" to "VIE",
            "Philippine peso (PHP)" to "PHI",
            "UAE dirham (AED)" to "UAE",
            "Jamaican dollar (JMD)" to "JAM",
            "Forint (HUF)" to "HUN",
            "Czech koruna (CZK)" to "CZE",
            "Icelandic króna (ISK)" to "ISL",
            "Rupiah (IDR)" to "IDN",
            "Leu (RON)" to "ROU",
            "Dram (AMD)" to "ARM",
            "Leone (SLE)" to "SLE",
            "West African CFA franc (XOF)" to "MLI NIG BFA SEN CIV BEN GNB TGO",
            "Guinean franc (GNF)" to "GUI",
            "Cedi (GHS)" to "GHA",
            "Central African CFA franc (XAF)" to "CMR CHA GAB CAF COG GNQ",
            "Ariary (MGA)" to "MAD",
            "Mauritian rupee (MUR)" to "MRI",
            "Boliviano (BOB)" to "BOL",
            "Bolivar (VES)" to "VEN",
            "Guarani (PYG)" to "PAR",
            "Colon (CRC)" to "CRC",
            "Quetzal (GTQ)" to "GUA",
            "Kuwaiti dinar (KWD)" to "KUW",
            "Yemeni rial (YER)" to "YEM",
            "Kyat (MMK)" to "MYA",
            "Afghani (AFN)" to "AFG",
            "Bahraini dinar (BHD)" to "BRN",
            "Ngultrum (BTN)" to "BTN",
            "Brunei dollar (BND)" to "BRU",
            "Riel (KHR)" to "KHM",
            "Lari (GEL)" to "GEO",
            "Iranian rial (IRR)" to "IRN",
            "Iraqi dinar (IQD)" to "IRQ",
            "Shekel (ILS)" to "ISR",
            "Jordanian dinar (JOD)" to "JOR",
            "Tenge (KZT)" to "KAZ",
            "Som (KGS)" to "KGZ",
            "Kip (LAK)" to "LAO",
            "Lebanese pound (LBP)" to "LBN",
            "Ringgit (MYR)" to "MYS",
            "Rufiyaa (MVR)" to "MDV",
            "Tugrik (MNT)" to "MNG",
            "Nepalese rupee (NPR)" to "NPL",
            "North Korean won (KPW)" to "PRK",
            "Omani rial (OMR)" to "OMN",
            "Qatari riyal (QAR)" to "QAT",
            "Singapore dollar (SGD)" to "SGP",
            "Sri Lankan rupee (LKR)" to "LKA",
            "Syrian pound (SYP)" to "SYR",
            "Somoni (TJS)" to "TJK",
            "Manat (TMT)" to "TKM",
            "Som (UZS)" to "UZB",
            "Manat (AZN)" to "AZE",
            "Lek (ALL)" to "ALB",
            "Belarusian ruble (BYN)" to "BLR",
            "Convertible mark (BAM)" to "BIH",
            "Moldovan leu (MDL)" to "MDA",
            "Denar (MKD)" to "MKD",
            "Serbian dinar (RSD)" to "SRB",
            "Algerian dinar (DZD)" to "DZA",
            "Kwanza (AOA)" to "AGO",
            "Pula (BWP)" to "BWA",
            "Burundian franc (BIF)" to "BDI",
            "Cape Verdean escudo (CVE)" to "CPV",
            "Comorian franc (KMF)" to "COM",
            "Congolese franc (CDF)" to "COD",
            "Djiboutian franc (DJF)" to "DJI",
            "Nakfa (ERN)" to "ERI",
            "Lilangeni (SZL)" to "SWZ",
            "Dalasi (GMD)" to "GMB",
            "Loti (LSL)" to "LSO",
            "Liberian dollar (LRD)" to "LBR",
            "Libyan dinar (LYD)" to "LBY",
            "Kwacha (MWK)" to "MWI",
            "Ouguiya (MRU)" to "MRT",
            "Metical (MZN)" to "MOZ",
            "Namibian dollar (NAD)" to "NAM",
            "Rwandan franc (RWF)" to "RWA",
            "Dobra (STN)" to "STP",
            "Seychellois rupee (SCR)" to "SYC",
            "Somali shilling (SOS)" to "SOM",
            "Rand (ZAR)" to "ZAF",
            "South Sudanese pound (SSP)" to "SSD",
            "Sudanese pound (SDG)" to "SDN",
            "Tanzanian shilling (TZS)" to "TZA",
            "Tunisian dinar (TND)" to "TUN",
            "Ugandan shilling (UGX)" to "UGA",
            "Zambian kwacha (ZMW)" to "ZMB",
            "ZiG (ZWG)" to "ZWE",
            "East Caribbean dollar (XCD)" to "ATG DMA GRD KNA LCA VCT",
            "Bahamian dollar (BSD)" to "BHS",
            "Barbadian dollar (BBD)" to "BRB",
            "Belize dollar (BZD)" to "BLZ",
            "Dominican peso (DOP)" to "DOM",
            "Guyanese dollar (GYD)" to "GUY",
            "Gourde (HTG)" to "HTI",
            "Lempira (HNL)" to "HND",
            "Cordoba (NIO)" to "NIC",
            "Balboa (PAB)" to "PAN",
            "Surinamese dollar (SRD)" to "SUR",
            "Trinidad dollar (TTD)" to "TTO",
            "Uruguayan peso (UYU)" to "URY",
            "Fijian dollar (FJD)" to "FJI",
            "Kina (PGK)" to "PNG",
            "Tala (WST)" to "WSM",
            "Solomon dollar (SBD)" to "SLB",
            "Paanga (TOP)" to "TON",
            "Vatu (VUV)" to "VUT"
        )
        map.forEach { (label, codes) ->
            codes.split(' ').forEach { code -> if (code.isNotBlank()) m[code] = label }
        }
        m
    }

    val allCurrencies: List<String> by lazy { currencyOf.values.distinct() }
}
