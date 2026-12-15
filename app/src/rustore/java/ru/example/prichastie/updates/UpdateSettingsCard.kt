package ru.example.prichastie.updates

import android.content.ActivityNotFoundException
import android.content.Intent
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.core.net.toUri
import ru.example.prichastie.ui.AppButton
import ru.example.prichastie.ui.AppCard
import ru.example.prichastie.ui.Note
import ru.example.prichastie.ui.Sans
import ru.example.prichastie.ui.theme.palette

private const val RUSTORE_PACKAGE = "ru.vk.store"

/** Версия для RuStore: обновления выполняет сам магазин, приложение APK не скачивает. */
@Composable
fun UpdateSettingsCard() {
    val context = LocalContext.current
    val p = palette
    @Suppress("DEPRECATION")
    val installed = remember(context) {
        context.packageManager.getPackageInfo(context.packageName, 0).versionName.orEmpty()
    }
    var message by remember { mutableStateOf<String?>(null) }

    AppCard {
        Text("Обновления", color = p.ink, fontFamily = Sans, fontWeight = FontWeight.Bold)
        Note("Установленная версия: $installed")

        AppButton(
            text = "⟳ Проверить обновления в RuStore",
            modifier = Modifier.padding(vertical = 10.dp),
            onClick = {
                message = null
                val pkg = context.packageName
                val candidates = listOf(
                    Intent(Intent.ACTION_VIEW, "rustore://apps.rustore.ru/app/$pkg".toUri())
                        .setPackage(RUSTORE_PACKAGE),
                    Intent(Intent.ACTION_VIEW, "https://www.rustore.ru/catalog/app/$pkg".toUri())
                )
                val opened = candidates.any { intent ->
                    try {
                        context.startActivity(intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
                        true
                    } catch (_: ActivityNotFoundException) {
                        false
                    } catch (_: SecurityException) {
                        false
                    }
                }
                if (!opened) message = "Не удалось открыть RuStore. Найдите приложение в RuStore вручную."
            }
        )
        message?.let { Note(it) }
        Note("Обновления устанавливает RuStore. Включите в RuStore автообновление, чтобы новые версии приходили сами.")
    }
}
