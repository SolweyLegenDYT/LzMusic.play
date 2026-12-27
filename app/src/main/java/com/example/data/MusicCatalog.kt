package com.example.data

import androidx.compose.ui.graphics.Color
import com.example.R
import com.example.data.model.Genre
import com.example.data.model.GrooveStyle
import com.example.data.model.LyricLine
import com.example.data.model.NewReleaseItem
import com.example.data.model.Song
import com.example.data.model.SynthRecipe

object MusicCatalog {

    val songs: List<Song> = listOf(
        // POP
        Song(
            id = "neon_corazon",
            title = "Neon Corazón",
            artist = "Luna Velaz",
            album = "Prisma Nocturno",
            genre = Genre.POP,
            durationMs = 198_000L,
            coverRes = R.drawable.img_cover_neon_pulse,
            tintColor = Color(0xFFFF7EB6),
            secondaryTintColor = Color(0xFF69C0FF),
            isNewRelease = true,
            lyrics = listOf(
                LyricLine(0L, "Luces suaves pintan tu mirar"),
                LyricLine(12_000L, "En el espejo brilla el cristal"),
                LyricLine(24_000L, "Caminamos bajo el cielo violeta"),
                LyricLine(36_000L, "Sin prisa, con el ritmo que despierta"),
                LyricLine(48_000L, "Neon corazón latiendo en estéreo"),
                LyricLine(60_000L, "Cada nota nos lleva al misterio"),
                LyricLine(72_000L, "Rosa, azul y un destello dorado"),
                LyricLine(84_000L, "Quédate aquí, el tiempo ha parado"),
                LyricLine(98_000L, "Sube el volumen, siente la vibración"),
                LyricLine(112_000L, "Tu voz se mezcla con esta canción"),
                LyricLine(126_000L, "No hace falta nada más que bailar"),
                LyricLine(140_000L, "Hasta que el alba nos venga a buscar"),
                LyricLine(155_000L, "Neon corazón, brillante y real"),
                LyricLine(170_000L, "Nuestro eco en la noche digital"),
                LyricLine(184_000L, "Ooh, brilla conmigo otra vez")
            ),
            synthRecipe = SynthRecipe(
                bpm = 118,
                rootMidi = 60,
                chordOffsets = listOf(
                    listOf(0, 4, 7, 11),
                    listOf(-3, 0, 4, 7),
                    listOf(-7, -3, 0, 4),
                    listOf(-5, -1, 2, 7)
                ),
                style = GrooveStyle.POP_SHIMMER
            )
        ),
        Song(
            id = "cielo_pastel",
            title = "Cielo Pastel",
            artist = "Luna Velaz",
            album = "Prisma Nocturno",
            genre = Genre.POP,
            durationMs = 184_000L,
            coverRes = R.drawable.img_cover_lunar_drift,
            tintColor = Color(0xFFB794FF),
            secondaryTintColor = Color(0xFFFF7EB6),
            lyrics = listOf(
                LyricLine(0L, "Nubes color lavanda al despertar"),
                LyricLine(14_000L, "El café frío y ganas de soñar"),
                LyricLine(28_000L, "Tu risa suena como un vinilo nuevo"),
                LyricLine(42_000L, "Girando lento sobre el cielo"),
                LyricLine(56_000L, "Cielo pastel, brisa de ciudad"),
                LyricLine(72_000L, "Colores suaves que traen claridad"),
                LyricLine(88_000L, "Guardé tus fotos en una melodía"),
                LyricLine(104_000L, "Para cantarla cada nuevo día"),
                LyricLine(122_000L, "Vuela conmigo sobre el horizonte"),
                LyricLine(140_000L, "Donde la lluvia nunca nos esconde"),
                LyricLine(158_000L, "Cielo pastel, quédate en mi piel"),
                LyricLine(172_000L, "Dulce acorde que vuelve a nacer")
            ),
            synthRecipe = SynthRecipe(
                bpm = 112,
                rootMidi = 62,
                chordOffsets = listOf(
                    listOf(0, 4, 7, 11),
                    listOf(5, 9, 12, 16),
                    listOf(-3, 0, 4, 7),
                    listOf(7, 11, 14, 17)
                ),
                style = GrooveStyle.POP_SHIMMER
            )
        ),
        Song(
            id = "espejo_de_aurora",
            title = "Espejo de Aurora",
            artist = "Mía Solís",
            album = "Destello Pop",
            genre = Genre.POP,
            durationMs = 205_000L,
            coverRes = R.drawable.img_cover_solar_bloom,
            tintColor = Color(0xFFFFE28A),
            secondaryTintColor = Color(0xFFFF7EB6),
            lyrics = listOf(
                LyricLine(0L, "Reflejos de oro sobre el balcón"),
                LyricLine(15_000L, "Un paso al frente, sin dirección"),
                LyricLine(30_000L, "Todos nos miran al cruzar la pista"),
                LyricLine(45_000L, "La noche brilla como una artista"),
                LyricLine(60_000L, "Espejo de aurora en tu habitación"),
                LyricLine(76_000L, "Pintando el ritmo con emoción"),
                LyricLine(92_000L, "Suelta los miedos, déjalos volar"),
                LyricLine(108_000L, "Que esta canción no va a terminar"),
                LyricLine(126_000L, "Un giro suave bajo la luz"),
                LyricLine(146_000L, "La mejor magia siempre eres tú"),
                LyricLine(166_000L, "Brilla, brilla, aurora sin final"),
                LyricLine(186_000L, "Un cielo entero en nuestro compás")
            ),
            synthRecipe = SynthRecipe(
                bpm = 122,
                rootMidi = 64,
                chordOffsets = listOf(
                    listOf(0, 3, 7, 10),
                    listOf(-4, 0, 3, 7),
                    listOf(3, 7, 10, 14),
                    listOf(-2, 2, 5, 10)
                ),
                style = GrooveStyle.POP_SHIMMER
            )
        ),

        // REGGAETÓN
        Song(
            id = "bajo_la_luna_rx",
            title = "Bajo la Luna",
            artist = "Kairo & Zay",
            album = "Fuego Pastel",
            genre = Genre.REGGAETON,
            durationMs = 192_000L,
            coverRes = R.drawable.img_cover_solar_bloom,
            tintColor = Color(0xFFFFAB76),
            secondaryTintColor = Color(0xFFFF7EB6),
            isNewRelease = true,
            lyrics = listOf(
                LyricLine(0L, "Yeah, la noche pide que bajemos lento"),
                LyricLine(13_000L, "Con las luces neon y el viento"),
                LyricLine(26_000L, "El bajo retumba por toda la costa"),
                LyricLine(39_000L, "Tu mirada es la que me provoca"),
                LyricLine(52_000L, "Bajo la luna, bailando hasta las tres"),
                LyricLine(65_000L, "Dime si volvemos a empezar otra vez"),
                LyricLine(78_000L, "Con ritmo suave, pero bien intenso"),
                LyricLine(91_000L, "En tu frecuencia yo siempre pienso"),
                LyricLine(106_000L, "Sube los bajos, prende el color"),
                LyricLine(120_000L, "En la ciudad se siente el calor"),
                LyricLine(134_000L, "Todo el mundo canta el coro en la acera"),
                LyricLine(148_000L, "Verano eterno en la primavera"),
                LyricLine(162_000L, "Bajo la luna, no te vayas aún"),
                LyricLine(176_000L, "Esta melodía tiene tu perfume")
            ),
            synthRecipe = SynthRecipe(
                bpm = 96,
                rootMidi = 57,
                chordOffsets = listOf(
                    listOf(0, 3, 7, 10),
                    listOf(-2, 2, 5, 9),
                    listOf(-4, 0, 3, 7),
                    listOf(-5, -1, 2, 7)
                ),
                style = GrooveStyle.REGGAETON_DEMBOW
            )
        ),
        Song(
            id = "verano_neon",
            title = "Verano Neon",
            artist = "Kairo & Zay",
            album = "Fuego Pastel",
            genre = Genre.REGGAETON,
            durationMs = 178_000L,
            coverRes = R.drawable.img_cover_neon_pulse,
            tintColor = Color(0xFFFF7EB6),
            secondaryTintColor = Color(0xFFFFAB76),
            lyrics = listOf(
                LyricLine(0L, "Playa de noche, palmeras en morado"),
                LyricLine(14_000L, "Con los audífonos todo está arreglado"),
                LyricLine(28_000L, "Ella llega tarde pero ilumina el lugar"),
                LyricLine(42_000L, "Cuando suena el dembow nadie puede parar"),
                LyricLine(56_000L, "Verano neon, sin preocupaciones"),
                LyricLine(72_000L, "Brindando con música y emociones"),
                LyricLine(88_000L, "Desde el malecón hasta la azotea"),
                LyricLine(104_000L, "Deja que la onda suave nos rodea"),
                LyricLine(122_000L, "Una vuelta más antes de amanecer"),
                LyricLine(140_000L, "Que este ritmo dulce nos hace florecer"),
                LyricLine(158_000L, "Verano neon, quédate aquí")
            ),
            synthRecipe = SynthRecipe(
                bpm = 94,
                rootMidi = 55,
                chordOffsets = listOf(
                    listOf(0, 3, 7, 10),
                    listOf(-4, 0, 3, 7),
                    listOf(-2, 2, 5, 9),
                    listOf(-5, -2, 2, 5)
                ),
                style = GrooveStyle.REGGAETON_DEMBOW
            )
        ),
        Song(
            id = "frecuencia_tropical",
            title = "Frecuencia Tropical",
            artist = "Dante Flow",
            album = "Brisa Urbana",
            genre = Genre.REGGAETON,
            durationMs = 186_000L,
            coverRes = R.drawable.img_cover_lunar_drift,
            tintColor = Color(0xFF6EF2BE),
            secondaryTintColor = Color(0xFFFFAB76),
            lyrics = listOf(
                LyricLine(0L, "Sintoniza la vibra que viene del mar"),
                LyricLine(15_000L, "Con un toque de synth y ganas de gozar"),
                LyricLine(30_000L, "Palpitando suave sobre la arena"),
                LyricLine(45_000L, "Se borra el estrés, se apaga la pena"),
                LyricLine(60_000L, "Frecuencia tropical en tu celular"),
                LyricLine(76_000L, "Una nota fresca que te hace vibrar"),
                LyricLine(92_000L, "Mueve los hombros al ritmo del beat"),
                LyricLine(108_000L, "Esta noche brilla como un rubí"),
                LyricLine(128_000L, "Dime si lo sientes, dale play otra vez"),
                LyricLine(148_000L, "De enero a diciembre, verano después"),
                LyricLine(166_000L, "Ooh, frecuencia tropical")
            ),
            synthRecipe = SynthRecipe(
                bpm = 98,
                rootMidi = 59,
                chordOffsets = listOf(
                    listOf(0, 3, 7),
                    listOf(-5, -2, 2),
                    listOf(-4, 0, 3),
                    listOf(-2, 2, 5)
                ),
                style = GrooveStyle.REGGAETON_DEMBOW
            )
        ),

        // LO-FI
        Song(
            id = "lluvia_en_tokyo",
            title = "Lluvia en Tokio",
            artist = "Momo Beats",
            album = "Café de Medianoche",
            genre = Genre.LOFI,
            durationMs = 172_000L,
            coverRes = R.drawable.img_cover_lunar_drift,
            tintColor = Color(0xFF6EF2BE),
            secondaryTintColor = Color(0xFF69C0FF),
            lyrics = listOf(
                LyricLine(0L, "[Gotas suaves en la ventana...]"),
                LyricLine(18_000L, "Té caliente y luces sobre el cristal"),
                LyricLine(36_000L, "El tren nocturno pasa en silencio total"),
                LyricLine(54_000L, "Apuntes abiertos, mente en calma"),
                LyricLine(72_000L, "Acordes de Rhodes abrazan el alma"),
                LyricLine(90_000L, "No hay prisa en el reloj esta noche"),
                LyricLine(108_000L, "Cada segundo fluye sin reproche"),
                LyricLine(126_000L, "Lluvia en Tokio, paz interior"),
                LyricLine(144_000L, "Un suspiro verde de dulce vapor"),
                LyricLine(160_000L, "[Fin del loop de medianoche]")
            ),
            synthRecipe = SynthRecipe(
                bpm = 78,
                rootMidi = 58,
                chordOffsets = listOf(
                    listOf(0, 3, 7, 10, 14),
                    listOf(5, 9, 12, 15, 19),
                    listOf(-2, 2, 5, 9, 12),
                    listOf(-4, 0, 3, 7, 10)
                ),
                style = GrooveStyle.LOFI_RHODES
            )
        ),
        Song(
            id = "taza_de_nubes",
            title = "Taza de Nubes",
            artist = "Momo Beats",
            album = "Café de Medianoche",
            genre = Genre.LOFI,
            durationMs = 165_000L,
            coverRes = R.drawable.img_cover_neon_pulse,
            tintColor = Color(0xFF69C0FF),
            secondaryTintColor = Color(0xFFB794FF),
            lyrics = listOf(
                LyricLine(0L, "Vapor dibujando estrellas en el aire"),
                LyricLine(18_000L, "La lámpara ámbar ilumina la tarde"),
                LyricLine(36_000L, "Cinta analógica girando despacito"),
                LyricLine(54_000L, "Un instante quieto, un sueño infinito"),
                LyricLine(72_000L, "Taza de nubes para respirar"),
                LyricLine(90_000L, "Dejar los pendientes para luego pensar"),
                LyricLine(110_000L, "Páginas nuevas, corazón ligero"),
                LyricLine(130_000L, "El mundo suena más dulce de enero a febrero"),
                LyricLine(150_000L, "[Eco suave de vinilo]")
            ),
            synthRecipe = SynthRecipe(
                bpm = 74,
                rootMidi = 60,
                chordOffsets = listOf(
                    listOf(0, 4, 7, 11, 14),
                    listOf(-3, 0, 4, 7, 10),
                    listOf(2, 5, 9, 12, 16),
                    listOf(-5, -1, 2, 5, 9)
                ),
                style = GrooveStyle.LOFI_RHODES
            )
        ),

        // K-POP
        Song(
            id = "starlight_crush",
            title = "Starlight Crush",
            artist = "NOVA 5",
            album = "Hologram Heart",
            genre = Genre.KPOP,
            durationMs = 196_000L,
            coverRes = R.drawable.img_cover_neon_pulse,
            tintColor = Color(0xFF69C0FF),
            secondaryTintColor = Color(0xFFFF7EB6),
            isNewRelease = true,
            lyrics = listOf(
                LyricLine(0L, "Shimmering neon, ready, set, glow!"),
                LyricLine(13_000L, "Every heartbeat stealing the show"),
                LyricLine(26_000L, "Pastel sparkles lighting up the floor"),
                LyricLine(39_000L, "One glance and I'm wanting more"),
                LyricLine(52_000L, "You're my starlight crush, yeah so bright"),
                LyricLine(65_000L, "Painting rainbow skies in the night"),
                LyricLine(78_000L, "1, 2, 3, feel the magic pop!"),
                LyricLine(91_000L, "Riding this melody straight to the top"),
                LyricLine(106_000L, "Flashlight cameras, glitter in the air"),
                LyricLine(120_000L, "Dreaming together without a care"),
                LyricLine(134_000L, "Hologram heart beating just for you"),
                LyricLine(150_000L, "Electric pink fading into blue"),
                LyricLine(166_000L, "Starlight crush, never let go"),
                LyricLine(182_000L, "Oh-oh-oh, watch us glow!")
            ),
            synthRecipe = SynthRecipe(
                bpm = 128,
                rootMidi = 65,
                chordOffsets = listOf(
                    listOf(0, 4, 7, 11),
                    listOf(2, 5, 9, 12),
                    listOf(-3, 0, 4, 7),
                    listOf(-5, -1, 2, 7)
                ),
                style = GrooveStyle.KPOP_SPARKLE
            )
        ),
        Song(
            id = "sugar_orbit",
            title = "Sugar Orbit",
            artist = "NOVA 5",
            album = "Hologram Heart",
            genre = Genre.KPOP,
            durationMs = 188_000L,
            coverRes = R.drawable.img_cover_solar_bloom,
            tintColor = Color(0xFFFF7EB6),
            secondaryTintColor = Color(0xFF6EF2BE),
            lyrics = listOf(
                LyricLine(0L, "Spinning in your sugar orbit tonight"),
                LyricLine(14_000L, "Cotton candy clouds turning silver and bright"),
                LyricLine(28_000L, "Every little wink is a synthwave spark"),
                LyricLine(42_000L, "Guiding me home through the velvet dark"),
                LyricLine(56_000L, "Round and round like a disco star"),
                LyricLine(72_000L, "Doesn't matter how near or far"),
                LyricLine(88_000L, "La-la-la, feel the rhythm jump"),
                LyricLine(104_000L, "Sweet melody makes my heart thump"),
                LyricLine(122_000L, "Hold my hand, take off into space"),
                LyricLine(142_000L, "Neon confetti all over the place"),
                LyricLine(162_000L, "Sugar orbit, stay in my sky")
            ),
            synthRecipe = SynthRecipe(
                bpm = 132,
                rootMidi = 63,
                chordOffsets = listOf(
                    listOf(0, 4, 7, 11),
                    listOf(-3, 0, 4, 7),
                    listOf(-7, -3, 0, 4),
                    listOf(-5, -1, 2, 7)
                ),
                style = GrooveStyle.KPOP_SPARKLE
            )
        ),

        // ELECTRÓNICA
        Song(
            id = "pulso_arcoiris",
            title = "Pulso Arcoíris",
            artist = "Sora Synth",
            album = "Espectro 2099",
            genre = Genre.ELECTRONIC,
            durationMs = 212_000L,
            coverRes = R.drawable.img_cover_solar_bloom,
            tintColor = Color(0xFF5CE1E6),
            secondaryTintColor = Color(0xFFB794FF),
            isNewRelease = true,
            lyrics = listOf(
                LyricLine(0L, "Frecuencia encendida, cierra los ojos"),
                LyricLine(16_000L, "Cruza el túnel de luces sin cerrojos"),
                LyricLine(32_000L, "Siente el pulso creciendo en tu pecho"),
                LyricLine(48_000L, "Este universo de ondas está hecho"),
                LyricLine(64_000L, "Drop en colores, rosa y cian"),
                LyricLine(82_000L, "Miles de estrellas nos seguirán"),
                LyricLine(100_000L, "Flota en el beat, gravedad cero"),
                LyricLine(120_000L, "Eres el rayo de luz verdadero"),
                LyricLine(142_000L, "Pulso arcoíris, sin fin, sin pausa"),
                LyricLine(164_000L, "La música pura es la única causa"),
                LyricLine(186_000L, "Fade out de cristal en la madrugada")
            ),
            synthRecipe = SynthRecipe(
                bpm = 126,
                rootMidi = 54,
                chordOffsets = listOf(
                    listOf(0, 3, 7, 10),
                    listOf(-4, 0, 3, 7),
                    listOf(3, 7, 10, 14),
                    listOf(-2, 2, 5, 9)
                ),
                style = GrooveStyle.ELECTRONIC_PULSE
            )
        ),
        Song(
            id = "cristal_wave",
            title = "Cristal Wave",
            artist = "Sora Synth",
            album = "Espectro 2099",
            genre = Genre.ELECTRONIC,
            durationMs = 200_000L,
            coverRes = R.drawable.img_cover_neon_pulse,
            tintColor = Color(0xFFB794FF),
            secondaryTintColor = Color(0xFF5CE1E6),
            lyrics = listOf(
                LyricLine(0L, "Olas de luz sobre el horizonte"),
                LyricLine(18_000L, "Cada acorde rompe como cristal"),
                LyricLine(36_000L, "No mires atrás, sigue la corriente"),
                LyricLine(54_000L, "Energía pura en modo digital"),
                LyricLine(72_000L, "Cristal wave, siente el eco subir"),
                LyricLine(92_000L, "La noche entera acaba de abrir"),
                LyricLine(112_000L, "Resplandece el ritmo, vuelve a empezar"),
                LyricLine(134_000L, "Un océano eléctrico listo para brillar"),
                LyricLine(158_000L, "Brilla en violeta, flota en azul"),
                LyricLine(180_000L, "Cristal wave... solo tú")
            ),
            synthRecipe = SynthRecipe(
                bpm = 124,
                rootMidi = 56,
                chordOffsets = listOf(
                    listOf(0, 3, 7, 10),
                    listOf(-5, -2, 2, 5),
                    listOf(-4, 0, 3, 7),
                    listOf(-2, 2, 5, 9)
                ),
                style = GrooveStyle.ELECTRONIC_PULSE
            )
        ),

        // ROCK
        Song(
            id = "ecos_de_ciudad",
            title = "Ecos de Ciudad",
            artist = "Velvet Static",
            album = "Último Semáforo",
            genre = Genre.ROCK,
            durationMs = 216_000L,
            coverRes = R.drawable.img_cover_neon_pulse,
            tintColor = Color(0xFF9F8CFF),
            secondaryTintColor = Color(0xFFFF7EB6),
            lyrics = listOf(
                LyricLine(0L, "Guitarras limpias cruzan la avenida"),
                LyricLine(16_000L, "El último semáforo nos marca la salida"),
                LyricLine(32_000L, "Corrimos sin mapa bajo la tormenta"),
                LyricLine(48_000L, "Gritando canciones que el viento nos cuenta"),
                LyricLine(64_000L, "Ecos de ciudad en el retrovisor"),
                LyricLine(80_000L, "Cambiando el gris por todo el color"),
                LyricLine(98_000L, "Aunque el amplificador se quede sin voz"),
                LyricLine(116_000L, "Seguirá latiendo este acorde feroz"),
                LyricLine(136_000L, "Sube el volumen, abre las ventanas"),
                LyricLine(156_000L, "No nos detiene ni el frío de mañana"),
                LyricLine(176_000L, "Ecos de ciudad, libres al fin"),
                LyricLine(196_000L, "Nuestro concierto nunca llega a su fin")
            ),
            synthRecipe = SynthRecipe(
                bpm = 136,
                rootMidi = 52,
                chordOffsets = listOf(
                    listOf(0, 7, 12),
                    listOf(-4, 3, 8),
                    listOf(-7, 0, 5),
                    listOf(-2, 5, 10)
                ),
                style = GrooveStyle.ROCK_DRIVE
            )
        ),
        Song(
            id = "carretera_violeta",
            title = "Carretera Violeta",
            artist = "Velvet Static",
            album = "Último Semáforo",
            genre = Genre.ROCK,
            durationMs = 204_000L,
            coverRes = R.drawable.img_cover_solar_bloom,
            tintColor = Color(0xFFB794FF),
            secondaryTintColor = Color(0xFFFFE28A),
            lyrics = listOf(
                LyricLine(0L, "Asfalto húmedo refleja el cielo"),
                LyricLine(16_000L, "Tus manos marcan el ritmo del vuelo"),
                LyricLine(32_000L, "Dejamos atrás las luces del centro"),
                LyricLine(48_000L, "Solo importa el fuego que llevo dentro"),
                LyricLine(64_000L, "Carretera violeta hacia el amanecer"),
                LyricLine(82_000L, "Con cada curva volvemos a nacer"),
                LyricLine(100_000L, "Riff que resuena en cada kilómetro"),
                LyricLine(120_000L, "Sin freno alguno en nuestro termómetro"),
                LyricLine(142_000L, "Canta conmigo hasta quedarte sin aire"),
                LyricLine(164_000L, "Que esta noche nadie nos detiene ni nos pare"),
                LyricLine(184_000L, "Carretera violeta...")
            ),
            synthRecipe = SynthRecipe(
                bpm = 130,
                rootMidi = 50,
                chordOffsets = listOf(
                    listOf(0, 7, 12),
                    listOf(5, 12, 17),
                    listOf(3, 10, 15),
                    listOf(-2, 5, 10)
                ),
                style = GrooveStyle.ROCK_DRIVE
            )
        ),

        // BALADAS
        Song(
            id = "cartas_sin_enviar",
            title = "Cartas Sin Enviar",
            artist = "Camila Reyes",
            album = "Piano de Cristal",
            genre = Genre.BALLAD,
            durationMs = 220_000L,
            coverRes = R.drawable.img_cover_lunar_drift,
            tintColor = Color(0xFFFFE28A),
            secondaryTintColor = Color(0xFFB794FF),
            lyrics = listOf(
                LyricLine(0L, "Guardé tu nombre entre páginas blancas"),
                LyricLine(18_000L, "Donde el piano suspira y descansa"),
                LyricLine(36_000L, "Hay recuerdos que brillan bajito"),
                LyricLine(54_000L, "Como velas en un cuarto bonito"),
                LyricLine(72_000L, "Son cartas sin enviar que aprendí a cantar"),
                LyricLine(92_000L, "Palabras suaves que flotan al mar"),
                LyricLine(112_000L, "Si alguna noche escuchas mi voz"),
                LyricLine(132_000L, "Recuerda el brillo que hubo entre los dos"),
                LyricLine(154_000L, "No duele el adiós cuando hubo verdad"),
                LyricLine(176_000L, "Se vuelve luz en la eternidad"),
                LyricLine(198_000L, "Cartas sin enviar... en paz")
            ),
            synthRecipe = SynthRecipe(
                bpm = 68,
                rootMidi = 60,
                chordOffsets = listOf(
                    listOf(0, 4, 7, 11),
                    listOf(-3, 0, 4, 7),
                    listOf(5, 9, 12, 16),
                    listOf(-5, -1, 2, 7)
                ),
                style = GrooveStyle.BALLAD_PIANO
            )
        ),
        Song(
            id = "silencio_dorado",
            title = "Silencio Dorado",
            artist = "Camila Reyes",
            album = "Piano de Cristal",
            genre = Genre.BALLAD,
            durationMs = 208_000L,
            coverRes = R.drawable.img_cover_solar_bloom,
            tintColor = Color(0xFFFFE28A),
            secondaryTintColor = Color(0xFFFF7EB6),
            lyrics = listOf(
                LyricLine(0L, "Cae la tarde pintando el jardín"),
                LyricLine(18_000L, "Un abrazo sereno que no tiene fin"),
                LyricLine(36_000L, "No hacen falta palabras cuando miras así"),
                LyricLine(54_000L, "Todo el ruido del mundo se aleja de mí"),
                LyricLine(72_000L, "Silencio dorado entre tu voz y la mía"),
                LyricLine(92_000L, "Refugio tranquilo de cada melodía"),
                LyricLine(114_000L, "Si tiembla la noche, te presto mi luz"),
                LyricLine(136_000L, "El puerto seguro siempre fuiste tú"),
                LyricLine(160_000L, "Respira despacio, déjate cuidar"),
                LyricLine(184_000L, "En este silencio podemos soñar")
            ),
            synthRecipe = SynthRecipe(
                bpm = 72,
                rootMidi = 57,
                chordOffsets = listOf(
                    listOf(0, 4, 7, 11),
                    listOf(-5, -1, 2, 7),
                    listOf(-3, 0, 4, 7),
                    listOf(5, 9, 12, 16)
                ),
                style = GrooveStyle.BALLAD_PIANO
            )
        ),

        // Extra variety songs (some start unplayed for "No Reproducidos" discovery!)
        Song(
            id = "constelacion_suave",
            title = "Constelación Suave",
            artist = "Mía Solís",
            album = "Destello Pop",
            genre = Genre.POP,
            durationMs = 190_000L,
            coverRes = R.drawable.img_cover_lunar_drift,
            tintColor = Color(0xFF69C0FF),
            secondaryTintColor = Color(0xFF6EF2BE),
            lyrics = listOf(
                LyricLine(0L, "Trazamos líneas entre estrella y estrella"),
                LyricLine(16_000L, "La noche entera se vuelve más bella"),
                LyricLine(32_000L, "Cada punto de luz tiene una canción"),
                LyricLine(48_000L, "Un deseo guardado en la imaginación"),
                LyricLine(64_000L, "Constelación suave brillando en tu voz"),
                LyricLine(84_000L, "Un cielo inmenso hecho para los dos"),
                LyricLine(104_000L, "Sin gravedad, cantando en el viento"),
                LyricLine(126_000L, "Viviendo despacio cada momento"),
                LyricLine(148_000L, "Gira la galaxia al compás del amor"),
                LyricLine(170_000L, "Luz que se enciende en todo color")
            ),
            synthRecipe = SynthRecipe(
                bpm = 115,
                rootMidi = 62,
                chordOffsets = listOf(
                    listOf(0, 4, 7, 11),
                    listOf(-3, 0, 4, 7),
                    listOf(2, 5, 9, 12),
                    listOf(-5, -1, 2, 7)
                ),
                style = GrooveStyle.POP_SHIMMER
            )
        ),
        Song(
            id = "aurora_99",
            title = "Aurora 99",
            artist = "Sora Synth",
            album = "Espectro 2099",
            genre = Genre.ELECTRONIC,
            durationMs = 194_000L,
            coverRes = R.drawable.img_cover_lunar_drift,
            tintColor = Color(0xFF6EF2BE),
            secondaryTintColor = Color(0xFFFF7EB6),
            lyrics = listOf(
                LyricLine(0L, "Despegue suave en noventa y nueve"),
                LyricLine(16_000L, "La lluvia neon sobre el cristal llueve"),
                LyricLine(32_000L, "Sintetizadores flotan en armonía"),
                LyricLine(48_000L, "El futuro nos canta su mejor sinfonía"),
                LyricLine(64_000L, "Aurora noventa y nueve, ven a sentir"),
                LyricLine(84_000L, "Un brillo eterno que nos hace vivir"),
                LyricLine(104_000L, "Suben las luces, baja la tensión"),
                LyricLine(126_000L, "Todo es magia dentro de la canción"),
                LyricLine(148_000L, "Menta y magenta sobre la ciudad"),
                LyricLine(170_000L, "Volando alto en libertad")
            ),
            synthRecipe = SynthRecipe(
                bpm = 120,
                rootMidi = 57,
                chordOffsets = listOf(
                    listOf(0, 3, 7, 10),
                    listOf(-4, 0, 3, 7),
                    listOf(-2, 2, 5, 9),
                    listOf(-5, -1, 2, 7)
                ),
                style = GrooveStyle.ELECTRONIC_PULSE
            )
        )
    )

    val newReleases: List<NewReleaseItem> = songs.filter { it.isNewRelease }.map {
        NewReleaseItem(
            id = "release_${it.id}",
            song = it,
            label = "Estreno ${it.releaseYear} · ${it.genre.label}"
        )
    }

    fun getSongById(id: String): Song? = songs.firstOrNull { it.id == id }
}
