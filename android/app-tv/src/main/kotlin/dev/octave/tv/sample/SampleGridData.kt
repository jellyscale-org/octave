package dev.octave.tv.sample

// All of Films' and Shows' invented content, to be replaced by jellyscale's answers.
sealed interface SampleTitle {
    val title: String

    data class Film(override val title: String, val year: Int) : SampleTitle

    data class Show(override val title: String, val seasons: Int, val newEpisode: Boolean = false) : SampleTitle
}

// In the order the server would give: by title, leading articles ignored. Both lists end in a short row,
// six across and two across.
object SampleGridData {
    val films: List<SampleTitle> = listOf(
        SampleTitle.Film("Amber Crossing", 2021),
        SampleTitle.Film("The Anchorite’s Garden", 2017),
        SampleTitle.Film("Ashfall Ledger", 2012),
        SampleTitle.Film("Blossom Freight", 2023),
        SampleTitle.Film("A Borrowed Lantern", 2016),
        SampleTitle.Film("Brine and Clockwork", 2020),
        SampleTitle.Film("Cartographer of Fog", 2018),
        SampleTitle.Film("Cinder Orchard", 2022),
        SampleTitle.Film(
            "The Complete and Unabridged Account of the Winter the Harbour Clock Ran Backwards",
            2013,
        ),
        SampleTitle.Film("Copper Weather", 2019),
        SampleTitle.Film("Dovetail Summer", 2015),
        SampleTitle.Film("The Eleventh Lighthouse", 2024),
        SampleTitle.Film("Fallow Year", 2011),
        SampleTitle.Film("Gannet Hours", 2020),
        SampleTitle.Film("Glasshouse Summer", 2022),
        SampleTitle.Film("Harbour of Small Lights", 2021),
        SampleTitle.Film("An Inventory of Rain", 2014),
        SampleTitle.Film("Juniper Switchboard", 2023),
        SampleTitle.Film("Kite Season at Orrin Bay", 2018),
        SampleTitle.Film("Lantern Ferry", 2010),
        SampleTitle.Film("The Last Tin Whistle", 2017),
        SampleTitle.Film("Moth and Meridian", 2014),
        SampleTitle.Film("Neon Allotment", 2024),
        SampleTitle.Film("Nine Winters North", 2021),
        SampleTitle.Film("Orchard Under Glass", 2016),
        SampleTitle.Film("The Paper Orchard", 2019),
        SampleTitle.Film("Pebble Arithmetic", 2025),
        SampleTitle.Film("Quiet Ledger Street", 2012),
        SampleTitle.Film("Rust Valley Lullaby", 2018),
        SampleTitle.Film("Salt Road Postcards", 2022),
        SampleTitle.Film("Seventh Tide", 2013),
        SampleTitle.Film("Slate and Saffron", 2020),
        SampleTitle.Film("The Tin Observatory", 2023),
        SampleTitle.Film("Under the Pylons", 2019),
        SampleTitle.Film("Velvet Interval", 2020),
        SampleTitle.Film("A Weathervane for Ida", 2015),
        SampleTitle.Film("Winter Allotment", 2025),
        SampleTitle.Film("Yarrow Station", 2011),
        SampleTitle.Film("潮見坂の郵便番号", 2022),
    )

    val shows: List<SampleTitle> = listOf(
        SampleTitle.Show("Almanac of Small Harbours", 3),
        SampleTitle.Show("The Brass Meadow", 1),
        SampleTitle.Show("Cold Frame Society", 5, newEpisode = true),
        SampleTitle.Show("Dune Post", 2),
        SampleTitle.Show("The Ferrywoman’s Hours", 4),
        SampleTitle.Show("Foxglove Dispatch", 1, newEpisode = true),
        SampleTitle.Show("Gullwing Parade", 2),
        SampleTitle.Show("Halfway to Sorrel", 6),
        SampleTitle.Show("Ink and Estuary", 1),
        SampleTitle.Show("The Lamplighters’ Union", 3),
        SampleTitle.Show("Low Orbit Café", 2, newEpisode = true),
        SampleTitle.Show("Marrow Point", 1),
        SampleTitle.Show("Mill Pond Nocturne", 4),
        SampleTitle.Show("Night Bus to Calder End", 2),
        SampleTitle.Show("Orrery Lane", 7),
        SampleTitle.Show("Parcel Office Twelve", 1),
        SampleTitle.Show("The Quarry Supper Club", 2),
        SampleTitle.Show("Rooftop Beekeepers of Elm Parade", 3),
        SampleTitle.Show("Saltmarsh Radio", 2, newEpisode = true),
        SampleTitle.Show("Sixpenny Observatory", 1),
        SampleTitle.Show("Thistle and Tram", 5),
        SampleTitle.Show("The Tideline Choir", 1),
        SampleTitle.Show("Umber Vale Surgery", 8),
        SampleTitle.Show("Verdigris Row", 2),
        SampleTitle.Show("Wintering Hands", 1),
        SampleTitle.Show("A Year on Skerry Street", 3),
        SampleTitle.Show("Zinc Roof Diaries", 1),
    )
}
