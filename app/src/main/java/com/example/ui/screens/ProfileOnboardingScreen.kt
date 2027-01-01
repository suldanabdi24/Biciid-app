package com.example.ui.screens

import android.Manifest
import android.content.pm.PackageManager
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectTransformGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AddAPhoto
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Crop
import androidx.compose.material.icons.rounded.LocalFireDepartment
import androidx.compose.material.icons.rounded.LocationOn
import androidx.compose.material.icons.rounded.MyLocation
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Slider
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.ClipOp
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.clipPath
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.core.content.ContextCompat
import com.example.R
import com.example.model.UserProfile
import com.example.model.UserProgressState
import com.example.ui.components.BiciidArabicWordmark
import com.example.ui.components.LocalRasterImage
import com.example.ui.components.ProfileAvatar
import com.example.ui.theme.LocalBaroColors
import com.example.ui.theme.calligraphicArabicStyle
import com.example.util.LocationHelper
import com.example.util.ProfileImageHelper
import kotlinx.coroutines.launch
import java.io.File

@Composable
fun ProfileOnboardingScreen(
    initialProfile: UserProfile,
    onComplete: (UserProfile) -> Unit
) {
    var showRegistration by rememberSaveable { mutableStateOf(false) }

    if (!showRegistration) {
        OnboardingSlidesScreen(onGetIn = { showRegistration = true })
        return
    }

    BackHandler { showRegistration = false }

    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val baro = LocalBaroColors.current

    var name by remember { mutableStateOf(initialProfile.name) }
    var age by remember { mutableStateOf(initialProfile.age) }
    var avatarPath by remember { mutableStateOf(initialProfile.avatarPath) }
    var avatarVersion by remember { mutableStateOf(initialProfile.avatarVersion) }
    var locationLabel by remember { mutableStateOf(initialProfile.locationLabel) }
    var locLoading by remember { mutableStateOf(false) }
    var locStatusText by remember { mutableStateOf("") }
    var nameError by remember { mutableStateOf(false) }

    var pendingCropBitmap by remember { mutableStateOf<Bitmap?>(null) }

    val photoPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) {
            scope.launch {
                val bmp = ProfileImageHelper.loadBitmapFromUri(context, uri)
                if (bmp != null) {
                    pendingCropBitmap = bmp
                }
            }
        }
    }

    val locationLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestMultiplePermissions()
    ) { permissions ->
        val granted = permissions[Manifest.permission.ACCESS_FINE_LOCATION] == true ||
            permissions[Manifest.permission.ACCESS_COARSE_LOCATION] == true
        if (granted) {
            locLoading = true
            scope.launch {
                val label = LocationHelper.fetchReadableLocation(context)
                locLoading = false
                if (!label.isNullOrBlank()) {
                    locationLabel = label
                    locStatusText = "Goobtaada waa la helay!"
                } else {
                    locStatusText = "Ogolaanshaha waa la siiyay — GPS-ku weli ma helin cinwaan."
                }
            }
        } else {
            locStatusText = "Waad ka boodi kartaa goobta hadda, waana furi kartaa hadhow."
        }
    }

    val previewProfile = UserProfile(
        name = name,
        age = age,
        avatarPath = avatarPath,
        avatarVersion = avatarVersion,
        locationLabel = locationLabel,
        isOnboarded = false
    )

    if (pendingCropBitmap != null) {
        ProfileCropDialog(
            bitmap = pendingCropBitmap!!,
            onDismiss = { pendingCropBitmap = null },
            onSaveCrop = { croppedPath ->
                avatarPath = croppedPath
                avatarVersion = System.currentTimeMillis()
                pendingCropBitmap = null
            }
        )
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
        contentAlignment = Alignment.TopCenter
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 560.dp)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 22.dp, vertical = 20.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // Generated Calligraphic Arabic B App Icon Crest
            Surface(
                shape = CircleShape,
                color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.35f),
                border = BorderStroke(2.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.35f)),
                modifier = Modifier
                    .size(104.dp)
                    .testTag("registration_arabic_b_icon")
            ) {
                Box(contentAlignment = Alignment.Center, modifier = Modifier.padding(6.dp)) {
                    LocalRasterImage(
                        resId = R.drawable.img_launcher_emblem,
                        contentDescription = "Biciid generated calligraphic Arabic B emblem",
                        contentScale = ContentScale.Crop,
                        modifier = Modifier
                            .fillMaxSize()
                            .clip(CircleShape)
                    )
                }
            }

            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                BiciidArabicWordmark(
                    height = 48.dp,
                    tint = MaterialTheme.colorScheme.primary
                )
                Text(
                    text = "Biciid • Ku soo dhawoow!",
                    style = MaterialTheme.typography.headlineMedium,
                    color = MaterialTheme.colorScheme.onBackground,
                    textAlign = TextAlign.Center
                )
                Text(
                    text = "Macallinkaaga Soomaaliyeed ee lahjadda Liibiya (Tripoli). Furo profile-kaaga si aan u bilowno!",
                    style = MaterialTheme.typography.bodyMedium,
                    color = baro.mutedText,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.padding(top = 4.dp)
                )
            }

            // Profile Photo Upload & Crop Card
            Surface(
                shape = MaterialTheme.shapes.extraLarge,
                color = MaterialTheme.colorScheme.surface,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(18.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    ProfileAvatar(profile = previewProfile, size = 104.dp)

                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        FilledTonalButton(
                            onClick = {
                                photoPickerLauncher.launch(
                                    PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                                )
                            },
                            modifier = Modifier.testTag("onboarding_pick_photo_button")
                        ) {
                            Icon(Icons.Rounded.AddAPhoto, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(6.dp))
                            Text(if (avatarPath.isBlank()) "Soo Geli Sawir" else "Beddel Sawir")
                        }

                        if (avatarPath.isNotBlank() && File(avatarPath).exists()) {
                            OutlinedButton(
                                onClick = {
                                    scope.launch {
                                        val bmp = ProfileImageHelper.loadExistingAvatarForCrop(avatarPath)
                                        if (bmp != null) pendingCropBitmap = bmp
                                    }
                                },
                                modifier = Modifier.testTag("onboarding_crop_photo_button")
                            ) {
                                Icon(Icons.Rounded.Crop, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(Modifier.width(6.dp))
                                Text("Jar")
                            }
                        }
                    }

                    Text(
                        text = "Markaad sawir doorato, toos ayaad u jari kartaa (crop) si goobo qurux badan u noqdo.",
                        style = MaterialTheme.typography.bodySmall,
                        color = baro.mutedText,
                        textAlign = TextAlign.Center
                    )
                }
            }

            // Name & Age Inputs
            Surface(
                shape = MaterialTheme.shapes.large,
                color = MaterialTheme.colorScheme.surface,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    OutlinedTextField(
                        value = name,
                        onValueChange = {
                            name = it
                            if (nameError && it.isNotBlank()) nameError = false
                        },
                        label = { Text("Magacaaga (Your Name)") },
                        placeholder = { Text("Tusaale: Cabdi / Aamina") },
                        leadingIcon = { Icon(Icons.Rounded.Person, contentDescription = null) },
                        isError = nameError,
                        supportingText = if (nameError) {
                            { Text("Fadlan qor magacaaga") }
                        } else null,
                        singleLine = true,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("onboarding_name_input")
                    )

                    OutlinedTextField(
                        value = age,
                        onValueChange = { filtered ->
                            if (filtered.all { it.isDigit() } && filtered.length <= 3) {
                                age = filtered
                            }
                        },
                        label = { Text("Da'daada (Age)") },
                        placeholder = { Text("Tusaale: 22") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        singleLine = true,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("onboarding_age_input")
                    )
                }
            }

            // Location Permission Card
            Surface(
                shape = MaterialTheme.shapes.large,
                color = MaterialTheme.colorScheme.surface,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.LocationOn,
                            contentDescription = null,
                            tint = baro.terracotta
                        )
                        Text(
                            text = "Goobtaada (Location)",
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }
                    Text(
                        text = if (locationLabel.isNotBlank()) {
                            "Goobta hadda: $locationLabel"
                        } else {
                            "U ogolow goobta si macallinku kuugu salaamo magaaladaada."
                        },
                        style = MaterialTheme.typography.bodySmall,
                        color = if (locationLabel.isNotBlank()) baro.success else baro.mutedText
                    )
                    if (locStatusText.isNotBlank()) {
                        Text(
                            text = locStatusText,
                            style = MaterialTheme.typography.labelSmall,
                            color = baro.mutedText
                        )
                    }
                    OutlinedButton(
                        onClick = {
                            val hasPerm = ContextCompat.checkSelfPermission(
                                context, Manifest.permission.ACCESS_COARSE_LOCATION
                            ) == PackageManager.PERMISSION_GRANTED
                            if (hasPerm) {
                                locLoading = true
                                scope.launch {
                                    val label = LocationHelper.fetchReadableLocation(context)
                                    locLoading = false
                                    locationLabel = label ?: ""
                                    locStatusText = if (label != null) "Goobta waa la cusbooneysiiyay!" else "Ma helin cinwaan hadda."
                                }
                            } else {
                                locationLauncher.launch(
                                    arrayOf(
                                        Manifest.permission.ACCESS_FINE_LOCATION,
                                        Manifest.permission.ACCESS_COARSE_LOCATION
                                    )
                                )
                            }
                        },
                        modifier = Modifier.testTag("onboarding_location_button")
                    ) {
                        if (locLoading) {
                            CircularProgressIndicator(modifier = Modifier.size(16.dp), strokeWidth = 2.dp)
                        } else {
                            Icon(Icons.Rounded.MyLocation, contentDescription = null, modifier = Modifier.size(18.dp))
                        }
                        Spacer(Modifier.width(8.dp))
                        Text(if (locationLabel.isBlank()) "Ogolow Goobta (Location)" else "Cusboonaysii Goobta")
                    }
                }
            }

            Button(
                onClick = {
                    val trimmedName = name.trim()
                    if (trimmedName.isEmpty()) {
                        nameError = true
                    } else {
                        onComplete(
                            UserProfile(
                                name = trimmedName,
                                age = age.trim(),
                                avatarPath = avatarPath,
                                avatarVersion = avatarVersion,
                                locationLabel = locationLabel,
                                isOnboarded = true
                            )
                        )
                    }
                },
                contentPadding = PaddingValues(vertical = 16.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("onboarding_start_button")
            ) {
                Icon(Icons.Rounded.Check, contentDescription = null)
                Spacer(Modifier.width(8.dp))
                Text("Bilow Barashada Liibiya", style = MaterialTheme.typography.titleMedium)
            }
            Spacer(Modifier.height(16.dp))
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ProfileEditSheet(
    state: UserProgressState,
    onSaveProfile: (UserProfile) -> Unit,
    onDismiss: () -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val baro = LocalBaroColors.current

    var name by remember { mutableStateOf(state.profile.name) }
    var age by remember { mutableStateOf(state.profile.age) }
    var avatarPath by remember { mutableStateOf(state.profile.avatarPath) }
    var avatarVersion by remember { mutableStateOf(state.profile.avatarVersion) }
    var locationLabel by remember { mutableStateOf(state.profile.locationLabel) }
    var locLoading by remember { mutableStateOf(false) }
    var pendingCropBitmap by remember { mutableStateOf<Bitmap?>(null) }

    val photoPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) {
            scope.launch {
                val bmp = ProfileImageHelper.loadBitmapFromUri(context, uri)
                if (bmp != null) pendingCropBitmap = bmp
            }
        }
    }

    val locationLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestMultiplePermissions()
    ) { permissions ->
        val granted = permissions[Manifest.permission.ACCESS_FINE_LOCATION] == true ||
            permissions[Manifest.permission.ACCESS_COARSE_LOCATION] == true
        if (granted) {
            locLoading = true
            scope.launch {
                val label = LocationHelper.fetchReadableLocation(context)
                locLoading = false
                if (!label.isNullOrBlank()) locationLabel = label
            }
        }
    }

    if (pendingCropBitmap != null) {
        ProfileCropDialog(
            bitmap = pendingCropBitmap!!,
            onDismiss = { pendingCropBitmap = null },
            onSaveCrop = { croppedPath ->
                avatarPath = croppedPath
                avatarVersion = System.currentTimeMillis()
                pendingCropBitmap = null
            }
        )
    }

    val preview = UserProfile(
        name = name,
        age = age,
        avatarPath = avatarPath,
        avatarVersion = avatarVersion,
        locationLabel = locationLabel,
        isOnboarded = true
    )

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = MaterialTheme.colorScheme.surface
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp)
                .padding(bottom = 28.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text(
                text = "Profile-kaaga • Biciid",
                style = MaterialTheme.typography.headlineSmall,
                color = MaterialTheme.colorScheme.onSurface
            )

            ProfileAvatar(profile = preview, size = 96.dp)

            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                FilledTonalButton(
                    onClick = {
                        photoPickerLauncher.launch(
                            PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                        )
                    },
                    modifier = Modifier.testTag("profile_sheet_pick_photo")
                ) {
                    Icon(Icons.Rounded.AddAPhoto, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(6.dp))
                    Text("Beddel Sawir")
                }
                if (avatarPath.isNotBlank() && File(avatarPath).exists()) {
                    OutlinedButton(
                        onClick = {
                            scope.launch {
                                val bmp = ProfileImageHelper.loadExistingAvatarForCrop(avatarPath)
                                if (bmp != null) pendingCropBitmap = bmp
                            }
                        },
                        modifier = Modifier.testTag("profile_sheet_crop_photo")
                    ) {
                        Icon(Icons.Rounded.Crop, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(6.dp))
                        Text("Jar Sawir")
                    }
                }
            }

            // Stats Strip
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                ProfileStatPill("Heer", "Lv ${state.userLevel}", Modifier.weight(1f))
                ProfileStatPill("XP", "${state.totalXp}", Modifier.weight(1f))
                ProfileStatPill("Taxane", "${state.streakDays}m", Modifier.weight(1f))
            }

            OutlinedTextField(
                value = name,
                onValueChange = { name = it },
                label = { Text("Magacaaga") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth().testTag("profile_sheet_name_input")
            )

            OutlinedTextField(
                value = age,
                onValueChange = { if (it.all { c -> c.isDigit() } && it.length <= 3) age = it },
                label = { Text("Da'daada") },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                singleLine = true,
                modifier = Modifier.fillMaxWidth().testTag("profile_sheet_age_input")
            )

            Surface(
                shape = MaterialTheme.shapes.medium,
                color = MaterialTheme.colorScheme.surfaceContainer,
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.padding(12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.weight(1f)
                    ) {
                        Icon(Icons.Rounded.LocationOn, contentDescription = null, tint = baro.terracotta)
                        Text(
                            text = if (locationLabel.isBlank()) "Goob lama gelin" else locationLabel,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }
                    TextButton(
                        onClick = {
                            val hasPerm = ContextCompat.checkSelfPermission(
                                context, Manifest.permission.ACCESS_COARSE_LOCATION
                            ) == PackageManager.PERMISSION_GRANTED
                            if (hasPerm) {
                                locLoading = true
                                scope.launch {
                                    val label = LocationHelper.fetchReadableLocation(context)
                                    locLoading = false
                                    if (!label.isNullOrBlank()) locationLabel = label
                                }
                            } else {
                                locationLauncher.launch(
                                    arrayOf(
                                        Manifest.permission.ACCESS_FINE_LOCATION,
                                        Manifest.permission.ACCESS_COARSE_LOCATION
                                    )
                                )
                            }
                        }
                    ) {
                        if (locLoading) {
                            CircularProgressIndicator(modifier = Modifier.size(16.dp), strokeWidth = 2.dp)
                        } else {
                            Text("Hel")
                        }
                    }
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                OutlinedButton(
                    onClick = onDismiss,
                    modifier = Modifier.weight(1f)
                ) {
                    Text("Ka noqo")
                }
                Button(
                    onClick = {
                        onSaveProfile(
                            preview.copy(
                                name = name.trim().ifEmpty { state.profile.name },
                                age = age.trim()
                            )
                        )
                    },
                    modifier = Modifier.weight(1f).testTag("profile_sheet_save_button")
                ) {
                    Text("Keydi")
                }
            }
        }
    }
}

@Composable
private fun ProfileStatPill(label: String, value: String, modifier: Modifier = Modifier) {
    Surface(
        shape = MaterialTheme.shapes.medium,
        color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.65f),
        modifier = modifier
    ) {
        Column(
            modifier = Modifier.padding(vertical = 10.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = value,
                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                color = MaterialTheme.colorScheme.onPrimaryContainer
            )
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.primary
            )
        }
    }
}

/**
 * Interactive Circular Pan + Zoom Cropper that renders directly to an internal JPEG file.
 */
@Composable
fun ProfileCropDialog(
    bitmap: Bitmap,
    onDismiss: () -> Unit,
    onSaveCrop: (String) -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    var scale by remember { mutableFloatStateOf(1f) }
    var offsetX by remember { mutableFloatStateOf(0f) }
    var offsetY by remember { mutableFloatStateOf(0f) }
    var boxSizePx by remember { mutableFloatStateOf(600f) }
    var saving by remember { mutableStateOf(false) }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Surface(
            color = Color(0xFF0E1416),
            modifier = Modifier.fillMaxSize()
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(20.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.SpaceBetween
            ) {
                // Header
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    IconButton(onClick = onDismiss) {
                        Icon(Icons.Rounded.Close, contentDescription = "Close", tint = Color.White)
                    }
                    Text(
                        text = "Jar Sawirka (Crop)",
                        style = MaterialTheme.typography.titleLarge,
                        color = Color.White
                    )
                    IconButton(
                        onClick = {
                            scale = 1f
                            offsetX = 0f
                            offsetY = 0f
                        }
                    ) {
                        Icon(Icons.Rounded.Refresh, contentDescription = "Reset crop", tint = Color.White)
                    }
                }

                Text(
                    text = "Jiid ama fidi sawirka si aad u dhigto dhexda goobada",
                    style = MaterialTheme.typography.bodySmall,
                    color = Color.White.copy(alpha = 0.8f),
                    textAlign = TextAlign.Center
                )

                // Interactive Crop Frame
                Box(
                    modifier = Modifier
                        .size(290.dp)
                        .clip(MaterialTheme.shapes.large)
                        .background(Color.Black)
                        .onSizeChanged { boxSizePx = it.width.toFloat().coerceAtLeast(1f) }
                        .pointerInput(Unit) {
                            detectTransformGestures { _, pan, zoom, _ ->
                                val newScale = (scale * zoom).coerceIn(1f, 4f)
                                scale = newScale
                                val maxOffset = boxSizePx * (newScale - 0.6f) * 0.5f
                                offsetX = (offsetX + pan.x).coerceIn(-maxOffset, maxOffset)
                                offsetY = (offsetY + pan.y).coerceIn(-maxOffset, maxOffset)
                            }
                        },
                    contentAlignment = Alignment.Center
                ) {
                    Image(
                        bitmap = bitmap.asImageBitmap(),
                        contentDescription = "Crop preview",
                        contentScale = ContentScale.Crop,
                        modifier = Modifier
                            .fillMaxSize()
                            .graphicsLayer {
                                scaleX = scale
                                scaleY = scale
                                translationX = offsetX
                                translationY = offsetY
                            }
                    )
                    // Circular Dark Mask Overlay
                    Canvas(modifier = Modifier.fillMaxSize()) {
                        val radius = size.minDimension / 2f - 8f
                        val circlePath = Path().apply {
                            addOval(
                                Rect(
                                    center = Offset(size.width / 2f, size.height / 2f),
                                    radius = radius
                                )
                            )
                        }
                        clipPath(circlePath, clipOp = ClipOp.Difference) {
                            drawRect(color = Color.Black.copy(alpha = 0.58f))
                        }
                        drawCircle(
                            color = Color.White,
                            radius = radius,
                            style = Stroke(width = 3.dp.toPx())
                        )
                    }
                }

                // Zoom Slider + Save
                Column(
                    modifier = Modifier.fillMaxWidth().widthIn(max = 420.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Text("Zoom", color = Color.White, style = MaterialTheme.typography.labelLarge)
                        Slider(
                            value = scale,
                            onValueChange = { scale = it },
                            valueRange = 1f..4f,
                            modifier = Modifier.weight(1f).testTag("crop_zoom_slider")
                        )
                    }
                    Button(
                        onClick = {
                            saving = true
                            scope.launch {
                                val savedPath = ProfileImageHelper.saveCroppedAvatar(
                                    context = context,
                                    source = bitmap,
                                    cropBoxPx = boxSizePx,
                                    scale = scale,
                                    offsetX = offsetX,
                                    offsetY = offsetY
                                )
                                saving = false
                                if (savedPath != null) {
                                    onSaveCrop(savedPath)
                                } else {
                                    onDismiss()
                                }
                            }
                        },
                        enabled = !saving,
                        contentPadding = PaddingValues(vertical = 15.dp),
                        modifier = Modifier.fillMaxWidth().testTag("crop_save_button")
                    ) {
                        if (saving) {
                            CircularProgressIndicator(modifier = Modifier.size(18.dp), strokeWidth = 2.dp, color = Color.White)
                        } else {
                            Icon(Icons.Rounded.Check, contentDescription = null)
                        }
                        Spacer(Modifier.width(8.dp))
                        Text("Keydi Sawirka Goobada")
                    }
                }
            }
        }
    }
}
