package com.tirhal.ai.ui.components

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.tirhal.ai.R

/**
 * Displays the approved Tarhal brand artwork without cropping or stretching it.
 * The source PNG is stored as an Android drawable-nodpi resource.
 */
@Composable
fun TarhalBrandLogo(
    modifier: Modifier = Modifier,
    imageHeight: Dp = 140.dp
) {
    Image(
        painter = painterResource(id = R.drawable.tarhal_logo),
        contentDescription = "شعار ترحال للسفريات والسياحة",
        contentScale = ContentScale.Fit,
        modifier = modifier
            .fillMaxWidth()
            .height(imageHeight)
    )
}

/** Home-screen logo slot, now backed by the approved transparent brand image. */
@Composable
fun LogoPlaceholder(modifier: Modifier = Modifier) {
    TarhalBrandLogo(
        modifier = modifier,
        imageHeight = 160.dp
    )
}
