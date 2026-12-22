package com.personal.tiktokdl.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.personal.tiktokdl.ui.theme.Palette
import com.personal.tiktokdl.ui.theme.Radii

@Composable
fun HeroCard(
    value: String,
    caption: String,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .background(brush = Palette.HeroGradient, shape = RoundedCornerShape(Radii.Card))
            .padding(horizontal = 24.dp, vertical = 20.dp),
    ) {
        Text(
            text = value,
            style = MaterialTheme.typography.displayLarge.copy(fontSize = 56.sp),
            color = Palette.OnPastel,
        )
        Spacer(modifier = Modifier.height(2.dp))
        Text(
            text = caption,
            style = MaterialTheme.typography.labelMedium,
            color = Palette.OnPastelSecondary,
        )
    }
}
