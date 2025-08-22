package com.agr.radiolatam


import android.os.Bundle
import android.util.Log
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import com.agr.radiolatam.data.RadioStations
import com.agr.radiolatam.ui.theme.RadioLatamTheme
import com.google.android.gms.ads.AdRequest
import com.google.android.gms.ads.AdSize
import com.google.android.gms.ads.AdView
import com.google.android.gms.ads.MobileAds
import kotlin.math.abs
import kotlin.math.max


class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        MobileAds.initialize(this) {}
        enableEdgeToEdge()
        setContent {
            RadioLatamTheme {
                Box(
                    modifier = Modifier.fillMaxSize(),
                    //contentAlignment = Alignment.Center
                ) {
                    BackgroundImage()
                    CountryFlagsRow()
                    // Banner fijo abajo
                    Box(
                        modifier = Modifier
                            .align(Alignment.BottomCenter)
                    ) {
                        AdMobBanner() // 👈 ESTE ES EL BANNER
                    }
                }

            }
        }
    }

    @Composable
    fun BackgroundImage() {
        val background = painterResource(id = R.drawable.background_image)
        Box(
            modifier = Modifier.fillMaxSize(),
            contentAlignment = Alignment.Center
        ) {
            Image(
                painter = background,
                contentDescription = "Background Image",
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize()
            )
        }
    }

    @Composable
    fun CountryFlagsRow() {
        val context = LocalContext.current
        val countries = listOf(
            "Argentina", "Bolivia", "Chile", "Colombia", "Cuba",
            "Ecuador", "Mexico", "Paraguay", "Peru", "Uruguay", "Venezuela"
        )

        val listState = rememberLazyListState()
        val paddedCountries = listOf("") + countries + listOf("")

        var selectedCountry by remember { mutableStateOf<String?>(null) }
        var currentlyPlayingUrl by remember { mutableStateOf<String?>(null) }
        val centerItem by remember {
            derivedStateOf {
                val visibleItems = listState.layoutInfo.visibleItemsInfo
                val viewportCenter = (listState.layoutInfo.viewportEndOffset * 0.5).toInt()
                visibleItems.minByOrNull {
                    abs((it.offset + it.size / 2) - viewportCenter)
                }?.index ?: 1
            }
        }

        Box(modifier = Modifier.fillMaxSize()) {
            if (selectedCountry == null) {
                // Mostramos el logo centrado en pantalla
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(Color.Blue.copy(alpha = 0.1f)), // 👈 Color de test,
                    contentAlignment = Alignment.Center
                ) {
                    Image(
                        painter = painterResource(id = R.drawable.logo_radio),
                        contentDescription = "App Logo",
                        modifier = Modifier
                            .size(160.dp)
                            .offset(x = 0.dp, y = (-150).dp)
                    )
                }

                // Carrusel de banderas (parte inferior)
                LazyRow(
                    state = listState,
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(bottom = 250.dp),
                    verticalAlignment = Alignment.Bottom
                ) {
                    itemsIndexed(paddedCountries) { index, country ->
                        val distanceFromCenter = abs(centerItem - index)
                        val scale = max(0.7f, 1.1f - (distanceFromCenter * 0.3f))

                        if (country.isNotEmpty()) {
                            Box(
                                modifier = Modifier
                                    .padding(16.dp)
                                    .graphicsLayer(
                                        scaleX = scale,
                                        scaleY = scale
                                    )
                                    .then(if (distanceFromCenter == 0) Modifier.clickable {
                                        Log.d("CountryFlagsRow", "Bandera seleccionada: $country")
                                        selectedCountry = country
                                    } else Modifier)
                            ) {
                                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                    Image(
                                        painter = painterResource(id = getFlagResource(country)),
                                        contentDescription = "$country flag",
                                        modifier = Modifier.size(100.dp)
                                    )
                                    Text(text = country, color = Color.White, fontSize = 18.sp)
                                }
                            }
                        } else {
                            Box(modifier = Modifier.size(150.dp))
                        }
                    }
                }
            } else {
                // Pantalla de reproducción de país
                FlagInTopLeft(
                    country = selectedCountry!!,
                    currentlyPlayingUrl = currentlyPlayingUrl,
                    onPlayClick = { clickedUrl ->
                        if (currentlyPlayingUrl == clickedUrl) {
                            RadioService.stop(context)
                            currentlyPlayingUrl = null
                        } else {
                            RadioService.start(context, clickedUrl)
                            currentlyPlayingUrl = clickedUrl
                        }
                    },
                    onClick = { selectedCountry = null }
                )
            }
        }
    }


    @Composable
    fun FlagInTopLeft(
        country: String,
        currentlyPlayingUrl: String?,
        onPlayClick: (String) -> Unit,
        onClick: () -> Unit
    ) {
        var isInTop by remember { mutableStateOf(false) }

        Log.d("FlagInTopLeft", "Inicialización, isInTop = $isInTop")

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 30.dp, vertical = 50.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable {
                        isInTop = true
                        onClick()
                    }
            ) {
                Image(
                    painter = painterResource(id = getFlagResource(country)),
                    contentDescription = "$country flag",
                    modifier = Modifier.size(60.dp)
                )
                Spacer(modifier = Modifier.width(17.dp))
                Text(
                    text = country,
                    color = Color.White,
                    fontSize = 30.sp,
                )

                Spacer(modifier = Modifier.width(20.dp))

                Image(
                    painter = painterResource(id = R.drawable.recycle_icon),
                    contentDescription = "Reiniciar selección",
                    modifier = Modifier
                        .padding(start = 0.dp)
                        .size(30.dp)
                )
            }

            Spacer(modifier = Modifier.height(45.dp))

            PlayList(
                country = country,
                currentlyPlayingUrl = currentlyPlayingUrl,
                onPlayClick = onPlayClick,
                modifier = Modifier.weight(1f)
            )
        }
    }


    @Composable
    fun PlayList(
        country: String,
        currentlyPlayingUrl: String?,
        onPlayClick: (String) -> Unit,
        modifier: Modifier = Modifier
    ) {
        val stations = RadioStations.getStationsByCountry(country)

        Column(
            modifier = modifier
                .fillMaxWidth()
                .padding(bottom = 32.dp),
            verticalArrangement = Arrangement.spacedBy(24.dp)
        ) {
            stations.take(5).forEach { station ->
                PlayItemList(
                    stationUrl = station.first,
                    stationName = station.second,
                    currentlyPlayingUrl = currentlyPlayingUrl,
                    onPlayClick = onPlayClick
                )
            }
        }
    }


    @Composable
    fun PlayItemList(
        stationUrl: String,
        stationName: String,
        currentlyPlayingUrl: String?,
        onPlayClick: (String) -> Unit
    ) {
        val isPlaying = stationUrl == currentlyPlayingUrl

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(20.dp))
                .background(Color(0x70C8E6C9))
                .padding(horizontal = 10.dp)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(10.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = stationName,
                    modifier = Modifier.weight(1f),
                    style = MaterialTheme.typography.bodyLarge.copy(color = Color.White)
                )

                IconButton(
                    onClick = { onPlayClick(stationUrl) },
                    modifier = Modifier
                        .size(48.dp)
                        .clip(CircleShape)
                        .background(MaterialTheme.colorScheme.secondary)
                ) {
                    Image(
                        painter = painterResource(id = if (isPlaying) R.drawable.stop_buton else R.drawable.play_buton),
                        contentDescription = if (isPlaying) "Botón de Stop" else "Botón de Play"
                    )
                }
            }
        }
    }


    @Composable
    fun AdMobBanner() {
        AndroidView(
            factory = { context ->
                AdView(context).apply {
                    setAdSize(AdSize.BANNER)
                    adUnitId = "ca-app-pub-7098816204689199/4556004285" // Banner de prueba oficial
                    loadAd(AdRequest.Builder().build())
                }
            },
            modifier = Modifier
                .fillMaxWidth()
                .height(300.dp) // podés cambiar esta altura
                .padding(bottom = 30.dp)
        )
    }


    fun getFlagResource(country: String): Int {
        return when (country.lowercase().replace(" ", "_")) {
            "argentina" -> R.drawable.flag_argentina
            "bolivia" -> R.drawable.flag_bolivia
            "chile" -> R.drawable.flag_chile
            "colombia" -> R.drawable.flag_colombia
            "cuba" -> R.drawable.flag_cuba
            "ecuador" -> R.drawable.flag_ecuador
            "mexico" -> R.drawable.flag_mexico
            "paraguay" -> R.drawable.flag_paraguay
            "peru" -> R.drawable.flag_peru
            "uruguay" -> R.drawable.flag_uruguay
            "venezuela" -> R.drawable.flag_venezuela
            else -> R.drawable.placeholder
        }
    }
}