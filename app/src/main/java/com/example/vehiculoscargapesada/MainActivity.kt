package com.example.vehiculoscargapesada

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.background
import androidx.compose.foundation.isSystemInDarkTheme // Import correcto
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

// --- MODELO DE DATOS ---

/**
 * Clase de datos para almacenar la información del vehículo.
 */
data class VehicleInfo(
    val id: String,
    val matricula: String,
    val placa: String,
    val empresa: String,
    val status: String, // "VIGENTE" o "CADUCADO"
    val expiryDate: String
)

// --- VIEWMODEL ---

/**
 * ViewModel para manejar la lógica de negocio y el estado de la UI.
 */
class MainViewModel : ViewModel() {

    // Estado para el número de placa ingresado
    var plateNumber by mutableStateOf("")
        private set

    // Estado para el resultado de la búsqueda
    var vehicleResult by mutableStateOf<VehicleInfo?>(null)
        private set

    // Estado para indicar si está cargando
    var isLoading by mutableStateOf(false)
        private set

    /**
     * Actualiza el valor del campo de texto de la placa.
     */
    fun onPlateNumberChange(newPlate: String) {
        plateNumber = newPlate
    }

    /**
     * Simula la búsqueda de la placa.
     * En una app real, aquí se haría la llamada a la API.
     */
    suspend fun onSearchClicked() {
        isLoading = true
        // Simulamos una carga de red
        delay(1500)

        // Lógica de simulación: si la placa termina en "0", caduca; si no, está vigente.
        if (plateNumber.endsWith("0")) {
            vehicleResult = VehicleInfo(
                id = "123",
                matricula = "M-123456",
                placa = plateNumber.uppercase(),
                empresa = "Transportes Rápidos S.A.",
                status = "CADUCADO",
                expiryDate = "15/01/2024"
            )
        } else {
            vehicleResult = VehicleInfo(
                id = "456",
                matricula = "M-654321",
                placa = plateNumber.uppercase(),
                empresa = "Logística Total S.A.C.",
                status = "VIGENTE",
                expiryDate = "30/11/2025"
            )
        }
        isLoading = false
    }
}

// --- ACTIVIDAD PRINCIPAL ---

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            // Usamos el tema que definiremos al final de este archivo
            VehicleConsultTheme {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    AppNavigation()
                }
            }
        }
    }
}

// --- NAVEGACIÓN ---

/**
 * Define las rutas de navegación de la app.
 */
object AppRoutes {
    const val SEARCH = "search"
    const val RESULT = "result"
}

/**
 * Configura el NavHost para la navegación entre pantallas.
 */
@Composable
fun AppNavigation() {
    val navController = rememberNavController()
    val viewModel: MainViewModel = viewModel()

    NavHost(navController = navController, startDestination = AppRoutes.SEARCH) {
        composable(AppRoutes.SEARCH) {
            SearchScreen(
                viewModel = viewModel,
                navController = navController // Pasamos el navController
            )
        }
        composable(AppRoutes.RESULT) {
            ResultScreen(
                viewModel = viewModel,
                onBackClicked = {
                    navController.popBackStack()
                }
            )
        }
    }
}

// --- PANTALLA DE BÚSQUEDA ---

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SearchScreen(
    viewModel: MainViewModel,
    navController: NavController // Recibimos el navController
) {
    val plateNumber = viewModel.plateNumber
    val isLoading = viewModel.isLoading
    val coroutineScope = rememberCoroutineScope() // Para lanzar la corrutina

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
            .statusBarsPadding()
            .navigationBarsPadding(),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Text(
            text = "VEHÍCULOS DE CARGA PESADA",
            style = MaterialTheme.typography.titleLarge,
            fontWeight = FontWeight.Bold
        )
        Spacer(modifier = Modifier.height(16.dp))
        Text(
            text = "CONSULTA TU VEHÍCULO PESADO AQUÍ",
            style = MaterialTheme.typography.bodyLarge
        )
        Spacer(modifier = Modifier.height(32.dp))

        OutlinedTextField(
            value = plateNumber,
            onValueChange = { viewModel.onPlateNumberChange(it) },
            label = { Text("NÚMERO DE PLACA") },
            modifier = Modifier.fillMaxWidth(),
            singleLine = true,
            enabled = !isLoading
        )
        Spacer(modifier = Modifier.height(24.dp))

        Button(
            onClick = {
                // Lanzamos la corrutina de búsqueda
                coroutineScope.launch {
                    viewModel.onSearchClicked()
                    // Si la búsqueda fue exitosa, navegamos
                    if (viewModel.vehicleResult != null) {
                        navController.navigate(AppRoutes.RESULT)
                    }
                }
            },
            modifier = Modifier
                .fillMaxWidth()
                .height(50.dp),
            enabled = !isLoading && plateNumber.isNotBlank()
        ) {
            if (isLoading) {
                CircularProgressIndicator(
                    modifier = Modifier.size(24.dp),
                    color = MaterialTheme.colorScheme.onPrimary
                )
            } else {
                Text("BUSCAR PLACA")
            }
        }
    }
}

// --- PANTALLA DE RESULTADOS ---

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ResultScreen(
    viewModel: MainViewModel,
    onBackClicked: () -> Unit
) {
    val result = viewModel.vehicleResult

    // Si no hay resultado (ej. error o se accede directo), mostrar algo
    if (result == null) {
        Scaffold { paddingValues ->
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(paddingValues),
                contentAlignment = Alignment.Center
            ) {
                Text("No se encontró información.")
                // Botón para volver
                Button(onClick = onBackClicked, modifier = Modifier.align(Alignment.TopStart)) {
                    Text("Volver")
                }
            }
        }
        return
    }

    // Colores para el estado
    val statusColor = if (result.status == "VIGENTE") Color(0xFF4CAF50) else Color(0xFFF44336)
    val onStatusColor = Color.White

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("ANEXO 1") },
                navigationIcon = {
                    IconButton(onClick = onBackClicked) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Volver")
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.primaryContainer,
                    titleContentColor = MaterialTheme.colorScheme.onPrimaryContainer
                )
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Información del vehículo
            Text("MATRÍCULA: ${result.matricula}", style = MaterialTheme.typography.bodyMedium)
            Text("PLACA ${result.placa}", style = MaterialTheme.typography.bodyMedium)
            Text("EMPRESA: ${result.empresa}", style = MaterialTheme.typography.bodyMedium)

            Spacer(modifier = Modifier.height(24.dp))

            // Estado (VIGENTE / CADUCADO)
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(statusColor, shape = RoundedCornerShape(8.dp))
                    .padding(16.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = result.status,
                    color = onStatusColor,
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold
                )
            }

            Spacer(modifier = Modifier.height(8.dp))

            // Fecha
            Text(
                text = result.expiryDate,
                style = MaterialTheme.typography.bodyLarge,
                fontWeight = FontWeight.Bold
            )

            Spacer(modifier = Modifier.height(32.dp))

            // Botones de Pestañas (simulados)
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Button(
                    onClick = { /* TODO: Lógica para esta pestaña */ },
                    modifier = Modifier.weight(1f)
                ) {
                    Text("RUTAS PERMITIDAS")
                }
                Button(
                    onClick = { /* TODO: Lógica para esta pestaña */ },
                    modifier = Modifier.weight(1f),
                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.secondary)
                ) {
                    Text("PERMISO")
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Pestañas inferiores (simuladas)
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                TextButton(
                    onClick = { /* TODO: Lógica para esta pestaña */ },
                    modifier = Modifier.weight(1f) // <-- CORRECCIÓN AQUÍ (era 1L)
                ) {
                    Text("VIAS")
                }
                TextButton(
                    onClick = { /* TODO: Lógica para esta pestaña */ },
                    modifier = Modifier.weight(1f) // <-- CORRECIÓN AQUÍ (era 1L)
                ) {
                    Text("RESTRICCIÓN")
                }
                TextButton(
                    onClick = { /* TODO: Lógica para esta pestaña */ },
                    modifier = Modifier.weight(1f) // <-- CORRECCIÓN AQUÍ
                ) {
                    Text("ZIVIA")
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            Text(
                text = "TIPO DE VÍA: P",
                style = MaterialTheme.typography.bodySmall,
                modifier = Modifier.fillMaxWidth(),
                textAlign = TextAlign.Start
            )
        }
    }
}

// --- TEMA (Bloque corregido y autocontenido) ---
// Esto normally estaría en archivos separados (Theme.kt, Color.kt, Type.kt)
// pero lo ponemos aquí para que el archivo funcione por sí solo.

// Definiciones de color básicas
private val DarkColorScheme = darkColorScheme(
    primary = Color(0xFFBB86FC),
    secondary = Color(0xFF03DAC6),
    tertiary = Color(0xFF3700B3)
)

private val LightColorScheme = lightColorScheme(
    primary = Color(0xFF6200EE),
    secondary = Color(0xFF03DAC6),
    tertiary = Color(0xFF3700B3),
    background = Color(0xFFFFFFFF),
    surface = Color(0xFFFFFFFF),
    onPrimary = Color.White,
    onSecondary = Color.Black,
    onTertiary = Color.White,
    onBackground = Color(0xFF1C1B1F),
    onSurface = Color(0xFF1C1B1F),
)

// Definición de tipografía básica (Esto arregla el error de Typography)
val Typography = Typography(
    bodyLarge = TextStyle(
        fontFamily = FontFamily.Default,
        fontWeight = FontWeight.Normal,
        fontSize = 16.sp,
        lineHeight = 24.sp,
        letterSpacing = 0.5.sp
    )
    /* Puedes añadir más estilos de texto aquí si los necesitas
    titleLarge = TextStyle(
        fontFamily = FontFamily.Default,
        fontWeight = FontWeight.Normal,
        fontSize = 22.sp,
        lineHeight = 28.sp,
        letterSpacing = 0.sp
    ),
    labelSmall = TextStyle(
        fontFamily = FontFamily.Default,
        fontWeight = FontWeight.Medium,
        fontSize = 11.sp,
        lineHeight = 16.sp,
        letterSpacing = 0.5.sp
    )
    */
)

// Función del Tema principal
@Composable
fun VehicleConsultTheme(
    darkTheme: Boolean = isSystemInDarkTheme(), // <-- CORRECCIÓN AQUÍ (era ...InDarksTheme)
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme
    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography, // Usamos la tipografía que acabamos de definir
        content = content
    )
}