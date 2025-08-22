package com.agr.radiolatam.data

object RadioStations {
    val stations = mapOf(
        "Argentina" to listOf(
            "https://24373.live.streamtheworld.com/ASPEN.mp3" to "Aspen FM",
            "https://24273.live.streamtheworld.com/AM790_56AAC.aac" to "Radio Mitre",
            "https://edge02.radiohdvivo.com/stream/continental" to "Radio Continental",
            "https://27693.live.streamtheworld.com/BLUE_FM_100_7AAC.aac" to "Blue FM",
            "https://24273.live.streamtheworld.com/FM999_56AAC.aac" to "La 100 FM"
        ),
        "Bolivia" to listOf(
            "https://stream-151.zeno.fm/5hfx7xfambruv" to "Radio Panamericana",
            "https://usa7.fastcast4u.com/proxy/grflores?mp=/1" to "Radio Fides",
            "https://cast6.asurahosting.com/proxy/irfradio/stream" to "Radio Chacaltaya",
            "https://stream.consultoradas.com/8244/stream" to "Radio Melodía",
            "https://27353.live.streamtheworld.com/DISNEY_BOL_SCAAC.aac" to "Radio Disney"
        ),
        "Chile" to listOf(
            "https://24233.live.streamtheworld.com/CORAZONAAC.aac" to "Radio Corazón FM",
            "https://27583.live.streamtheworld.com/IMAGINAAAC.aac" to "Radio Imagina",
            "hhttps://27323.live.streamtheworld.com/ACTIVAAAC.aac" to "Radio Activa",
            "https://27603.live.streamtheworld.com/LOS40_CHILEAAC.aac" to "Los 40 Chile",
            "https://24493.live.streamtheworld.com/ROCK_AND_POPAAC.aac" to "Rock and Pop"
        ),
        "Colombia" to listOf(
            "https://27383.live.streamtheworld.com/BESAME_MEDELLINAAC.aac" to "Besame FM",
            "https://playerservices.streamtheworld.com/api/livestream-redirect/OLP_BOGOTAAAC.aac" to "Radio Olimpica",
            "https://26653.live.streamtheworld.com/WRADIOAAC.aac" to "La W Radio",
            "https://24373.live.streamtheworld.com/BLURADIO_ADP.aac" to "Blu Radio",
            "https://radio.yaservers.com:6060/stream/1/" to "Barranquilla"
        ),
        "Cuba" to listOf(
            "https://icecast.teveo.cu/XjfW7qWN" to "Radio Progreso",
            "https://icecast.teveo.cu/zrXXWK9F" to "Radio Rebelde",
            "https://icecast.teveo.cu/9Rnrbjzq" to "Radio Enciclopedia",
            "https://icecast.teveo.cu/McW3fLhs" to "Radio Habana Cuba",
            "https://icecast.teveo.cu/j99xztkT" to "Radio Cadena Agramonte"
        ),
        "Ecuador" to listOf(
            "https://stream-159.zeno.fm/3phhik1pblltv" to "Radio la Kariñosa",
            "https://streamingecuador.net:9002/stream" to "Radio Diblu",
            "https://streamingecuador.com:9280/stream" to "Radio Canela",
            "https://streaming.ecuaradios.com/radiomix/stream" to "Radio MIX",
            "https://streamingecuador.com:9810/stream" to "FM Mundo"
        ),
        "Mexico" to listOf(
            "https://18733.live.streamtheworld.com/XEJP_FMAAC.aac" to "Radio Joya",
            "https://14223.live.streamtheworld.com/XERCFM.mp3" to "La Mejor ",
            "https://26183.live.streamtheworld.com/XHEXA.mp3" to "Exa FM",
            "https://20593.live.streamtheworld.com/LOS40_MEXICOAAC.aac" to "Los 40 Radio",
            "https://26253.live.streamtheworld.com/XEQR_FMAAC.aac" to "La Z FM"
        ),
        "Paraguay" to listOf(
            "https://radio.host.com.py/9758/;" to "Audio Hertz Paraguay",
            "https://radio.host.com.py/9840/;" to "Caaguazú Radio",
            "https://radio.host.com.py:7144/;" to "Central FM",
            "https://radio.host.com.py/9572/stream" to "Radio Concierto",
            "https://rds1.radiomagic.com.py:9433/stream" to "Radio Disney"
        ),
        "Peru" to listOf(
            "https://conectperu.com:7000/stream?icy=http" to "Doble Nueve 99 FM",
            "https://cloudstream2032.conectarhosting.com/9558/stream" to "Rock & Pop",
            "https://24283.live.streamtheworld.com/CRP_RITAAC.aac?csegid=1010&dist=1010&_=754846" to "Ritmo Romántica",
            "https://neptuno-2-audio.mediaserver.digital/79525baf-b0f5-4013-a8bd-3c5c293c6561" to "Radio Exitosa",
            "https://stream2.eistreaming.com:10995/;" to "Radio UNO Tacana"
        ),
        "Uruguay" to listOf(
            "https://inolvidable-2.nty.uy/" to "Inolvidable FM",
            "https://azul-3.nty.uy/" to "Azul FM",
            "https://streaming1.hostingmontevideo.com/8034/stream" to "M 24",
            "https://radios.iwstreaming.uy/8030/stream" to "Babel FM",
            "https://delsol-1.nty.uy/?type=http&nocache=2780&dbl=0" to "Del Sol FM"
        ),
        "Venezuela" to listOf(
            "https://acp2.lorini.net:58100/stream" to "La Romantica",
            "https://acp4.lorini.net/proxy/ur2070?mp=/stream" to "Exitos FM",
            "https://stream-142.zeno.fm/e2kzfpr34d0uv" to "Fiesta Latina",
            "https://acp4.lorini.net/proxy/ur2050?mp=/stream" to "La Mega Estacion",
            "https://guri.tepuyserver.net/8457/stream;" to "Temá Stereo FM"
        )
    )

    fun getStationsByCountry(country: String): List<Pair<String, String>> {
        return stations[country] ?: emptyList()
    }
}