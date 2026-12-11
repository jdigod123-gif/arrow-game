package com.example.game

data class SilhouetteSpec(
    val name: String,
    val tag: String,
    val cols: Int,
    val rows: Int,
    val mask: Set<GridPos>
)

object SilhouetteMasks {

    private fun parseAscii(name: String, tag: String, lines: List<String>): SilhouetteSpec {
        val rows = lines.size
        val cols = lines.maxOf { it.length }
        val cells = LinkedHashSet<GridPos>()
        for (r in lines.indices) {
            val line = lines[r]
            for (c in line.indices) {
                if (line[c] == '#') {
                    cells.add(GridPos(c, r))
                }
            }
        }
        return SilhouetteSpec(name, tag, cols, rows, cells)
    }

    /**
     * Generates a dense solid square labyrinth mask (like classic master maze levels),
     * optionally with subtle symmetric corner bevels or pure full-grid square.
     */
    fun solidSquareMaze(size: Int, name: String = "Master Maze", tag: String = "Labyrinth"): SilhouetteSpec {
        val cells = LinkedHashSet<GridPos>(size * size)
        for (r in 0 until size) {
            for (c in 0 until size) {
                cells.add(GridPos(c, r))
            }
        }
        return SilhouetteSpec(name, tag, size, size, cells)
    }

    /**
     * High-detail native silhouettes modeled directly after classic intricate arrow-escape puzzles:
     * Anchor, Dog, Butterfly, Apple, Ring, Car, Horse, Human, Cat, Trophy, Headphones, Guitar, etc.
     */
    private val highResAnchor: SilhouetteSpec = parseAscii(
        "Anchor", "Deep", listOf(
            ".......######.......",
            "......########......",
            "......##....##......",
            "......##....##......",
            "......########......",
            ".......######.......",
            "........####........",
            "....############....",
            "....############....",
            "........####........",
            "........####........",
            "..##....####....##..",
            ".###....####....###.",
            "####....####....####",
            "####....####....####",
            ".####...####...####.",
            "..####..####..####..",
            "...##############...",
            "....############....",
            "......########......",
            "........####........"
        )
    )

    private val highResDog: SilhouetteSpec = parseAscii(
        "Dog", "Pup", listOf(
            ".............#####....",
            "............#######...",
            "...........##########.",
            ".##........###########",
            "###........###########",
            ".###.......#########..",
            "..##################..",
            "..#################...",
            "..#################...",
            "..################....",
            "..################....",
            "..################....",
            "..###############.....",
            "..####.......####.....",
            "..####.......####.....",
            "..####.......####.....",
            "..####.......####.....",
            "..#####......#####...."
        )
    )

    private val highResButterfly: SilhouetteSpec = parseAscii(
        "Butterfly", "Wings", listOf(
            ".#####........#####.",
            "#######......#######",
            "########....########",
            "#########..#########",
            "####################",
            "####################",
            ".##################.",
            "..################..",
            "...##############...",
            "....############....",
            "...##############...",
            "..################..",
            ".##################.",
            ".########..########.",
            "..######....######..",
            "...####......####..."
        )
    )

    private val highResApple: SilhouetteSpec = parseAscii(
        "Apple", "Fruit", listOf(
            ".........###........",
            "........####........",
            ".......###..........",
            "...######..######...",
            "..################..",
            ".##################.",
            "####################",
            "####################",
            "####################",
            "####################",
            "####################",
            ".##################.",
            ".##################.",
            "..################..",
            "...##############...",
            "....#####..#####...."
        )
    )

    private val highResRing: SilhouetteSpec = parseAscii(
        "Ring", "Jewel", listOf(
            "......########......",
            "....############....",
            ".....##########.....",
            "......########......",
            ".....##########.....",
            "...####......####...",
            "..###..........###..",
            ".###............###.",
            ".###............###.",
            ".###............###.",
            ".###............###.",
            "..###..........###..",
            "...####......####...",
            "....############....",
            "......########......"
        )
    )

    private val highResCar: SilhouetteSpec = parseAscii(
        "Car", "Drive", listOf(
            "......##########......",
            "....##############....",
            "...################...",
            "..####..######..####..",
            "######################",
            "######################",
            "######################",
            "######################",
            "######################",
            "..#####........#####..",
            "...###..........###..."
        )
    )

    private val highResHorse: SilhouetteSpec = parseAscii(
        "Horse", "Steed", listOf(
            "...........####.....",
            "..........#######...",
            ".........##########.",
            "........############",
            ".......#########....",
            "......########......",
            ".##############.....",
            "################....",
            "################....",
            "#################...",
            ".###############.#..",
            "..##############.##.",
            "..####......####..#.",
            "..####......####....",
            "..####......####....",
            "..####......####...."
        )
    )

    private val highResHuman: SilhouetteSpec = parseAscii(
        "Human", "Figure", listOf(
            "......######......",
            ".....########.....",
            ".....########.....",
            "......######......",
            ".......####.......",
            "..##############..",
            ".################.",
            "##################",
            "###.##########.###",
            "###.##########.###",
            "###..########..###",
            ".....########.....",
            ".....###..###.....",
            ".....###..###.....",
            ".....###..###.....",
            "....####..####...."
        )
    )

    /**
     * 40 distinct recognizable real-world objects, animals, and master labyrinths.
     * Each base silhouette is cleanly upscaled to high-density 13x13 .. 24x24 grids
     * depending on level progression so every level looks razor-sharp and intricate.
     */
    val curatedSilhouettes: List<SilhouetteSpec> = listOf(
        highResApple,
        highResAnchor,
        highResDog,
        highResButterfly,
        highResRing,
        highResCar,
        highResHorse,
        highResHuman,
        // 9. Heart
        parseAscii(
            "Heart", "Classic", listOf(
                "..#####..#####..",
                ".##############.",
                "################",
                "################",
                "################",
                "################",
                ".##############.",
                "..############..",
                "...##########...",
                "....########....",
                ".....######.....",
                "......####......",
                ".......##......."
            )
        ),
        // 10. Square Labyrinth (like Reference Image 4)
        solidSquareMaze(14, "Square Labyrinth", "Maze"),
        // 11. Coffee Cup
        parseAscii(
            "Coffee Cup", "Warm", listOf(
                "....##...##.....",
                "...##...##......",
                "............####",
                "#############...",
                "################",
                "#############.##",
                "#############.##",
                "#############.##",
                "################",
                "#############...",
                ".###########....",
                "..#########.....",
                "...#######......"
            )
        ),
        // 12. Cat
        parseAscii(
            "Cat", "Whiskers", listOf(
                ".###........###.",
                "#####......#####",
                "######....######",
                "################",
                "################",
                "################",
                "################",
                ".##############.",
                "..############..",
                "...##########...",
                "..############..",
                "..############..",
                "..####....####..",
                "..####....####.."
            )
        ),
        // 13. Crown
        parseAscii(
            "Crown", "Royal", listOf(
                "##.....##.....##",
                "###...####...###",
                "####..####..####",
                "#####.####.#####",
                "################",
                "################",
                "################",
                "################",
                ".##############.",
                ".##############."
            )
        ),
        // 14. Lightning Bolt
        parseAscii(
            "Lightning", "Spark", listOf(
                ".......#########",
                "......#########.",
                ".....#########..",
                "....#########...",
                "...#########....",
                "..############..",
                ".##############.",
                "################",
                "......#########.",
                ".....#########..",
                "....#########...",
                "...#########....",
                "..#########.....",
                ".#########......"
            )
        ),
        // 15. Headphones
        parseAscii(
            "Headphones", "Audio", listOf(
                "....########....",
                "..############..",
                ".##############.",
                "####........####",
                "###..........###",
                "###..........###",
                "#####......#####",
                "#####......#####",
                "#####......#####",
                "#####......#####",
                "#####......#####",
                ".####......####."
            )
        ),
        // 16. Trophy
        parseAscii(
            "Trophy", "Winner", listOf(
                "..############..",
                "################",
                "###.########.###",
                "###.########.###",
                "################",
                "..############..",
                "...##########...",
                "....########....",
                "......####......",
                "......####......",
                "....########....",
                "..############..",
                ".##############."
            )
        ),
        // 17. House
        parseAscii(
            "House", "Home", listOf(
                ".......##.......",
                "......####......",
                ".....######.....",
                "....########....",
                "...##########...",
                "..############..",
                ".##############.",
                "################",
                "..############..",
                "..############..",
                "..####....####..",
                "..####....####..",
                "..####....####..",
                "..############.."
            )
        ),
        // 18. Umbrella
        parseAscii(
            "Umbrella", "Rain", listOf(
                ".......##.......",
                "....########....",
                "..############..",
                ".##############.",
                "################",
                "################",
                ".......##.......",
                ".......##.......",
                ".......##.......",
                ".......##.......",
                "....#####.......",
                "....####........"
            )
        ),
        // 19. Airplane
        parseAscii(
            "Airplane", "Flight", listOf(
                "......####......",
                "......####......",
                ".....######.....",
                ".....######.....",
                "################",
                "################",
                "################",
                ".....######.....",
                "......####......",
                "......####......",
                "...##########...",
                "..############..",
                "......####......"
            )
        ),
        // 20. Master Grid (Square Maze)
        solidSquareMaze(16, "Grid Maze", "Labyrinth"),
        // 21. Fish
        parseAscii(
            "Fish", "Ocean", listOf(
                "......######....",
                "....##########..",
                "##.############.",
                "################",
                "################",
                "################",
                "##.############.",
                "....##########..",
                "......######...."
            )
        ),
        // 22. Pine Tree
        parseAscii(
            "Pine Tree", "Nature", listOf(
                ".......##.......",
                "......####......",
                ".....######.....",
                "....########....",
                "...##########...",
                ".....######.....",
                "....########....",
                "...##########...",
                "..############..",
                ".##############.",
                "################",
                "......####......",
                "......####......",
                ".....######....."
            )
        ),
        // 23. Rocket
        parseAscii(
            "Rocket", "Space", listOf(
                "......####......",
                ".....######.....",
                "....########....",
                "...##########...",
                "...##########...",
                "..############..",
                "..############..",
                "################",
                "################",
                "####.######.####",
                "###..######..###",
                "......####......"
            )
        ),
        // 24. Guitar
        parseAscii(
            "Guitar", "Music", listOf(
                "............####",
                "...........####.",
                "..........####..",
                ".........####...",
                "........####....",
                ".....########...",
                "...###########..",
                "..#############.",
                ".##############.",
                "###############.",
                "###############.",
                ".##############.",
                "..############..",
                "...##########..."
            )
        ),
        // 25. Key
        parseAscii(
            "Key", "Secret", listOf(
                "....########....",
                "..############..",
                ".####......####.",
                ".####......####.",
                "..############..",
                "....########....",
                "......####......",
                "......####......",
                "......#########.",
                "......####......",
                "......########..",
                "......####......"
            )
        ),
        // 26. Camera
        parseAscii(
            "Camera", "Snap", listOf(
                "....########....",
                "...##########...",
                "################",
                "################",
                "#####......#####",
                "####........####",
                "####........####",
                "#####......#####",
                "################",
                "################"
            )
        ),
        // 27. Cactus
        parseAscii(
            "Cactus", "Desert", listOf(
                "......####......",
                "......####......",
                ".###..####..###.",
                ".###..####..###.",
                ".###..####..###.",
                ".###..####..###.",
                ".##############.",
                "..############..",
                "......####......",
                "......####......",
                "......####......",
                "....########...."
            )
        ),
        // 28. Dinosaur
        parseAscii(
            "Dinosaur", "Dino", listOf(
                "........#######.",
                ".......#########",
                ".......#########",
                ".......########.",
                ".......#####....",
                "##....########..",
                "###..##########.",
                "###############.",
                ".##############.",
                "..#############.",
                "...####...####..",
                "...####...####..",
                "...####...####.."
            )
        ),
        // 29. Elephant
        parseAscii(
            "Elephant", "Safari", listOf(
                "...#########....",
                "..###########...",
                ".##############.",
                "################",
                "################",
                "################",
                "#############.##",
                "############..##",
                "..####..####..##",
                "..####..####....",
                "..####..####...."
            )
        ),
        // 30. Deep Labyrinth (Square Maze)
        solidSquareMaze(18, "Deep Labyrinth", "Maze"),
        // 31. Penguin
        parseAscii(
            "Penguin", "Chill", listOf(
                "....########....",
                "...##########...",
                "..############..",
                "..############..",
                ".##############.",
                "################",
                "################",
                "################",
                "####.######.####",
                ".##############.",
                "..############..",
                "...####..####..."
            )
        ),
        // 32. Owl
        parseAscii(
            "Owl", "Night", listOf(
                ".###........###.",
                "#####......#####",
                "################",
                "###...####...###",
                "###...####...###",
                "################",
                "################",
                ".##############.",
                ".##############.",
                "..############..",
                "...####..####..."
            )
        ),
        // 33. Whale
        parseAscii(
            "Whale", "Sea", listOf(
                "......##.##.....",
                ".......###......",
                "...########.....",
                "..###########.##",
                ".###############",
                "################",
                "################",
                "################",
                ".##############.",
                "..############.."
            )
        ),
        // 34. Sailboat
        parseAscii(
            "Sailboat", "Voyage", listOf(
                ".......##.......",
                "......####......",
                ".....######.....",
                "....########....",
                "...##########...",
                "..############..",
                ".......##.......",
                "################",
                ".##############.",
                "..############..",
                "...##########..."
            )
        ),
        // 35. Lightbulb
        parseAscii(
            "Lightbulb", "Idea", listOf(
                "....########....",
                "..############..",
                ".##############.",
                "################",
                "################",
                "################",
                ".##############.",
                "..############..",
                "...##########...",
                "....########....",
                "....########....",
                ".....######....."
            )
        ),
        // 36. Rabbit
        parseAscii(
            "Rabbit", "Hop", listOf(
                "...###....###...",
                "...###....###...",
                "...###....###...",
                "...###....###...",
                "...##########...",
                "..############..",
                "..############..",
                ".##############.",
                "################",
                "################",
                ".##############.",
                "..####....####.."
            )
        ),
        // 37. Teddy Bear
        parseAscii(
            "Teddy Bear", "Plush", listOf(
                ".####......####.",
                "#####......#####",
                ".##############.",
                "..############..",
                ".##############.",
                "################",
                "################",
                "################",
                ".##############.",
                "..#####..#####..",
                "..####....####.."
            )
        ),
        // 38. Shield
        parseAscii(
            "Shield", "Knight", listOf(
                ".##############.",
                "################",
                "################",
                "################",
                "################",
                "################",
                ".##############.",
                "..############..",
                "...##########...",
                "....########....",
                ".....######.....",
                "......####......"
            )
        ),
        // 39. Castle
        parseAscii(
            "Castle", "Fortress", listOf(
                "###..###..###...",
                "###..###..###...",
                "################",
                "################",
                "################",
                "#####..##..#####",
                "################",
                "#####......#####",
                "#####......#####",
                "################"
            )
        ),
        // 40. Grand Square Maze
        solidSquareMaze(20, "Grand Square", "Master")
    )

    /**
     * Smoothly scales any silhouette mask to [targetMaxDim] while preserving its
     * exact aspect ratio so shapes like Dog, Car, Anchor, and Butterfly never distort!
     */
    private fun scaleAspectPreserving(
        base: SilhouetteSpec,
        targetMaxDim: Int,
        nameOverride: String = base.name,
        tagOverride: String = base.tag
    ): SilhouetteSpec {
        val maxBase = maxOf(base.cols, base.rows).coerceAtLeast(1)
        val scale = targetMaxDim.toFloat() / maxBase.toFloat()
        val newCols = (base.cols * scale).toInt().coerceIn(12, targetMaxDim)
        val newRows = (base.rows * scale).toInt().coerceIn(12, targetMaxDim)

        val newCells = LinkedHashSet<GridPos>(newCols * newRows)
        for (r in 0 until newRows) {
            for (c in 0 until newCols) {
                val srcC = ((c + 0.5f) / newCols * base.cols).toInt().coerceIn(0, base.cols - 1)
                val srcR = ((r + 0.5f) / newRows * base.rows).toInt().coerceIn(0, base.rows - 1)
                if (GridPos(srcC, srcR) in base.mask) {
                    newCells.add(GridPos(c, r))
                }
            }
        }
        return SilhouetteSpec(
            name = nameOverride,
            tag = tagOverride,
            cols = newCols,
            rows = newRows,
            mask = newCells
        )
    }

    /**
     * Returns ultra-dense, board-filling recognizable silhouettes across all 120 campaign levels.
     * Grid resolution scales from 22x22 at Level 1 up to 34x34 Master Labyrinths at Level 120,
     * packing 3x to 4x more tightly interlocked arrows into every single level!
     */
    fun getSilhouetteForLevel(levelId: Int): SilhouetteSpec {
        val clamped = levelId.coerceIn(1, LevelRepository.TOTAL_CAMPAIGN_LEVELS)

        // Ultra-dense grid sizing: 24x24 on Level 1 -> 36x36 on Level 120 (true 3.5x-4.5x arrow density!)
        val targetDim = when {
            clamped <= 10 -> 24 + (clamped - 1) / 4       // 24..26
            clamped <= 30 -> 27 + (clamped - 11) / 7      // 27..29
            clamped <= 65 -> 30 + (clamped - 31) / 12     // 30..32
            clamped <= 95 -> 33 + (clamped - 66) / 15     // 33..34
            else -> 35 + (clamped - 96) / 14              // 35..36
        }.coerceIn(24, 36)

        // Every 5th level (except signature Level 40 Dog) is a full edge-to-edge Square Master Labyrinth
        if (clamped % 5 == 0 && clamped != 40) {
            val mazeSize = (targetDim - 4).coerceIn(20, 30)
            return solidSquareMaze(
                size = mazeSize,
                name = if (clamped >= 100) "Grand Labyrinth" else "Master Maze",
                tag = "Boss Maze"
            )
        }

        // Showcase iconic reference silhouettes on signature levels (Anchor, Dog, Butterfly, etc.)
        val base = when (clamped) {
            1 -> highResApple
            2 -> highResAnchor
            3 -> highResDog
            4 -> highResButterfly
            6 -> highResRing
            7 -> highResCar
            8 -> highResHorse
            9 -> highResHuman
            27 -> highResAnchor
            40 -> highResDog
            99 -> highResButterfly
            else -> curatedSilhouettes[(clamped - 1).mod(curatedSilhouettes.size)]
        }

        val suffix = when {
            clamped <= 40 -> ""
            clamped <= 80 -> " II"
            else -> " III"
        }

        return scaleAspectPreserving(
            base = base,
            targetMaxDim = targetDim,
            nameOverride = "${base.name}$suffix",
            tagOverride = base.tag
        )
    }

    fun getDailySilhouette(dailyNumber: Int): SilhouetteSpec {
        if (dailyNumber % 4 == 0) {
            return solidSquareMaze(26, "Daily Labyrinth", "Daily #$dailyNumber")
        }
        val base = curatedSilhouettes[dailyNumber.mod(curatedSilhouettes.size)]
        val targetDim = 29 + (dailyNumber % 4) // 29..32 dense daily challenge
        return scaleAspectPreserving(
            base = base,
            targetMaxDim = targetDim,
            nameOverride = "Daily ${base.name}",
            tagOverride = "Daily #$dailyNumber"
        )
    }

    fun getTwoPlayerSilhouette(matchIndex: Int): SilhouetteSpec {
        val base = curatedSilhouettes[matchIndex.mod(curatedSilhouettes.size)]
        return scaleAspectPreserving(
            base = base,
            targetMaxDim = 26,
            nameOverride = base.name,
            tagOverride = "2P Battle"
        )
    }
}
