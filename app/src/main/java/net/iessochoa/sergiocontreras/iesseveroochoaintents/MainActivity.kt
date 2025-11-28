package net.iessochoa.sergiocontreras.iesseveroochoaintents

import android.Manifest
import android.content.ActivityNotFoundException
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.Language
import androidx.compose.material.icons.filled.Map
import androidx.compose.material.icons.filled.Phone
import androidx.compose.material.icons.filled.Route
import androidx.compose.material.icons.filled.Whatsapp
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonColors
import androidx.compose.material3.ButtonDefaults.buttonColors
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import com.google.android.gms.location.LocationServices
import com.google.android.gms.location.Priority
import com.google.android.gms.tasks.CancellationTokenSource
import net.iessochoa.sergiocontreras.iesseveroochoaintents.ui.theme.IESSeveroOchoaIntentsTheme
import java.net.URLEncoder
import kotlin.text.format
import android.location.Location
import java.util.Locale

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            IESSeveroOchoaIntentsTheme() {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    IESSeveroOchoaIntents()
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun IESSeveroOchoaIntents() {

    val context = LocalContext.current

    // Launcher especial para la cámara en Compose
    // (En este ejemplo solo abre la cámara y captura la miniatura, no guardamos la foto)
    val cameraLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.TakePicturePreview()
    ) { bitmap ->
        // Aquí recibirías la foto (bitmap) si quisieras mostrarla
        // Por ahora no hacemos nada, solo cumplimos el objetivo de abrirla
    }

    val uriHandler = LocalUriHandler.current
    val url = "https://portal.edu.gva.es/03013224/"
    val phoneNumber = "+34966912260"
    val address = "IES Severo Ochoa, Elche"

    val encodedAddress = URLEncoder.encode(address, "UTF-8")
    val geoUri = "geo:0,0?q=$encodedAddress"

    val latitude = "38.2794548"
    val longitude = "-0.7180523"
    val zoom = "16.5"

    // 2. Opcional: Añade una etiqueta al marcador usando el parámetro 'q'.
    // El formato es geo:lat,lng?q=Mi Etiqueta
    val label = "IES Severo Ochoa"
    val encodedLabel = URLEncoder.encode(label, "UTF-8")
    // Unifica la latitud, longitud y etiqueta en el parámetro de búsqueda 'q'
    // para un comportamiento más consistente del zoom.
    val geoUriWithLabel = "geo:0,0?q=$latitude,$longitude($encodedLabel)&z=$zoom"

    val recipient = "info@iesseveroochoa.edu.es"
    val subject = "Consulta desde la App"
    val body = "Hola, me gustaría recibir información sobre..."

    // 2. Codifica los componentes para que sean seguros en un URI.
    val encodedSubject = URLEncoder.encode(subject, "UTF-8")
    val encodedBody = URLEncoder.encode(body, "UTF-8")


    // --- NUEVO CÓDIGO PARA PERMISOS Y UBICACIÓN ---

    // 1. Preparamos el lanzador de la petición de permisos.
    // Este se encargará de mostrar el diálogo al usuario y recibir su respuesta.
    val permissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestMultiplePermissions()
    ) { permissions ->
        // Comprobamos si el permiso de ubicación precisa fue concedido
        if (permissions[Manifest.permission.ACCESS_FINE_LOCATION] == true) {
            // Permiso concedido: procedemos a obtener la ubicación
            Toast.makeText(context, "Permiso concedido. Obteniendo ubicación...", Toast.LENGTH_SHORT).show()
            calculateAndShowDistance(context, latitude, longitude)
        } else {
            // Permiso denegado: informamos al usuario
            Toast.makeText(context, "Permiso de ubicación denegado. No se puede calcular la distancia.", Toast.LENGTH_LONG).show()
        }
    }


    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Panel del Instituto") },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.primary,
                    titleContentColor = MaterialTheme.colorScheme.onPrimary
                )
            )
        }
    ) { paddingValues ->

        // Columna principal para organizar los botones
        Column(
            modifier = Modifier
                .padding(paddingValues)
                .fillMaxSize()
                .padding(16.dp),
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Image(
                painter = painterResource(R.drawable.entrada_ies_severo_ochoa_elche),
                contentDescription = "Entrada del IES Severo Ochoa"
            )

            Spacer(modifier = Modifier.height(16.dp))

            Text(
                text = "Acciones Rápidas",
                fontSize = 24.sp,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.padding(bottom = 32.dp)
            )

            // 1. ABRIR WEB DEL INSTITUTO
            ActionButton(
                text = "Web del Instituto",
                icon = Icons.Filled.Language,
                color = buttonColors(containerColor = MaterialTheme.colorScheme.primary)
            ) {
                uriHandler.openUri(url)
            }

            Spacer(modifier = Modifier.height(16.dp))

            // 2. LLAMAR POR TELÉFONO
            ActionButton(
                text = "Llamar a Secretaría",
                icon = Icons.Filled.Phone,
                color = buttonColors(containerColor = MaterialTheme.colorScheme.secondary)
            ) {
                uriHandler.openUri("tel:$phoneNumber")
            }

            Spacer(modifier = Modifier.height(16.dp))

            // 3. VER UBICACIÓN EN MAPS
            ActionButton(
                text = "Ver en Google Maps",
                icon = Icons.Filled.Map,
                color = buttonColors(containerColor = MaterialTheme.colorScheme.tertiary)
            )   {

                    //uriHandler.openUri(geoUri)
                    uriHandler.openUri(geoUriWithLabel)
                }


            Spacer(modifier = Modifier.height(16.dp))

            // 4. ENVIAR CORREO
            ActionButton(
                text = "Enviar Email",
                icon = Icons.Filled.Email,
                color = buttonColors(containerColor = MaterialTheme.colorScheme.error)
            ) {
                val mailtoUri = "mailto:$recipient?subject=$encodedSubject&body=$encodedBody"
                uriHandler.openUri(mailtoUri)
            }

            Spacer(modifier = Modifier.height(16.dp))

            // 5. Calcular distancia al instituto -- Para trabajar el tema de los permisos
            ActionButton(
                text = "Calcula distancia al Instituto",
                icon = Icons.Filled.Route,
                color = buttonColors(containerColor = MaterialTheme.colorScheme.surfaceVariant, contentColor = MaterialTheme.colorScheme.onSurfaceVariant)
            ) {// Al hacer clic, lanzamos la petición de permisos
                permissionLauncher.launch(
                    arrayOf(
                        Manifest.permission.ACCESS_FINE_LOCATION,
                        Manifest.permission.ACCESS_COARSE_LOCATION
                    )
                )


            }

            Spacer(modifier = Modifier.height(16.dp))

            // 6. MANDAR WHATSAPP
            ActionButton(
                text = "Mandar Whastapp",
                icon = Icons.Filled.Whatsapp,
                color = buttonColors(containerColor = MaterialTheme.colorScheme.tertiaryContainer, contentColor = MaterialTheme.colorScheme.onTertiaryContainer)
            ) {
                sendWhatsAppMessage(
                    context,
                    phoneNumber,
                    "Me gustaría matricularme en vuestros ciclos"
                )


            }

        }
    }
}

fun sendWhatsAppMessage(context: Context, phoneNumber: String, message: String) {
    // 1. El número de teléfono debe estar en formato internacional (p. ej., 34 para España)
    //    sin el '+' ni espacios.
    val internationalFormatNumber = phoneNumber.replace("+", "").replace(" ", "")
    // 2. Codificamos el mensaje para que sea seguro en una URL
    val encodedMessage = URLEncoder.encode(message, "UTF-8")
    // 3. Creamos la URI específica para WhatsApp (Click to Chat)
    val uri = "https://wa.me/$internationalFormatNumber?text=$encodedMessage"

    // 4. Usamos Intent.ACTION_VIEW para abrir la URI
    val intent = Intent(Intent.ACTION_VIEW).apply {
        data = android.net.Uri.parse(uri)
        setPackage("com.whatsapp") // Forzamos WhatsApp normal
    }

    try {
        context.startActivity(intent)
    } catch (e: ActivityNotFoundException) {
        // Aquí capturamos si NO tiene WhatsApp instalado
        // Opcional: Podrías intentar con WhatsApp Business aquí si falla el normal
        Toast.makeText(context, "WhatsApp no está instalado", Toast.LENGTH_SHORT).show()
    }
}


// Componente reutilizable para los botones (para no repetir código visual)
@Composable
fun ActionButton(
    text: String,
    icon: ImageVector,
    color: ButtonColors,
    onClick: () -> Unit
) {
    Button(
        onClick = onClick,
        colors = color,
        modifier = Modifier
            .fillMaxWidth()
            .height(56.dp),
        shape = MaterialTheme.shapes.medium
    ) {
        Icon(imageVector = icon, contentDescription = null)
        Spacer(modifier = Modifier.width(8.dp))
        Text(text = text, fontSize = 18.sp)
    }
}

// NUEVA FUNCIÓN para obtener ubicación y calcular distancia
private fun calculateAndShowDistance(context: Context, instituteLat: String, instituteLon: String) {
    // Obtenemos el cliente de proveedor de ubicación
    val fusedLocationClient = LocationServices.getFusedLocationProviderClient(context)

    // Comprobamos de nuevo si tenemos permiso (es una buena práctica y requerido por el linter)
    if (ContextCompat.checkSelfPermission(context, Manifest.permission.ACCESS_FINE_LOCATION) == PackageManager.PERMISSION_GRANTED) {

        // Usamos getCurrentLocation para una única actualización de alta precisión.
        fusedLocationClient.getCurrentLocation(Priority.PRIORITY_HIGH_ACCURACY,
            CancellationTokenSource().token)
            .addOnSuccessListener { userLocation: Location? ->
                if (userLocation != null) {
                    // Creamos un objeto Location para el instituto
                    val instituteLocation = Location("").apply {
                        latitude = instituteLat.toDouble()
                        longitude = instituteLon.toDouble()
                    }

                    // Calculamos la distancia en metros
                    val distanceInMeters = userLocation.distanceTo(instituteLocation)
                    // Convertimos a kilómetros
                    val distanceInKm = distanceInMeters / 1000f

                    // Mostramos el resultado en un Toast
                    val distanceText = String.format(Locale.getDefault(), "Estás a %.2f km del instituto", distanceInKm)
                    Toast.makeText(context, distanceText, Toast.LENGTH_LONG).show()

                } else {
                    Toast.makeText(context, "No se pudo obtener la ubicación actual.", Toast.LENGTH_SHORT).show()
                }
            }
            .addOnFailureListener { e ->
                Toast.makeText(context, "Error al obtener la ubicación: ${e.message}", Toast.LENGTH_LONG).show()
            }
    }
}

@Preview(showBackground = true)
@Composable
private fun IESSeveroOchoaIntentsPreview() {
    IESSeveroOchoaIntentsTheme() {
        IESSeveroOchoaIntents()
    }
}
