package com.example.quranapp

import android.widget.Toast
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.absolutePadding
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.NavigateBefore
import androidx.compose.material.icons.automirrored.rounded.NavigateNext
import androidx.compose.material.icons.automirrored.rounded.Send
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.Download
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material.icons.rounded.Today
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.AbsoluteAlignment
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.PlatformTextStyle
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDirection
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.R
import com.example.quranapp.ui.theme.AmiriQuranFontFamily
import com.example.quranapp.ui.theme.JameelNooriFontFamily
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

@Composable
fun StatusShareDialog(
    initialAyahIndex: Int,
    todayAyahIndex: Int,
    allAyahs: List<DailyAyah>,
    onDismiss: () -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    var currentIndex by remember(initialAyahIndex) {
        mutableIntStateOf(initialAyahIndex.coerceIn(0, (allAyahs.size - 1).coerceAtLeast(0)))
    }
    val currentAyah = remember(currentIndex, allAyahs) {
        DailyAyahs.getAyahByIndex(currentIndex, allAyahs)
    }
    val autoStyle = remember(currentAyah) { StatusThemes.presetForAyah(currentAyah) }
    var selectedStyleId by remember(currentAyah.number) { mutableIntStateOf(autoStyle.id) }
    val activeStyle = remember(selectedStyleId) { StatusThemes.presetForIndex(selectedStyleId) }

    var isProcessing by remember { mutableStateOf(false) }
    val pickerState = rememberLazyListState()

    LaunchedEffect(selectedStyleId) {
        val target = selectedStyleId.coerceIn(0, StatusThemes.presets.lastIndex)
        pickerState.animateScrollToItem(target)
    }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(
            usePlatformDefaultWidth = false,
            decorFitsSystemWindows = false
        )
    ) {
        Surface(
            modifier = Modifier.fillMaxSize(),
            color = Color(0xFF0A0F14)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .statusBarsPadding()
                    .navigationBarsPadding()
                    .padding(horizontal = 14.dp, vertical = 8.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                // Top Header Bar
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    IconButton(
                        onClick = onDismiss,
                        modifier = Modifier.testTag("status_close_btn")
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Close,
                            contentDescription = stringResource(R.string.close_action),
                            tint = Color.White
                        )
                    }

                    Text(
                        text = stringResource(R.string.status_studio_title),
                        style = TextStyle(
                            fontFamily = JameelNooriFontFamily,
                            fontSize = 20.sp,
                            lineHeight = 36.sp,
                            platformStyle = PlatformTextStyle(includeFontPadding = true),
                            color = activeStyle.accentColor
                        ),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )

                    if (currentIndex != todayAyahIndex) {
                        IconButton(
                            onClick = { currentIndex = todayAyahIndex },
                            modifier = Modifier.testTag("status_today_btn")
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Today,
                                contentDescription = stringResource(R.string.today_ayah_heading),
                                tint = activeStyle.accentColor
                            )
                        }
                    } else {
                        Spacer(modifier = Modifier.size(48.dp))
                    }
                }

                // Live 9:16 Status Preview Card with Prev/Next Ayah Navigation
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth()
                        .padding(vertical = 4.dp),
                    contentAlignment = Alignment.Center
                ) {
                    StatusCardLivePreview(
                        ayah = currentAyah,
                        totalAyahs = allAyahs.size,
                        style = activeStyle,
                        modifier = Modifier
                            .aspectRatio(9f / 16f)
                            .testTag("status_live_preview")
                    )

                    // Previous Ayah (RTL right side)
                    Surface(
                        onClick = {
                            currentIndex = (currentIndex - 1 + allAyahs.size) % allAyahs.size
                        },
                        shape = CircleShape,
                        color = Color.Black.copy(alpha = 0.55f),
                        modifier = Modifier
                            .align(Alignment.CenterStart)
                            .size(48.dp)
                            .testTag("status_prev_ayah_btn")
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Rounded.NavigateBefore,
                                contentDescription = stringResource(R.string.prev_ayah_desc),
                                tint = Color.White
                            )
                        }
                    }

                    // Next Ayah (RTL left side)
                    Surface(
                        onClick = {
                            currentIndex = (currentIndex + 1) % allAyahs.size
                        },
                        shape = CircleShape,
                        color = Color.Black.copy(alpha = 0.55f),
                        modifier = Modifier
                            .align(Alignment.CenterEnd)
                            .size(48.dp)
                            .testTag("status_next_ayah_btn")
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Rounded.NavigateNext,
                                contentDescription = stringResource(R.string.next_ayah_desc),
                                tint = Color.White
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(6.dp))

                // 30 Daily Background Styles Picker
                Text(
                    text = stringResource(R.string.choose_status_bg),
                    style = MaterialTheme.typography.labelMedium,
                    color = Color.White.copy(alpha = 0.85f),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 4.dp)
                )
                Spacer(modifier = Modifier.height(4.dp))

                LazyRow(
                    state = pickerState,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("status_bg_picker"),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    contentPadding = PaddingValues(horizontal = 2.dp)
                ) {
                    items(StatusThemes.presets, key = { it.id }) { preset ->
                        val isSelected = preset.id == selectedStyleId
                        Box(
                            modifier = Modifier
                                .size(width = 58.dp, height = 74.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .border(
                                    width = if (isSelected) 2.5.dp else 1.dp,
                                    color = if (isSelected) preset.accentColor else Color.White.copy(alpha = 0.25f),
                                    shape = RoundedCornerShape(12.dp)
                                )
                                .clickable { selectedStyleId = preset.id }
                                .testTag("status_style_chip_${preset.id}")
                        ) {
                            Image(
                                painter = painterResource(preset.drawableRes),
                                contentDescription = preset.labelUrdu,
                                contentScale = ContentScale.Crop,
                                modifier = Modifier.fillMaxSize()
                            )
                            Box(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .background(
                                        Brush.verticalGradient(
                                            colors = listOf(
                                                preset.topOverlayColor.copy(alpha = 0.45f),
                                                preset.bottomOverlayColor.copy(alpha = 0.72f)
                                            )
                                        )
                                    )
                            )
                            if (isSelected) {
                                Box(
                                    modifier = Modifier
                                        .align(Alignment.TopEnd)
                                        .padding(4.dp)
                                        .size(18.dp)
                                        .clip(CircleShape)
                                        .background(preset.accentColor),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.Check,
                                        contentDescription = null,
                                        tint = Color(0xFF10151A),
                                        modifier = Modifier.size(12.dp)
                                    )
                                }
                            }
                            Text(
                                text = QuranIndex.toUrduDigits(preset.id + 1),
                                style = TextStyle(
                                    fontFamily = JameelNooriFontFamily,
                                    fontSize = 13.sp,
                                    color = Color.White,
                                    textAlign = TextAlign.Center
                                ),
                                modifier = Modifier
                                    .align(Alignment.BottomCenter)
                                    .padding(bottom = 2.dp)
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))

                // Action Buttons Row 1: WhatsApp Status + General Social Share
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Button(
                        onClick = {
                            if (isProcessing) return@Button
                            isProcessing = true
                            scope.launch {
                                val res = withContext(Dispatchers.Default) {
                                    val bmp = StatusCardRenderer.renderStatusBitmap(context, currentAyah, activeStyle)
                                    val uri = StatusCardRenderer.createShareUri(context, bmp, currentAyah)
                                    bmp.recycle()
                                    uri
                                }
                                isProcessing = false
                                res.onSuccess { uri ->
                                    StatusCardRenderer.shareImage(context, uri, currentAyah, preferWhatsApp = true)
                                }.onFailure {
                                    Toast.makeText(
                                        context,
                                        context.getString(R.string.status_error_toast),
                                        Toast.LENGTH_SHORT
                                    ).show()
                                }
                            }
                        },
                        enabled = !isProcessing,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = Color(0xFF1E8E4E),
                            contentColor = Color.White
                        ),
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier
                            .weight(1f)
                            .height(50.dp)
                            .testTag("status_whatsapp_btn")
                    ) {
                        if (isProcessing) {
                            CircularProgressIndicator(
                                color = Color.White,
                                strokeWidth = 2.dp,
                                modifier = Modifier.size(18.dp)
                            )
                        } else {
                            Icon(
                                imageVector = Icons.AutoMirrored.Rounded.Send,
                                contentDescription = null,
                                modifier = Modifier.size(19.dp)
                            )
                        }
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = stringResource(R.string.share_whatsapp_status),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }

                    Button(
                        onClick = {
                            if (isProcessing) return@Button
                            isProcessing = true
                            scope.launch {
                                val res = withContext(Dispatchers.Default) {
                                    val bmp = StatusCardRenderer.renderStatusBitmap(context, currentAyah, activeStyle)
                                    val uri = StatusCardRenderer.createShareUri(context, bmp, currentAyah)
                                    bmp.recycle()
                                    uri
                                }
                                isProcessing = false
                                res.onSuccess { uri ->
                                    StatusCardRenderer.shareImage(context, uri, currentAyah, preferWhatsApp = false)
                                }.onFailure {
                                    Toast.makeText(
                                        context,
                                        context.getString(R.string.status_error_toast),
                                        Toast.LENGTH_SHORT
                                    ).show()
                                }
                            }
                        },
                        enabled = !isProcessing,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = activeStyle.accentColor,
                            contentColor = Color(0xFF181409)
                        ),
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier
                            .weight(1f)
                            .height(50.dp)
                            .testTag("status_share_social_btn")
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Share,
                            contentDescription = null,
                            modifier = Modifier.size(20.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = stringResource(R.string.share_social_btn),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }

                Spacer(modifier = Modifier.height(8.dp))

                // Action Buttons Row 2: Save to Gallery + Copy Text
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    OutlinedButton(
                        onClick = {
                            if (isProcessing) return@OutlinedButton
                            isProcessing = true
                            scope.launch {
                                val res = withContext(Dispatchers.Default) {
                                    val bmp = StatusCardRenderer.renderStatusBitmap(context, currentAyah, activeStyle)
                                    val uri = StatusCardRenderer.saveStatusToGallery(context, bmp, currentAyah)
                                    bmp.recycle()
                                    uri
                                }
                                isProcessing = false
                                res.onSuccess {
                                    Toast.makeText(
                                        context,
                                        context.getString(R.string.status_saved_toast),
                                        Toast.LENGTH_SHORT
                                    ).show()
                                }.onFailure {
                                    Toast.makeText(
                                        context,
                                        context.getString(R.string.status_error_toast),
                                        Toast.LENGTH_SHORT
                                    ).show()
                                }
                            }
                        },
                        enabled = !isProcessing,
                        border = BorderStroke(1.dp, activeStyle.accentColor.copy(alpha = 0.7f)),
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp)
                            .testTag("status_save_gallery_btn")
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Download,
                            contentDescription = null,
                            tint = Color.White,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = stringResource(R.string.save_to_gallery_btn),
                            color = Color.White,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }

                    OutlinedButton(
                        onClick = {
                            StatusCardRenderer.copyAyahText(context, currentAyah)
                            Toast.makeText(
                                context,
                                context.getString(R.string.ayah_copied_toast),
                                Toast.LENGTH_SHORT
                            ).show()
                        },
                        border = BorderStroke(1.dp, Color.White.copy(alpha = 0.35f)),
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier
                            .weight(0.72f)
                            .height(48.dp)
                            .testTag("status_copy_text_btn")
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.ContentCopy,
                            contentDescription = null,
                            tint = Color.White,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = stringResource(R.string.copy_ayah_btn),
                            color = Color.White,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun StatusCardLivePreview(
    ayah: DailyAyah,
    totalAyahs: Int,
    style: StatusStylePreset,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .clip(RoundedCornerShape(22.dp))
            .border(1.5.dp, style.accentColor.copy(alpha = 0.72f), RoundedCornerShape(22.dp))
    ) {
        Image(
            painter = painterResource(style.drawableRes),
            contentDescription = ayah.topic,
            contentScale = ContentScale.Crop,
            modifier = Modifier.fillMaxSize()
        )
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        colors = listOf(
                            style.topOverlayColor,
                            style.centerOverlayColor,
                            style.bottomOverlayColor
                        )
                    )
                )
        )
        // Subtle inner ornamental border
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(10.dp)
                .border(
                    width = 1.dp,
                    color = style.accentColor.copy(alpha = 0.45f),
                    shape = RoundedCornerShape(16.dp)
                )
        )

        // Enlarged monogram badge tucked cleanly into the visual top-left corner
        Surface(
            color = Color(0xFF131C25),
            shape = RoundedCornerShape(12.dp),
            border = BorderStroke(1.2.dp, style.accentColor),
            shadowElevation = 4.dp,
            modifier = Modifier
                .align(AbsoluteAlignment.TopLeft)
                .absolutePadding(left = 22.dp, top = 22.dp)
                .size(48.dp)
        ) {
            Image(
                painter = painterResource(R.drawable.ic_al_asr_monogram),
                contentDescription = stringResource(R.string.monogram_content_desc),
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize()
            )
        }

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 22.dp, vertical = 22.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            // Top theme-matched topic pill only (no "آج کی آیت" heading)
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier.padding(top = 66.dp)
            ) {
                Surface(
                    color = style.accentColor.copy(alpha = 0.24f),
                    shape = RoundedCornerShape(50),
                    border = BorderStroke(1.dp, style.accentColor.copy(alpha = 0.8f))
                ) {
                    Text(
                        text = ayah.topic,
                        style = TextStyle(
                            fontFamily = JameelNooriFontFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = if (ayah.topic.length <= 18) 18.sp else 15.sp,
                            lineHeight = if (ayah.topic.length <= 18) 34.sp else 28.sp,
                            letterSpacing = 0.sp,
                            platformStyle = PlatformTextStyle(includeFontPadding = true),
                            color = Color.White,
                            textAlign = TextAlign.Center
                        ),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 2.dp)
                    )
                }
            }

            // Center Arabic verse + divider + Urdu translation + reference
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier.fillMaxWidth()
            ) {
                val arSize = when {
                    ayah.arabicText.length <= 40 -> 24.sp
                    ayah.arabicText.length <= 80 -> 20.sp
                    else -> 17.sp
                }
                Text(
                    text = ayah.arabicText,
                    style = TextStyle(
                        fontFamily = AmiriQuranFontFamily,
                        fontSize = arSize,
                        lineHeight = arSize * 1.65f,
                        color = style.arabicTextColor,
                        textAlign = TextAlign.Center,
                        textDirection = TextDirection.Rtl
                    ),
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(modifier = Modifier.height(10.dp))
                Box(
                    modifier = Modifier
                        .width(90.dp)
                        .height(1.5.dp)
                        .background(style.accentColor.copy(alpha = 0.8f))
                )
                Spacer(modifier = Modifier.height(10.dp))
                Text(
                    text = ayah.urduTranslation,
                    style = TextStyle(
                        fontFamily = JameelNooriFontFamily,
                        fontWeight = FontWeight.Normal,
                        fontSize = if (ayah.urduTranslation.length <= 80) 15.sp else 13.sp,
                        lineHeight = if (ayah.urduTranslation.length <= 80) 29.sp else 25.sp,
                        platformStyle = PlatformTextStyle(includeFontPadding = true),
                        color = style.urduTextColor,
                        textAlign = TextAlign.Center
                    ),
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(modifier = Modifier.height(12.dp))
                Surface(
                    color = Color.Black.copy(alpha = 0.42f),
                    shape = RoundedCornerShape(50),
                    border = BorderStroke(0.8.dp, style.accentColor.copy(alpha = 0.65f))
                ) {
                    Text(
                        text = "${ayah.surahName} • آیت ${QuranIndex.toUrduDigits(ayah.ayahNumber)}",
                        style = TextStyle(
                            fontFamily = JameelNooriFontFamily,
                            fontSize = 12.sp,
                            lineHeight = 22.sp,
                            platformStyle = PlatformTextStyle(includeFontPadding = true),
                            color = style.accentColor
                        ),
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 2.dp)
                    )
                }
            }

            // Balanced bottom breathing room (no day counter or app title footer)
            Spacer(modifier = Modifier.height(18.dp))
        }
    }
}
