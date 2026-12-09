package ru.example.prichastie

import android.content.ActivityNotFoundException
import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.widget.Toast
import androidx.annotation.DrawableRes
import androidx.compose.foundation.Image
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.net.toUri
import ru.example.prichastie.ui.AppButton
import ru.example.prichastie.ui.AppCard
import ru.example.prichastie.ui.Note
import ru.example.prichastie.ui.Sans
import ru.example.prichastie.ui.Serif
import ru.example.prichastie.ui.theme.palette

// Контакты (меняйте здесь)
private const val PHONE = "+79636981220"
private const val TELEGRAM_URL = "https://t.me/Pushkino_Avto"
private const val WHATSAPP_URL = "https://wa.me/79636981220"
private const val GITHUB_URL = "https://github.com/vahmurka1975"
private const val MAX_PACKAGE = "ru.oneme.app"
private const val MAX_SITE = "https://max.ru"
private const val DONATE_URL = "https://qr.nspk.ru/BS1A0058M48QPB5B8J5AL5GN4J8HE039"

private fun openUrl(context: Context, url: String) {
    try {
        context.startActivity(Intent(Intent.ACTION_VIEW, url.toUri()).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
    } catch (_: ActivityNotFoundException) {
        Toast.makeText(context, "Не найдено приложение, чтобы открыть ссылку", Toast.LENGTH_SHORT).show()
    }
}

/** У MAX нет общедоступной ссылки «написать по номеру»: копируем номер и открываем приложение. */
private fun openMax(context: Context) {
    context.getSystemService(ClipboardManager::class.java)
        ?.setPrimaryClip(ClipData.newPlainText("Телефон", PHONE))
    Toast.makeText(context, "Номер $PHONE скопирован — вставьте его в поиск MAX", Toast.LENGTH_LONG).show()
    val launch = context.packageManager.getLaunchIntentForPackage(MAX_PACKAGE)
    if (launch != null) {
        context.startActivity(launch.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
    } else {
        openUrl(context, MAX_SITE)
    }
}

@Composable
private fun ContactIcon(@DrawableRes icon: Int, label: String, onClick: () -> Unit, modifier: Modifier = Modifier) {
    val p = palette
    Column(
        modifier.clip(RoundedCornerShape(12.dp)).clickable(onClick = onClick).padding(vertical = 8.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Image(painter = painterResource(icon), contentDescription = label, modifier = Modifier.size(40.dp))
        Spacer(Modifier.height(4.dp))
        Text(label, color = p.mut, fontFamily = Sans, fontSize = 11.sp, textAlign = TextAlign.Center)
    }
}

/** Капсула «Обратная связь». */
@Composable
fun FeedbackCard() {
    val context = LocalContext.current
    val p = palette
    AppCard {
        Text("Обратная связь", color = p.ink, fontFamily = Sans, fontWeight = FontWeight.Bold)
        Note("Заметили опечатку в молитвах, ошибку или есть пожелание? Напишите — каждое сообщение прочитаем с благодарностью.")
        Spacer(Modifier.height(8.dp))
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceEvenly) {
            ContactIcon(R.drawable.ic_max, "MAX", { openMax(context) }, Modifier.weight(1f))
            ContactIcon(R.drawable.ic_telegram, "Telegram", { openUrl(context, TELEGRAM_URL) }, Modifier.weight(1f))
            ContactIcon(R.drawable.ic_whatsapp, "WhatsApp", { openUrl(context, WHATSAPP_URL) }, Modifier.weight(1f))
            ContactIcon(R.drawable.ic_github, "GitHub", { openUrl(context, GITHUB_URL) }, Modifier.weight(1f))
        }
    }
}

/** Капсула «Поддержать проект». */
@Composable
fun SupportCard() {
    val context = LocalContext.current
    val p = palette
    AppCard {
        Text("Поддержать проект", color = p.ink, fontFamily = Sans, fontWeight = FontWeight.Bold)
        Spacer(Modifier.height(4.dp))
        Note(
            "Приложение бесплатное и останется таким — без рекламы и платных функций. " +
                "Если оно помогает вам готовиться к Таинству и вы желаете поддержать его развитие " +
                "(новые тексты, аудиозаписи, исправления), будем благодарны за любую посильную помощь."
        )
        Spacer(Modifier.height(6.dp))
        Note(
            "Пожертвование совершенно добровольно и ни на что в приложении не влияет. " +
                "А самая ценная поддержка — ваша молитва о трудящихся над ним."
        )
        Spacer(Modifier.height(6.dp))
        Text(
            "«Каждый уделяй по расположению сердца, не с огорчением и не с принуждением; " +
                "ибо доброхотно дающего любит Бог» (2 Кор. 9:7)",
            color = p.ink, fontFamily = Serif, fontSize = 13.sp, lineHeight = 18.sp
        )
        Spacer(Modifier.height(12.dp))
        AppButton("♡ Поддержать по СБП", { openUrl(context, DONATE_URL) })
        Spacer(Modifier.height(6.dp))
        Note("Спаси Господи!", Modifier.fillMaxWidth(), align = TextAlign.Center)
    }
}
