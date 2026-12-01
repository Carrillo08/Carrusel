package PantallaCarrusel


import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.itemsIndexed
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Eco
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.PhotoLibrary
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class, ExperimentalFoundationApi::class)
@Composable
fun pantallaCarrusel() {
    val alumnos = RepositorioAlumnos.listaAlumnos

    // Estado para saber qué alumno (pantalla) está activo actualmente (0 = Alumno 1, 1 = Alumno 2, 2 = Alumno 3)
    var indiceAlumnoSeleccionado by remember { mutableIntStateOf(0) }
    val alumnoActual = alumnos[indiceAlumnoSeleccionado]

    // Estado para mostrar/ocultar el menú selector de las 3 pantallas
    var mostrarMenuAlumnos by remember { mutableStateOf(false) }
    val sheetState = rememberModalBottomSheetState()
    val coroutineScope = rememberCoroutineScope()

    // Estado del carrusel de fotos (se reinicia a la foto 0 cada vez que cambias de alumno)
    val pagerState = rememberPagerState(
        initialPage = 0,
        pageCount = { alumnoActual.fotos.size }
    )

    // Efecto para regresar a la primera foto al cambiar entre Alumno 1, 2 o 3
    LaunchedEffect(indiceAlumnoSeleccionado) {
        pagerState.scrollToPage(0)
    }

    Scaffold(
        topBar = {
            CenterAlignedTopAppBar(
                modifier = Modifier.fillMaxWidth(),
                colors = TopAppBarDefaults.centerAlignedTopAppBarColors(
                    containerColor = Color(0xFF2E7D32)
                ),
                title = {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(
                            text = alumnoActual.nombre,
                            fontWeight = FontWeight.Bold,
                            fontSize = 20.sp
                        )
                        Text(
                            text = "Foto ${pagerState.currentPage + 1} de ${alumnoActual.fotos.size}",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            )
        },
        bottomBar = {
            BarraInferiorEcoweb(
                onBotonCentralClick = { mostrarMenuAlumnos = true }
            )
        }
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .padding(horizontal = 16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Spacer(modifier = Modifier.height(8.dp))
            // carrusel
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f),
                shape = RoundedCornerShape(24.dp),
                elevation = CardDefaults.cardElevation(defaultElevation = 6.dp)
            ) {
                Box(modifier = Modifier.fillMaxSize()) {
                    HorizontalPager(
                        state = pagerState,
                        modifier = Modifier.fillMaxSize()
                    ) { pagina ->
                        Image(
                            painter = painterResource(id = alumnoActual.fotos[pagina]),
                            contentDescription = "Foto ${pagina + 1} de ${alumnoActual.nombre}",
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.fillMaxSize()
                        )
                    }

                    // Etiqueta flotante con matrícula
                    Surface(
                        modifier = Modifier
                            .align(Alignment.TopEnd)
                            .padding(12.dp),
                        color = Color.Black.copy(alpha = 0.6f),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Text(
                            text = alumnoActual.matricula,
                            color = Color.White,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                            style = MaterialTheme.typography.labelMedium
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            // visualizador de indice de foto
            Row(
                horizontalArrangement = Arrangement.Center,
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.fillMaxWidth()
            ) {
                repeat(alumnoActual.fotos.size) { index ->
                    val esSeleccionado = pagerState.currentPage == index
                    Box(
                        modifier = Modifier
                            .padding(horizontal = 2.dp)
                            .size(if (esSeleccionado) 10.dp else 6.dp)
                            .clip(CircleShape)
                            .background(
                                if (esSeleccionado) Color(0xFF2E7D32)
                                else Color.LightGray
                            )
                    )
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

//            // 3. TIRA DE MINIATURAS
//            LazyVerticalGrid(
//                columns = GridCells.Fixed(6),
//                modifier = Modifier
//                    .fillMaxWidth()
//                    .height(130.dp),
//                horizontalArrangement = Arrangement.spacedBy(6.dp),
//                verticalArrangement = Arrangement.spacedBy(6.dp)
//            ) {
//                itemsIndexed(alumnoActual.fotos) { index, fotoRes ->
//                    val esActual = pagerState.currentPage == index
//                    Image(
//                        painter = painterResource(id = fotoRes),
//                        contentDescription = null,
//                        contentScale = ContentScale.Crop,
//                        modifier = Modifier
//                            .aspectRatio(1f)
//                            .clip(RoundedCornerShape(8.dp))
//                            .background(Color.LightGray)
//                            .clickable {
//                                coroutineScope.launch {
//                                    pagerState.animateScrollToPage(index)
//                                }
//                            }
//                            .then(
//                                if (esActual) Modifier.background(Color(0xFF2E7D32).copy(alpha = 0.4f))
//                                else Modifier
//                            )
//                    )
//                }
//            }

            Spacer(modifier = Modifier.height(12.dp))
        }

        // menu de alumnos
        if (mostrarMenuAlumnos) {
            ModalBottomSheet(
                onDismissRequest = { mostrarMenuAlumnos = false },
                sheetState = sheetState,
                shape = RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 20.dp, vertical = 12.dp)
                ) {
                    Text(
                        text = "Selecciona un Alumno",
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold
                    )

                    Spacer(modifier = Modifier.height(16.dp))

                    alumnos.forEachIndexed { index, alumno ->
                        val seleccionado = index == indiceAlumnoSeleccionado
                        Card(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 6.dp)
                                .clickable {
                                    indiceAlumnoSeleccionado = index
                                    mostrarMenuAlumnos = false
                                },
                            colors = CardDefaults.cardColors(
                                containerColor = if (seleccionado) Color(0xFFE8F5E9)
                                else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)
                            ),
                            shape = RoundedCornerShape(16.dp)
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(16.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(44.dp)
                                        .clip(CircleShape)
                                        .background(if (seleccionado) Color(0xFF2E7D32) else Color.Gray),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Person,
                                        contentDescription = null,
                                        tint = Color.White
                                    )
                                }
                                Spacer(modifier = Modifier.width(16.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = alumno.nombre,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 16.sp,
                                        color = if (seleccionado) Color(0xFF1B5E20) else Color.Unspecified
                                    )
                                    Text(
                                        text = "${alumno.fotos.size} fotografías • ${alumno.matricula}",
                                        style = MaterialTheme.typography.bodySmall
                                    )
                                }
                                Icon(
                                    imageVector = Icons.Default.PhotoLibrary,
                                    contentDescription = null,
                                    tint = if (seleccionado) Color(0xFF2E7D32) else Color.Gray
                                )
                            }
                        }
                    }
                    Spacer(modifier = Modifier.height(24.dp))
                }
            }
        }
    }
}

//menu inferior
@Composable
fun BarraInferiorEcoweb(onBotonCentralClick: () -> Unit) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(84.dp)
            .background(Color.Transparent),
        contentAlignment = Alignment.BottomCenter
    ) {

        FloatingActionButton(
            onClick = onBotonCentralClick,
            modifier = Modifier
                .align(Alignment.TopCenter)
                .size(64.dp)
                .shadow(8.dp, CircleShape),
            shape = CircleShape,
            containerColor = Color(0xFF2E7D32),
            contentColor = Color.White
        ) {
            Icon(
                imageVector = Icons.Default.Eco,
                contentDescription = "Seleccionar Alumno",
                modifier = Modifier.size(32.dp)
            )
        }
    }
}