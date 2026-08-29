package br.com.valmir.eventshow.ui.splash

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.size
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import br.com.valmir.eventshow.R
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

private val Teal = Color(0xFF0F766E)
private val TealLight = Color(0xFFCCF1EC)

@Composable
fun SplashScreen(ready: Boolean, onFinished: () -> Unit) {
    val alpha = remember { Animatable(0f) }
    val scale = remember { Animatable(0.85f) }
    var minDurationElapsed by remember { mutableStateOf(false) }

    LaunchedEffect(Unit) {
        launchAnimations(alpha, scale)
        delay(700)
        minDurationElapsed = true
    }

    // Espera tanto a animação de marca terminar quanto o Firebase confirmar
    // se há uma sessão restaurada, para não mandar um usuário já logado
    // para a tela de login por causa de um delay fixo vencendo primeiro.
    LaunchedEffect(ready, minDurationElapsed) {
        if (ready && minDurationElapsed) onFinished()
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Teal),
        contentAlignment = Alignment.Center,
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier.graphicsLayer {
                this.alpha = alpha.value
                scaleX = scale.value
                scaleY = scale.value
            },
        ) {
            Image(
                painter = painterResource(R.drawable.ic_launcher_foreground),
                contentDescription = null,
                modifier = Modifier.size(180.dp),
            )
            Text(
                text = buildAnnotatedString {
                    withStyle(
                        MaterialTheme.typography.headlineLarge.toSpanStyle()
                            .copy(color = Color.White, fontWeight = FontWeight.Bold)
                    ) {
                        append("Event")
                    }
                    withStyle(
                        MaterialTheme.typography.headlineLarge.toSpanStyle()
                            .copy(color = TealLight, fontWeight = FontWeight.Bold)
                    ) {
                        append("Show")
                    }
                },
                style = MaterialTheme.typography.headlineLarge,
            )
        }
    }
}

private suspend fun launchAnimations(
    alpha: Animatable<Float, *>,
    scale: Animatable<Float, *>,
) {
    coroutineScope {
        launch {
            alpha.animateTo(1f, tween(durationMillis = 600, easing = FastOutSlowInEasing))
        }
        launch {
            scale.animateTo(1f, tween(durationMillis = 600, easing = FastOutSlowInEasing))
        }
    }
}
