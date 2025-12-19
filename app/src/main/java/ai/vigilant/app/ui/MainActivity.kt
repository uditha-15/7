package ai.vigilant.app.ui

import ai.vigilant.app.data.db.Incident
import ai.vigilant.app.data.db.IncidentDao
import ai.vigilant.app.data.db.AppDatabase
import ai.vigilant.app.data.repo.SettingsRepository
import ai.vigilant.app.sensing.FusionEngine
import ai.vigilant.app.service.GuardianService
import ai.vigilant.app.util.Config
import ai.vigilant.app.util.Permissions
import ai.vigilant.app.util.TestingMode
import ai.vigilant.app.VigilantAiApp
import androidx.room.Room
import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.core.*
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.*
import javax.inject.Inject
import kotlin.math.cos
import kotlin.math.sin

class MainActivity : ComponentActivity() {
    
    private val permissionLauncher = registerForActivityResult(
        ActivityResultContracts.RequestMultiplePermissions()
    ) { permissions ->
        val allGranted = permissions.all { it.value }
        if (allGranted) {
            android.util.Log.d("MainActivity", "All permissions granted")
        } else {
            android.util.Log.w("MainActivity", "Some permissions denied")
        }
    }
    
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        
        setContent {
            VigilantTheme {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    VigilantDashboard(this)
                }
            }
        }
    }
    
    fun requestPermissions() {
        permissionLauncher.launch(Permissions.ALL_PERMISSIONS)
    }
}

@Composable
fun VigilantTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = darkColorScheme(
            primary = Color(0xFF2196F3),
            secondary = Color(0xFF03DAC6),
            tertiary = Color(0xFFBB86FC),
            error = Color(0xFFCF6679),
            background = Color(0xFF121212),
            surface = Color(0xFF1E1E1E),
            onPrimary = Color.White,
            onSecondary = Color.Black,
            onBackground = Color.White,
            onSurface = Color.White,
        ),
        content = content
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun VigilantDashboard(activity: MainActivity) {
    val context = androidx.compose.ui.platform.LocalContext.current
    val app = context.applicationContext as VigilantAiApp
    val incidentDao = remember { 
        Room.databaseBuilder(context, AppDatabase::class.java, "vigilant.db")
            .build().incidentDao()
    }
    val settingsRepository = remember {
        SettingsRepository(context)
    }
    val viewModel = remember { VigilantViewModel(context, incidentDao) }
    
    // Inject dependencies into ViewModel
    LaunchedEffect(Unit) {
        val alertManager = app.retrieveAlertManager()
        viewModel.setAlertManager(alertManager)
        
        val fusionEngine = app.retrieveFusionEngine()
        viewModel.setFusionEngine(fusionEngine)
    }
    val uiState by viewModel.uiState.collectAsState()
    val incidents by viewModel.incidents.collectAsState()
    
    val hasPermissions = remember { 
        mutableStateOf(Permissions.hasRequired(activity)) 
    }
    
    var showContactsSetup by remember { mutableStateOf(false) }
    var showEditContacts by remember { mutableStateOf(false) }
    
    val isContactsSetupComplete by settingsRepository.isContactsSetupComplete().collectAsState(initial = false)
    
    LaunchedEffect(Unit) {
        if (!hasPermissions.value) {
            activity.requestPermissions()
        }
        // Check if contacts are set up
        if (!isContactsSetupComplete) {
            showContactsSetup = true
        }
    }
    
    // Show setup screen if contacts not configured
    if (showContactsSetup) {
        EmergencyContactsSetup(
            activity = activity,
            settingsRepository = settingsRepository,
            onSetupComplete = { showContactsSetup = false }
        )
        return
    }
    
    // Show edit screen if requested
    if (showEditContacts) {
        EditEmergencyContacts(
            activity = activity,
            settingsRepository = settingsRepository,
            onBack = { showEditContacts = false }
        )
        return
    }
    
    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Default.Info,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(28.dp)
                        )
                        Spacer(modifier = Modifier.width(12.dp))
                        Text(
                            text = "VigilantAI",
                            style = MaterialTheme.typography.headlineSmall,
                            fontWeight = FontWeight.Bold
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.surface,
                    titleContentColor = MaterialTheme.colorScheme.onSurface
                )
            )
        }
    ) { paddingValues ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .padding(horizontal = 16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            item {
                Spacer(modifier = Modifier.height(8.dp))
            }
            
            // Permissions Banner
            if (!hasPermissions.value) {
                item {
                    PermissionsBanner(activity = activity)
                }
            }
            
            // Main Risk Indicator
            item {
                RiskIndicatorCard(
                    isRunning = uiState.isRunning,
                    riskScore = uiState.riskScore,
                    onToggleService = viewModel::toggleService
                )
            }
            
            // Sensor Cards Grid
            item {
                SensorGrid(
                    heartRate = uiState.heartRate,
                    temperature = uiState.temperature
                )
            }
            
            // Risk Breakdown
            item {
                RiskBreakdownCard(riskBreakdown = uiState.riskBreakdown)
            }
            
            // Alert History
            // Settings Section
            item {
                SettingsSection(onEditContacts = { showEditContacts = true })
            }
            
            // Stop Alert Button
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(
                        containerColor = Color(0xFFFF5722)
                    ),
                    shape = RoundedCornerShape(20.dp)
                ) {
                    Button(
                        onClick = { viewModel.stopAlert() },
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = Color(0xFFFF5722)
                        ),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Close,
                            contentDescription = null,
                            modifier = Modifier.size(24.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Stop Alert", fontSize = 18.sp, fontWeight = FontWeight.Bold)
                    }
                }
            }
            
            item {
                AlertHistorySection(incidents = incidents)
            }
            
            // Testing Mode
            item {
                TestingModeSection(viewModel = viewModel)
            }
            
            item {
                Spacer(modifier = Modifier.height(16.dp))
            }
        }
    }
}

@Composable
fun PermissionsBanner(activity: MainActivity) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = Color(0xFFFF5722)
        ),
        shape = RoundedCornerShape(16.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = Icons.Default.Warning,
                contentDescription = null,
                tint = Color.White,
                modifier = Modifier.size(24.dp)
            )
            Spacer(modifier = Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "Permissions Required",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = Color.White
                )
                Text(
                    text = "Grant permissions to enable Guardian",
                    style = MaterialTheme.typography.bodySmall,
                    color = Color.White.copy(alpha = 0.9f)
                )
            }
            Button(
                onClick = { activity.requestPermissions() },
                colors = ButtonDefaults.buttonColors(
                    containerColor = Color.White,
                    contentColor = Color(0xFFFF5722)
                )
            ) {
                Text("Grant", fontWeight = FontWeight.Bold)
            }
        }
    }
}

@Composable
fun RiskIndicatorCard(
    isRunning: Boolean,
    riskScore: Double,
    onToggleService: () -> Unit
) {
    val animatedRisk by animateFloatAsState(
        targetValue = riskScore.toFloat(),
        animationSpec = tween(1000, easing = FastOutSlowInEasing),
        label = "risk"
    )
    
    val riskColor = when {
        riskScore < 0.3 -> Color(0xFF4CAF50) // Green
        riskScore < 0.6 -> Color(0xFFFFC107) // Amber
        else -> Color(0xFFF44336) // Red
    }
    
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surface
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = 8.dp),
        shape = RoundedCornerShape(24.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Circular Risk Indicator
            Box(
                modifier = Modifier.size(200.dp),
                contentAlignment = Alignment.Center
            ) {
                CircularRiskIndicator(
                    progress = animatedRisk,
                    color = riskColor,
                    isRunning = isRunning
                )
                
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = "${(animatedRisk * 100).toInt()}%",
                        style = MaterialTheme.typography.displayMedium,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = if (isRunning) "Active" else "Inactive",
                        style = MaterialTheme.typography.bodyMedium,
                        color = if (isRunning) Color(0xFF4CAF50) else Color(0xFF9E9E9E)
                    )
                }
            }
            
            Spacer(modifier = Modifier.height(24.dp))
            
            // Control Button
            Button(
                onClick = onToggleService,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(56.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = if (isRunning) Color(0xFFF44336) else Color(0xFF2196F3)
                ),
                shape = RoundedCornerShape(16.dp)
            ) {
                Icon(
                    imageVector = if (isRunning) Icons.Default.Close else Icons.Default.PlayArrow,
                    contentDescription = null,
                    modifier = Modifier.size(24.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = if (isRunning) "Stop Guardian" else "Start Guardian",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
            }
        }
    }
}

@Composable
fun CircularRiskIndicator(
    progress: Float,
    color: Color,
    isRunning: Boolean
) {
    val infiniteTransition = rememberInfiniteTransition(label = "pulse")
    val scale by infiniteTransition.animateFloat(
        initialValue = 1f,
        targetValue = if (isRunning) 1.05f else 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(1500, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "scale"
    )
    
    Canvas(
        modifier = Modifier
            .size(200.dp)
            .scale(scale)
    ) {
        val strokeWidth = 20.dp.toPx()
        val radius = (size.minDimension - strokeWidth) / 2
        val center = Offset(size.width / 2, size.height / 2)
        
        // Background circle
        drawCircle(
            color = Color(0xFF2D2D2D),
            radius = radius,
            center = center,
            style = Stroke(width = strokeWidth, cap = StrokeCap.Round)
        )
        
        // Progress arc
        drawArc(
            color = color,
            startAngle = -90f,
            sweepAngle = progress * 360f,
            useCenter = false,
            style = Stroke(width = strokeWidth, cap = StrokeCap.Round),
            size = Size(radius * 2, radius * 2),
            topLeft = Offset(center.x - radius, center.y - radius)
        )
        
        // Pulse effect when active
        if (isRunning && progress > 0.6f) {
            val pulseRadius = radius + strokeWidth * scale
            drawCircle(
                color = color.copy(alpha = 0.3f),
                radius = pulseRadius,
                center = center
            )
        }
    }
}

@Composable
fun SensorGrid(
    heartRate: Float,
    temperature: Float
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        SensorCard(
            title = "Heart Rate",
            value = "${heartRate.toInt()}",
            unit = "bpm",
            icon = Icons.Default.Favorite,
            color = Color(0xFFE91E63),
            modifier = Modifier.weight(1f)
        )
        SensorCard(
            title = "Temperature",
            value = "${temperature.toInt()}",
            unit = "°C",
            icon = Icons.Default.Warning,
            color = Color(0xFFFF9800),
            modifier = Modifier.weight(1f)
        )
    }
}

@Composable
fun SensorCard(
    title: String,
    value: String,
    unit: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    color: Color,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier,
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surface
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp),
        shape = RoundedCornerShape(20.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(20.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Box(
                modifier = Modifier
                    .size(48.dp)
                    .clip(CircleShape)
                    .background(color.copy(alpha = 0.15f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = title,
                    tint = color,
                    modifier = Modifier.size(24.dp)
                )
            }
            
            Spacer(modifier = Modifier.height(12.dp))
            
            Text(
                text = title,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.7f)
            )
            
            Spacer(modifier = Modifier.height(4.dp))
            
            Row(
                verticalAlignment = Alignment.Bottom,
                horizontalArrangement = Arrangement.Center
            ) {
                Text(
                    text = value,
                    style = MaterialTheme.typography.headlineMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Text(
                    text = unit,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.7f),
                    modifier = Modifier.padding(bottom = 4.dp)
                )
            }
        }
    }
}

@Composable
fun RiskBreakdownCard(riskBreakdown: Map<String, Double>) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surface
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp),
        shape = RoundedCornerShape(20.dp)
    ) {
        Column(
            modifier = Modifier.padding(20.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.fillMaxWidth()
            ) {
                Icon(
                    imageVector = Icons.Default.Star,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(24.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "Risk Breakdown",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold
                )
            }
            
            Spacer(modifier = Modifier.height(16.dp))
            
            val items = listOf("audio", "motion", "vitals", "dwell")
            items.forEach { key ->
                val value = riskBreakdown[key] ?: 0.0
                val color = when (key) {
                    "audio" -> Color(0xFFE91E63)
                    "motion" -> Color(0xFF2196F3)
                    "vitals" -> Color(0xFFFF5722)
                    "dwell" -> Color(0xFF9C27B0)
                    else -> Color.Gray
                }
                
                RiskProgressItem(
                    label = key.replaceFirstChar { it.uppercaseChar() },
                    progress = value,
                    color = color
                )
                
                if (key != items.last()) {
                    Spacer(modifier = Modifier.height(12.dp))
                }
            }
        }
    }
}

@Composable
fun RiskProgressItem(
    label: String,
    progress: Double,
    color: Color
) {
    Column {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = label,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.8f)
            )
            Text(
                text = "${(progress * 100).toInt()}%",
                style = MaterialTheme.typography.bodyMedium,
                fontWeight = FontWeight.Bold,
                color = color
            )
        }
        
        Spacer(modifier = Modifier.height(8.dp))
        
        LinearProgressIndicator(
            progress = { progress.toFloat() },
            modifier = Modifier
                .fillMaxWidth()
                .height(8.dp)
                .clip(RoundedCornerShape(4.dp)),
            color = color,
            trackColor = color.copy(alpha = 0.2f)
        )
    }
}

@Composable
fun AlertHistorySection(incidents: List<Incident>) {
    Column {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.fillMaxWidth()
        ) {
            Icon(
                imageVector = Icons.Default.Notifications,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(24.dp)
            )
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                text = "Alert History",
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold
            )
        }
        
        Spacer(modifier = Modifier.height(12.dp))
        
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .height(250.dp),
            colors = CardDefaults.cardColors(
                containerColor = MaterialTheme.colorScheme.surface
            ),
            elevation = CardDefaults.cardElevation(defaultElevation = 4.dp),
            shape = RoundedCornerShape(20.dp)
        ) {
            if (incidents.isEmpty()) {
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Icon(
                            imageVector = Icons.Default.CheckCircle,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.3f),
                            modifier = Modifier.size(48.dp)
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = "No alerts yet",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.5f)
                        )
                    }
                }
            } else {
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(12.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    items(incidents.take(10)) { incident ->
                        AlertHistoryItem(incident = incident)
                    }
                }
            }
        }
    }
}

@Composable
fun AlertHistoryItem(incident: Incident) {
    val riskColor = when {
        incident.riskScore < 0.3 -> Color(0xFF4CAF50)
        incident.riskScore < 0.6 -> Color(0xFFFFC107)
        else -> Color(0xFFF44336)
    }
    
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = riskColor.copy(alpha = 0.1f)
        ),
        shape = RoundedCornerShape(12.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .clip(CircleShape)
                    .background(riskColor.copy(alpha = 0.2f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Default.Warning,
                    contentDescription = "Alert",
                    tint = riskColor,
                    modifier = Modifier.size(20.dp)
                )
            }
            
            Spacer(modifier = Modifier.width(12.dp))
            
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "Risk: ${(incident.riskScore * 100).toInt()}%",
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Text(
                    text = SimpleDateFormat("MMM dd, HH:mm", Locale.getDefault())
                        .format(Date(incident.timestampMs)),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f)
                )
            }
        }
    }
}

@Composable
fun TestingModeSection(viewModel: VigilantViewModel) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = Color(0xFFFFF3E0).copy(alpha = 0.1f)
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp),
        shape = RoundedCornerShape(20.dp)
    ) {
        Column(
            modifier = Modifier.padding(20.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    imageVector = Icons.Default.Build,
                    contentDescription = null,
                    tint = Color(0xFFFF9800),
                    modifier = Modifier.size(24.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "Testing Mode",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFFFF9800)
                )
            }
            
            Spacer(modifier = Modifier.height(4.dp))
            
            Text(
                text = "Simulate danger events for testing",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.7f)
            )
            
            Spacer(modifier = Modifier.height(16.dp))
            
            // Testing buttons
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                TestingButton(
                    onClick = { viewModel.simulateDistress() },
                    label = "Distress",
                    color = Color(0xFFE91E63),
                    icon = Icons.Default.Warning,
                    modifier = Modifier.weight(1f)
                )
                TestingButton(
                    onClick = { viewModel.simulateMotion() },
                    label = "Motion",
                    color = Color(0xFF2196F3),
                    icon = Icons.Default.Refresh,
                    modifier = Modifier.weight(1f)
                )
            }
            
            Spacer(modifier = Modifier.height(8.dp))
            
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                TestingButton(
                    onClick = { viewModel.simulateVitals() },
                    label = "Vitals",
                    color = Color(0xFFFF5722),
                    icon = Icons.Default.Favorite,
                    modifier = Modifier.weight(1f)
                )
                TestingButton(
                    onClick = { viewModel.simulateDwell() },
                    label = "Dwell",
                    color = Color(0xFF9C27B0),
                    icon = Icons.Default.LocationOn,
                    modifier = Modifier.weight(1f)
                )
            }
            
            Spacer(modifier = Modifier.height(8.dp))
            
            Button(
                onClick = { viewModel.stopSimulation() },
                modifier = Modifier.fillMaxWidth(),
                colors = ButtonDefaults.buttonColors(
                    containerColor = Color(0xFF4CAF50)
                ),
                shape = RoundedCornerShape(12.dp)
            ) {
                Icon(
                    imageVector = Icons.Default.Refresh,
                    contentDescription = null,
                    modifier = Modifier.size(20.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text("Reset All", fontWeight = FontWeight.Bold)
            }
        }
    }
}

@Composable
fun SettingsSection(onEditContacts: () -> Unit) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surface
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp),
        shape = RoundedCornerShape(20.dp)
    ) {
        Column(
            modifier = Modifier.padding(20.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.fillMaxWidth()
            ) {
                Icon(
                    imageVector = Icons.Default.Settings,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(24.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "Settings",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold
                )
            }
            
            Spacer(modifier = Modifier.height(16.dp))
            
            Button(
                onClick = onEditContacts,
                modifier = Modifier.fillMaxWidth(),
                colors = ButtonDefaults.buttonColors(
                    containerColor = MaterialTheme.colorScheme.primary
                ),
                shape = RoundedCornerShape(12.dp)
            ) {
                Icon(
                    imageVector = Icons.Default.Edit,
                    contentDescription = null,
                    modifier = Modifier.size(20.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text("Edit Emergency Contacts", fontWeight = FontWeight.Bold)
            }
        }
    }
}

@Composable
fun TestingButton(
    onClick: () -> Unit,
    label: String,
    color: Color,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    modifier: Modifier = Modifier
) {
    Button(
        onClick = onClick,
        modifier = modifier.height(48.dp),
        colors = ButtonDefaults.buttonColors(
            containerColor = color
        ),
        shape = RoundedCornerShape(12.dp)
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            modifier = Modifier.size(18.dp)
        )
        Spacer(modifier = Modifier.width(4.dp))
        Text(
            text = label,
            style = MaterialTheme.typography.bodySmall,
            fontWeight = FontWeight.Bold
        )
    }
}

class VigilantViewModel(
    private val context: android.content.Context,
    private val incidentDao: IncidentDao
) : ViewModel() {
    
    private var alertManager: ai.vigilant.app.sensing.AlertManager? = null
    private var fusionEngine: ai.vigilant.app.sensing.FusionEngine? = null
    
    fun setAlertManager(manager: ai.vigilant.app.sensing.AlertManager) {
        alertManager = manager
    }
    
    fun setFusionEngine(engine: ai.vigilant.app.sensing.FusionEngine) {
        fusionEngine = engine
        // Start observing real data
        viewModelScope.launch {
            engine.risk.collect { risk ->
                _riskScore.value = risk
            }
        }
        viewModelScope.launch {
            engine.currentHeartRate.collect { hr ->
                _heartRate.value = hr
            }
        }
        viewModelScope.launch {
            engine.currentTemperature.collect { temp ->
                _temperature.value = temp
            }
        }
    }
    
    fun stopAlert() {
        alertManager?.cancelAlert()
    }
    
    private val _isServiceRunning = MutableStateFlow(false)
    private val _riskScore = MutableStateFlow(0.0)
    private val _heartRate = MutableStateFlow(75f)
    private val _temperature = MutableStateFlow(36.5f)
    private val _riskBreakdown = MutableStateFlow(mapOf<String, Double>())
    private val _incidents = MutableStateFlow<List<Incident>>(emptyList())
    
    init {
        // Load incidents from database
        viewModelScope.launch {
            try {
                incidentDao.getAll().collect { incidents ->
                    _incidents.value = incidents
                    android.util.Log.d("VigilantViewModel", "Loaded ${incidents.size} incidents")
                }
            } catch (e: Exception) {
                android.util.Log.e("VigilantViewModel", "Error loading incidents", e)
            }
        }
    }
    
    val uiState: StateFlow<VigilantUiState> = combine(
        _isServiceRunning,
        _riskScore,
        _heartRate,
        _temperature,
        _riskBreakdown
    ) { isRunning, risk, hr, temp, breakdown ->
        VigilantUiState(
            isRunning = isRunning,
            riskScore = risk,
            heartRate = hr,
            temperature = temp,
            location = null,
            riskBreakdown = breakdown
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = VigilantUiState()
    )
    
    val incidents: StateFlow<List<Incident>> = _incidents
    
    fun toggleService() {
        viewModelScope.launch {
            val intent = Intent(context, GuardianService::class.java)
            try {
                if (!_isServiceRunning.value) {
                    androidx.core.content.ContextCompat.startForegroundService(context, intent)
                } else {
                    context.stopService(intent)
                }
                _isServiceRunning.value = !_isServiceRunning.value
            } catch (t: Throwable) {
                android.util.Log.e("VigilantViewModel", "Failed to toggle service", t)
            }
        }
    }
    
    fun simulateDistress() {
        viewModelScope.launch {
            val intent = Intent(context, GuardianService::class.java).apply {
                action = ai.vigilant.app.service.GuardianService.ACTION_SIMULATE_DISTRESS
            }
            androidx.core.content.ContextCompat.startForegroundService(context, intent)
        }
    }
    
    fun simulateMotion() {
        viewModelScope.launch {
            val intent = Intent(context, GuardianService::class.java).apply {
                action = ai.vigilant.app.service.GuardianService.ACTION_SIMULATE_MOTION
            }
            androidx.core.content.ContextCompat.startForegroundService(context, intent)
        }
    }
    
    fun simulateVitals() {
        viewModelScope.launch {
            val intent = Intent(context, GuardianService::class.java).apply {
                action = ai.vigilant.app.service.GuardianService.ACTION_SIMULATE_VITALS
            }
            androidx.core.content.ContextCompat.startForegroundService(context, intent)
        }
    }
    
    fun simulateDwell() {
        viewModelScope.launch {
            val intent = Intent(context, GuardianService::class.java).apply {
                action = ai.vigilant.app.service.GuardianService.ACTION_SIMULATE_DWELL
            }
            androidx.core.content.ContextCompat.startForegroundService(context, intent)
        }
    }
    
    fun stopSimulation() {
        viewModelScope.launch {
            val intent = Intent(context, GuardianService::class.java).apply {
                action = ai.vigilant.app.service.GuardianService.ACTION_RESET_SIM
            }
            androidx.core.content.ContextCompat.startForegroundService(context, intent)
        }
    }
}

data class VigilantUiState(
    val isRunning: Boolean = false,
    val riskScore: Double = 0.0,
    val heartRate: Float = 0f,
    val temperature: Float = 0f,
    val location: Pair<Double, Double>? = null,
    val riskBreakdown: Map<String, Double> = emptyMap()
)
