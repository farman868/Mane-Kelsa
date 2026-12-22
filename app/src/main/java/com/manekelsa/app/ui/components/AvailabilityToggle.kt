package com.manekelsa.app.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Cancel
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.manekelsa.app.R
import com.manekelsa.app.ui.theme.AlertRed
import com.manekelsa.app.ui.theme.AlertRedBright
import com.manekelsa.app.ui.theme.SuccessGreen
import com.manekelsa.app.ui.theme.SuccessGreenBright

@Composable
fun AvailabilityToggle(
    isAvailable: Boolean,
    interactive: Boolean = true,
    compact: Boolean = false,
    onToggle: (Boolean) -> Unit = {}
) {
    val bgColor by animateColorAsState(
        targetValue = if (isAvailable) SuccessGreen else AlertRed,
        label = "availabilityBg"
    )
    val borderColor = if (isAvailable) SuccessGreenBright else AlertRedBright
    val textRes = if (isAvailable) R.string.worker_available else R.string.worker_busy
    val icon = if (isAvailable) Icons.Filled.CheckCircle else Icons.Filled.Cancel

    val modifier = if (interactive) {
        Modifier
            .then(if (compact) Modifier else Modifier.fillMaxWidth())
            .height(if (compact) 34.dp else 72.dp)
            .clickable { onToggle(isAvailable) }
    } else {
        Modifier
            .then(if (compact) Modifier else Modifier.fillMaxWidth())
            .height(if (compact) 34.dp else 56.dp)
    }

    Surface(
        color = bgColor,
        shape = RoundedCornerShape(if (compact) 50.dp else 14.dp),
        border = BorderStroke(1.dp, borderColor),
        modifier = modifier
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center,
            modifier = Modifier.padding(horizontal = if (compact) 12.dp else 16.dp)
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = Color.White,
                modifier = Modifier.size(if (compact) 16.dp else 26.dp)
            )
            Spacer(modifier = Modifier.width(if (compact) 6.dp else 10.dp))
            Text(
                text = stringResource(id = textRes),
                color = Color.White,
                fontSize = if (compact) 12.sp else 20.sp,
                fontWeight = FontWeight.ExtraBold
            )
        }
    }
}
