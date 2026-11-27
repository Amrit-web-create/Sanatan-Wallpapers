package com.sanatan.wallpaper.ui

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.widget.Toast
import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.outlined.Email
import androidx.compose.material.icons.outlined.Lock
import androidx.compose.material.icons.outlined.Star
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.sanatan.wallpaper.util.AppInfo
import com.sanatan.wallpaper.util.ShareUtil

private fun safeLaunch(ctx: Context, intent: Intent) {
    try {
        ctx.startActivity(intent)
    } catch (e: Exception) {
        Toast.makeText(ctx, "Unable to open", Toast.LENGTH_SHORT).show()
    }
}

// ---------------- Settings tab ----------------
@Composable
fun SettingsTab(vm: MainViewModel, pad: PaddingValues, onPage: (String) -> Unit) {
    val ctx = LocalContext.current
    val mode by vm.themeMode.collectAsStateWithLifecycle()
    val cols by vm.gridCols.collectAsStateWithLifecycle()
    val cardShape = RoundedCornerShape(28.dp)

    Column(
        Modifier
            .fillMaxSize()
            .padding(top = pad.calculateTopPadding())
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 22.dp)
    ) {
        Text(
            "Settings", fontSize = 44.sp, fontWeight = FontWeight.Bold, fontFamily = FontFamily.Serif,
            color = Pal.text, modifier = Modifier.padding(top = 20.dp, bottom = 26.dp)
        )

        SectionLabel("Appearance")
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            ThemeTile("Light", 1, mode == 1, Modifier.weight(1f)) { vm.setTheme(1) }
            ThemeTile("Dark", 2, mode == 2, Modifier.weight(1f)) { vm.setTheme(2) }
            ThemeTile("System", 0, mode == 0, Modifier.weight(1f)) { vm.setTheme(0) }
        }
        Spacer(Modifier.height(22.dp))
        PrefRow("Wallpapers per row", icon = { Glyph("grid4", Modifier.size(24.dp), Pal.text) }) {
            Segmented(listOf("2", "3", "4"), cols - 2) { i -> vm.setGridCols(i + 2) }
        }

        Spacer(Modifier.height(26.dp))
        SectionLabel("More")
        SettingRow("Rate Us", { Icon(Icons.Outlined.Star, null, tint = Pal.text, modifier = Modifier.size(26.dp)) }) { onPage("rate") }
        Divider1()
        SettingRow("Privacy Policy", { Icon(Icons.Outlined.Lock, null, tint = Pal.text, modifier = Modifier.size(25.dp)) }) { onPage("privacy") }
        Divider1()
        SettingRow("Help", { Text("?", fontSize = 24.sp, fontWeight = FontWeight.Bold, color = Pal.text) }) { onPage("help") }
        Divider1()
        SettingRow("Contact Us", { Icon(Icons.Outlined.Email, null, tint = Pal.text, modifier = Modifier.size(25.dp)) }) { onPage("contact") }

        Spacer(Modifier.height(30.dp))
        SectionLabel("Developer")
        Row(
            Modifier.fillMaxWidth().clip(cardShape).background(Pal.accentSoft).border(1.dp, Pal.accentLine, cardShape)
                .clickable { onPage("about") }.padding(20.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(Modifier.size(62.dp).clip(CircleShape).background(Pal.accent), contentAlignment = Alignment.Center) {
                Text(AppInfo.DEVELOPER_NAME.take(1), fontSize = 30.sp, fontWeight = FontWeight.Bold, fontFamily = FontFamily.Serif, color = InkDark)
            }
            Spacer(Modifier.width(16.dp))
            Column(Modifier.weight(1f)) {
                Text(AppInfo.DEVELOPER_NAME, fontSize = 25.sp, fontWeight = FontWeight.Bold, fontFamily = FontFamily.Serif, color = Pal.text)
                Text(AppInfo.DEVELOPER_ROLE, fontSize = 18.sp, color = Pal.muted)
            }
            Text("\u203A", fontSize = 30.sp, color = Pal.muted)
        }

        Spacer(Modifier.height(22.dp))
        val lightMode = Pal.btn == InkDark
        Column(Modifier.fillMaxWidth().clip(cardShape).background(Pal.btn).padding(24.dp)) {
            Text(
                "Share Sanatan Wallpaper with your friends", fontSize = 28.sp, lineHeight = 35.sp,
                fontWeight = FontWeight.Bold, fontFamily = FontFamily.Serif, color = Pal.onBtn
            )
            Spacer(Modifier.height(18.dp))
            Box(
                Modifier.clip(CircleShape).background(if (lightMode) Pal.accent else InkDark).clickable { ShareUtil.share(ctx, null) }
                    .padding(horizontal = 30.dp, vertical = 15.dp)
            ) { Text("Share Now", fontSize = 19.sp, fontWeight = FontWeight.Bold, fontFamily = FontFamily.Serif, color = if (lightMode) InkDark else Pal.accent) }
        }

        Spacer(Modifier.height(34.dp))
        Column(Modifier.fillMaxWidth(), horizontalAlignment = Alignment.CenterHorizontally) {
            Text("Sanatan Wallpaper", fontSize = 20.sp, fontWeight = FontWeight.Bold, fontFamily = FontFamily.Serif, color = Pal.text)
            Spacer(Modifier.height(4.dp))
            Text("Version 1.0.0", fontSize = 16.sp, color = Pal.muted)
            Spacer(Modifier.height(2.dp))
            Text("Made with devotion by " + AppInfo.DEVELOPER_NAME, fontSize = 16.sp, color = Pal.muted)
        }
        Spacer(Modifier.height(pad.calculateBottomPadding()))
    }
}

@Composable
private fun SectionLabel(text: String) {
    Text(text, fontSize = 19.sp, fontWeight = FontWeight.Bold, fontFamily = FontFamily.Serif, color = Pal.muted, modifier = Modifier.padding(start = 4.dp, bottom = 12.dp))
}

@Composable
private fun OptionTile(label: String, selected: Boolean, modifier: Modifier, onClick: () -> Unit, preview: @Composable () -> Unit) {
    val shape = RoundedCornerShape(22.dp)
    Column(
        modifier
            .clip(shape)
            .background(if (selected) Pal.accentSoft else Color.Transparent)
            .border(if (selected) 2.dp else 1.dp, if (selected) Pal.accent else Pal.line, shape)
            .clickable(onClick = onClick)
            .padding(vertical = 18.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Box(Modifier.height(34.dp), contentAlignment = Alignment.Center) { preview() }
        Spacer(Modifier.height(12.dp))
        Text(label, fontSize = 18.sp, fontWeight = if (selected) FontWeight.Bold else FontWeight.SemiBold, color = Pal.text)
    }
}

/** 1 = light, 2 = dark, 0 = system (half and half) */
@Composable
private fun ThemeSwatch(kind: Int) {
    val shape = RoundedCornerShape(9.dp)
    val light = Color.White
    val dark = Color(0xFF111114)
    Row(Modifier.size(width = 46.dp, height = 32.dp).clip(shape).border(1.dp, Color(0xFFD5D5DB), shape)) {
        when (kind) {
            1 -> Box(Modifier.weight(1f).fillMaxHeight().background(light))
            2 -> Box(Modifier.weight(1f).fillMaxHeight().background(dark))
            else -> {
                Box(Modifier.weight(1f).fillMaxHeight().background(light))
                Box(Modifier.weight(1f).fillMaxHeight().background(dark))
            }
        }
    }
}

/** One compact line: label on the left, small segmented control on the right. */
@Composable
private fun ThemeTile(label: String, kind: Int, selected: Boolean, modifier: Modifier, onClick: () -> Unit) {
    val shape = RoundedCornerShape(16.dp)
    val gold = Pal.accent
    Column(modifier.clip(RoundedCornerShape(16.dp)).clickable(onClick = onClick), horizontalAlignment = Alignment.CenterHorizontally) {
        Box(
            Modifier.fillMaxWidth().aspectRatio(1.3f).clip(shape)
                .border(if (selected) 2.5.dp else 1.dp, if (selected) gold else Pal.line, shape)
        ) {
            Canvas(Modifier.fillMaxSize()) {
                val w = size.width
                val h = size.height
                val light = Color.White
                val dark = Color(0xFF1F1B14)
                when (kind) {
                    1 -> drawRect(light)
                    2 -> drawRect(dark)
                    else -> {
                        drawRect(light)
                        val tri = Path().apply { moveTo(w, 0f); lineTo(w, h); lineTo(0f, h); close() }
                        drawPath(tri, dark)
                    }
                }
                val lineCol = if (kind == 2) Color(0xFF8A8577) else Color(0xFF8E8E8E)
                drawLine(lineCol, Offset(w * 0.14f, h * 0.2f), Offset(w * 0.46f, h * 0.2f), strokeWidth = h * 0.05f, cap = StrokeCap.Round)
                drawLine(lineCol, Offset(w * 0.14f, h * 0.33f), Offset(w * 0.32f, h * 0.33f), strokeWidth = h * 0.05f, cap = StrokeCap.Round)
                drawCircle(gold, radius = h * 0.09f, center = Offset(w * 0.82f, h * 0.78f))
            }
        }
        Spacer(Modifier.height(8.dp))
        Text(label, fontSize = 19.sp, fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium, color = Pal.text)
    }
}

@Composable
private fun PrefRow(label: String, icon: (@Composable () -> Unit)? = null, control: @Composable () -> Unit) {
    Row(
        Modifier.fillMaxWidth().padding(vertical = 7.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        if (icon != null) {
            Box(Modifier.size(44.dp).clip(CircleShape).background(Pal.accentSoft), contentAlignment = Alignment.Center) { icon() }
            Spacer(Modifier.width(14.dp))
        }
        Text(label, modifier = Modifier.weight(1f), fontSize = 22.sp, lineHeight = 27.sp, fontWeight = FontWeight.Medium, fontFamily = FontFamily.Serif, color = Pal.text, maxLines = 2)
        Spacer(Modifier.width(8.dp))
        control()
    }
}

@Composable
private fun Segmented(options: List<String>, selected: Int, glyphs: List<String>? = null, onSelect: (Int) -> Unit) {
    val shape = RoundedCornerShape(14.dp)
    Row(
        Modifier.clip(shape).background(Pal.card).border(1.dp, Pal.line, shape).padding(3.dp),
        horizontalArrangement = Arrangement.spacedBy(2.dp)
    ) {
        options.forEachIndexed { i, o ->
            val sel = i == selected
            Row(
                Modifier
                    .height(44.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(if (sel) Pal.accent else Color.Transparent)
                    .clickable { onSelect(i) }
                                        .padding(horizontal = 15.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.Center
            ) {
                if (glyphs != null) {
                    Glyph(glyphs[i], Modifier.size(18.dp), if (sel) InkDark else Pal.muted)
                    Spacer(Modifier.width(6.dp))
                }
                Text(o, fontSize = 18.sp, fontWeight = if (sel) FontWeight.Bold else FontWeight.Medium, color = if (sel) InkDark else Pal.text, maxLines = 1)
            }
        }
    }
}

@Composable
private fun SettingRow(label: String, icon: @Composable () -> Unit, onClick: () -> Unit) {
    Row(
        Modifier.fillMaxWidth().clip(RoundedCornerShape(14.dp)).clickable(onClick = onClick).padding(horizontal = 4.dp, vertical = 14.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(Modifier.size(44.dp).clip(CircleShape).background(Pal.accentSoft), contentAlignment = Alignment.Center) { icon() }
        Spacer(Modifier.width(16.dp))
        Text(label, modifier = Modifier.weight(1f), fontSize = 24.sp, fontWeight = FontWeight.Medium, fontFamily = FontFamily.Serif, color = Pal.text)
        Text("\u203A", fontSize = 32.sp, color = Pal.muted)
    }
}

@Composable
private fun Divider1() {
    Box(Modifier.fillMaxWidth().height(1.dp).background(Pal.line))
}

// ---------------- Sub pages ----------------
@Composable
fun SettingsPageOverlay(page: String, onBack: () -> Unit) {
    BackHandler { onBack() }
    Box(
        Modifier
            .fillMaxSize()
            .background(Pal.bg)
            .pointerInput(Unit) { detectTapGestures { } }
    ) {
        when (page) {
            "about" -> AboutPage(onBack)
            "privacy" -> PrivacyPage(onBack)
            "rate" -> RatePage(onBack)
            "help" -> HelpPage(onBack)
            else -> ContactPage(onBack)
        }
    }
}

@Composable
private fun SubPage(title: String, onBack: () -> Unit, content: @Composable ColumnScope.() -> Unit) {
    Column(Modifier.fillMaxSize().statusBarsPadding()) {
        Row(Modifier.fillMaxWidth().padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
            Box(
                Modifier.size(46.dp).clip(CircleShape).background(Pal.accent).clickable(onClick = onBack),
                contentAlignment = Alignment.Center
            ) { Icon(Icons.AutoMirrored.Filled.ArrowBack, "Back", tint = InkDark) }
            Spacer(Modifier.width(14.dp))
            Text(title, fontSize = 34.sp, fontWeight = FontWeight.Bold, fontFamily = FontFamily.Serif, color = Pal.text)
        }
        Column(
            Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp)
                .navigationBarsPadding(),
            content = content
        )
    }
}

@Composable
private fun Para(text: String, size: androidx.compose.ui.unit.TextUnit = 20.sp, line: androidx.compose.ui.unit.TextUnit = 32.sp) {
    Text(
        text,
        fontSize = size,
        lineHeight = line,
        color = Pal.text.copy(alpha = 0.9f),
        modifier = Modifier.padding(bottom = 20.dp)
    )
}

@Composable
private fun AboutPage(onBack: () -> Unit) {
    SubPage("About Us", onBack) {
        Spacer(Modifier.height(8.dp))
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(Modifier.size(76.dp).clip(CircleShape).background(Pal.accent), contentAlignment = Alignment.Center) {
                Text(AppInfo.DEVELOPER_NAME.take(1), fontSize = 38.sp, fontWeight = FontWeight.Bold, fontFamily = FontFamily.Serif, color = InkDark)
            }
            Spacer(Modifier.width(18.dp))
            Column {
                Text(AppInfo.DEVELOPER_NAME, fontSize = 30.sp, fontWeight = FontWeight.Bold, fontFamily = FontFamily.Serif, color = Pal.text)
                Text(AppInfo.DEVELOPER_ROLE, fontSize = 19.sp, color = Pal.muted)
            }
        }
        Spacer(Modifier.height(26.dp))
        Para("Namaste! I am ${AppInfo.DEVELOPER_NAME}, a software developer who loves turning simple ideas into smooth, beautiful apps. I build mobile and web products with a focus on clean design, speed and the small details people notice.")
        Para("Sanatan Wallpaper started with a simple wish: devotional wallpapers that feel as calm and bright as the faith behind them. I wanted an app that is fast, uncluttered and easy enough for the whole family to enjoy.")
        Para("Every screen here is designed and written by me, from the feed that slowly learns what you like, to one-tap downloads and setting a wallpaper on your home or lock screen. Your saved wallpapers stay with you, even without internet.")
        Para("If you enjoy the app, please rate it and share it with your friends and family. Your support keeps me building. For suggestions, problems or just to say hello, open Contact Us in Settings. I read every message.")
        Para("Jai Shri Ram. Har Har Mahadev.")
        Spacer(Modifier.height(24.dp))
    }
}

@Composable
private fun PrivacyPage(onBack: () -> Unit) {
    SubPage("Privacy Policy", onBack) {
        Para("Your privacy matters to us. Sanatan Wallpaper is built to work with as little personal information as possible.", 28.sp, 42.sp)
        Para("What we store: your liked wallpapers, search history, the categories you like and your theme choice, so we can personalise your feed. All of this stays on your own device. We do not send it to any server.", 28.sp, 42.sp)
        Para("What we do not do: we do not ask for your name, phone number, email or location, there is no account or login, and we never sell or share your data with anyone.", 28.sp, 42.sp)
        Para("Internet use: the app only connects to the internet to load the wallpaper list and images.", 28.sp, 42.sp)
        Para("Downloads: when you tap Download, the image is saved in the Pictures folder of your phone.", 28.sp, 42.sp)
        Para("Your control: remove any search from Recent searches, or remove a wallpaper from Saved by tapping its heart. Uninstalling the app removes all data from your device.", 28.sp, 42.sp)
        Para("If this policy changes, the new version will appear here. For any question, open Settings and tap Contact Us.", 28.sp, 42.sp)
        Spacer(Modifier.height(16.dp))
    }
}

@Composable
private fun RatePage(onBack: () -> Unit) {
    val ctx = LocalContext.current
    var rating by remember { mutableIntStateOf(0) }
    val labels = listOf("", "Not good", "Could be better", "It's okay", "Really good", "Loved it!")
    SubPage("Rate Us", onBack) {
        Spacer(Modifier.height(40.dp))
        Column(Modifier.fillMaxWidth(), horizontalAlignment = Alignment.CenterHorizontally) {
            Text("Enjoying Sanatan Wallpaper?", fontSize = 26.sp, fontWeight = FontWeight.Bold, fontFamily = FontFamily.Serif, color = Pal.text, textAlign = TextAlign.Center)
            Spacer(Modifier.height(8.dp))
            Text("Tap a star to rate the app", fontSize = 18.sp, color = Pal.muted)
            Spacer(Modifier.height(28.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                for (i in 1..5) {
                    Icon(
                        Icons.Default.Star,
                        contentDescription = "$i star",
                        tint = if (i <= rating) Pal.accent else Pal.card2,
                        modifier = Modifier.size(52.dp).clip(CircleShape).clickable { rating = i }
                    )
                }
            }
            Spacer(Modifier.height(14.dp))
            Text(labels[rating], fontSize = 19.sp, fontWeight = FontWeight.SemiBold, color = Pal.text, modifier = Modifier.height(30.dp))
            Spacer(Modifier.height(28.dp))
            PrimaryButton(
                "Submit",
                Modifier.fillMaxWidth().alpha(if (rating > 0) 1f else 0.35f)
            ) {
                if (rating > 0) {
                    if (rating >= 4) {
                        safeLaunch(ctx, Intent(Intent.ACTION_VIEW, Uri.parse("market://details?id=" + ctx.packageName)))
                    } else {
                        Toast.makeText(ctx, "Thank you for your feedback!", Toast.LENGTH_SHORT).show()
                    }
                    onBack()
                }
            }
        }
    }
}

private val faqs = listOf(
    "How do I download a wallpaper?" to
        "Open any wallpaper by tapping it from the Home screen, from Search results or from the Saved tab. On the wallpaper page you will see a dark Download button with a small golden arrow on the right side, just below the image. Tap it once and the app starts saving the full quality picture to your phone. A small sheet slides up and shows the progress, and when the download is finished it tells you that the wallpaper is saved to your gallery. The file is named after its category, for example Hanuman Wallpaper 0.1, so it is easy to find later. You can also download many wallpapers together by choosing several of them from the Share sheet and using its Download option. Downloading needs an active internet connection, so if you are offline the app will politely ask you to reconnect first. Nothing is ever downloaded without your tap.",
    "How do I like a wallpaper?" to
        "Liking is how you keep a wallpaper for later. Tap the heart icon in the top right corner of any wallpaper. In the grid it appears on every picture when you use two or three wallpapers per row, and on the big wallpaper page it is always visible. The heart turns golden and the wallpaper is added to your Saved tab immediately. Behind the scenes the app also stores a private copy of the image on your phone, so it stays available even if the original link changes or your internet stops working. To remove a wallpaper from Saved, simply tap the same heart again and it disappears from the list. Liking also teaches the home feed what you enjoy, so categories you like more will appear earlier the next time you open the app. All of this stays on your device and is never uploaded anywhere.",
    "Do liked wallpapers work offline?" to
        "Yes, they do. Every wallpaper you like is copied to your phone storage in the background, which means the Saved tab keeps working even when you have no internet at all. When you are offline the bottom navigation bar hides itself, and the Home screen shows a friendly page with a Try Again button and a row of your saved wallpapers underneath. Tap any of them to open it in a clean white frame, swipe up to see more from your saved list, and use the three dot button to set it as your home screen, lock screen or both. If a wallpaper was liked a moment before you went offline, the copy may still be finishing, so give it a short time while connected. Wallpapers that you never liked need internet because they are loaded from the server each time.",
    "Why are no new wallpapers loading?" to
        "New wallpapers are fetched from the internet, so the first thing to check is your connection. Make sure Wi-Fi or mobile data is switched on, that airplane mode is off and that you have some data balance left. When the connection is missing the app shows a No internet connection page, and when the server cannot be reached it shows a Something went wrong page. In both cases tap Try Again after fixing the connection and the list refreshes. While you are waiting, the app keeps showing the wallpapers it already remembered from your last visit, so you are never left with a blank screen. If the problem continues, close the app completely and open it again, or wait a few minutes because the server may be busy. Your saved wallpapers always remain available, whatever the network does.",
    "How does the home feed choose wallpapers for me?" to
        "The Home feed is a mix of every category in the app, shuffled so that nothing feels repetitive. Behind the scenes Sanatan Wallpaper quietly notices which pictures you open, like and download, and gives a little extra importance to those categories and tags. As a result, if you often open Hanuman or Shiv wallpapers, you will see more of them near the top, while other categories still keep appearing so you can discover something new. Wallpapers that you have already saved move toward the bottom of the feed, so the top always feels fresh. This learning happens only on your phone, using a small list stored locally, and no account, name or personal detail is needed. If you want a completely different mix, you can use Search to jump straight into any category whenever you like.",
    "How does search work?" to
        "Open the Search tab from the bottom bar. At the top you will find a search box, and below it every category is shown as a block with a preview strip of four wallpapers. Tap a block to see all wallpapers of that category, or type a deity name, a festival or a tag into the box and press the search key on your keyboard. The search is forgiving, so small spelling mistakes still work, and typing mahadevv will still find Mahadev. Results appear in the same grid style that you selected in Settings. As new categories are added to the app, they automatically appear on the Search screen without any update from your side. When you tap into the empty search box, your recent searches are shown so you can repeat a favourite search with a single tap.",
    "How do I remove a search from history?" to
        "Your recent searches are private and fully under your control. Go to the Search tab and tap once inside the search box, without typing anything. A list titled Recent searches opens, showing the words you searched before. Next to every item there is a small cross; tap it and that single search disappears immediately. If you want to start clean, use the Clear all button at the top right of the same list and every saved search is removed together. Removing a search does not delete any wallpaper, it only forgets the words you typed. History is stored only on your phone and is never sent to a server, so clearing it also clears it for good. Searches shorter than two letters are never remembered, which keeps the list tidy.",
    "Where are my downloaded wallpapers?" to
        "Every wallpaper that you download is stored on your phone like any other photo, so you do not need a special app to find it. Open your Gallery or Photos app and look for the album named Sanatan Wallpaper, which lives inside the Pictures folder. You can also find the same pictures through a file manager by opening Internal storage, then Pictures. The files are named after their category, such as Hanuman Wallpaper 0.1, followed by the next number, so downloads never overwrite each other. From the gallery you can share them, edit them, move them to another folder or delete them just like normal photos. Please remember that deleting a download from the gallery does not remove it from the Saved tab, because saved wallpapers are kept in a separate private place inside the app.",
    "How do I set a downloaded wallpaper on my phone?" to
        "There are two easy ways. The quickest is inside the app: open any wallpaper, tap the three dot button under the image, and choose Set as home screen, Set as lock screen or Set as both. The app applies it immediately and shows a confirmation message. The second way is from your gallery. Open the downloaded picture in the Gallery or Photos app, tap the three dot menu or the More option, and choose Set as wallpaper. Your phone then lets you pick the home screen, the lock screen or both, and often lets you move and zoom the picture first. For the best result, choose wallpapers that suit your screen shape. If setting fails, wait a moment and try again, or use the gallery method.",
    "How can I report a problem or request a wallpaper?" to
        "We love hearing from you, and every message is read personally by the developer. Open the Settings tab, tap Contact Us and then choose Email us. Your email app opens with the address and subject already filled in, so you only need to write your message. To help us fix a problem quickly, please mention your phone model, your Android version and a short description of what happened, and attach a screenshot if you can. If you want a new wallpaper or a new deity category, write the name and, if possible, share an example or a link. We cannot reply to every request on the same day, but your suggestions genuinely shape the next update. You can also use the Rate Us option to leave a review or a star rating whenever you enjoy the app."
)

@Composable
private fun HelpPage(onBack: () -> Unit) {
    SubPage("Help", onBack) {
        faqs.forEachIndexed { index, (q, a) ->
            var open by remember { mutableStateOf(false) }
            Column(
                Modifier
                    .fillMaxWidth()
                    .padding(bottom = 12.dp)
                    .clip(RoundedCornerShape(20.dp))
                    .background(if (open) Pal.accentSoft else Pal.card)
                    .border(1.dp, if (open) Pal.accentLine else Pal.line, RoundedCornerShape(20.dp))
                    .clickable { open = !open }
                    .padding(horizontal = 18.dp, vertical = 16.dp)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text("${index + 1}.", color = Pal.muted, fontWeight = FontWeight.Bold, fontSize = 18.sp)
                    Spacer(Modifier.width(10.dp))
                    Text(q, modifier = Modifier.weight(1f), color = Pal.text, fontWeight = FontWeight.SemiBold, fontSize = 19.sp, lineHeight = 26.sp)
                    Text(if (open) "\u2212" else "+", color = Pal.text, fontSize = 28.sp)
                }
                AnimatedVisibility(visible = open) {
                    Text(a, color = Pal.text.copy(alpha = 0.88f), fontSize = 18.sp, lineHeight = 28.sp, modifier = Modifier.padding(top = 12.dp))
                }
            }
        }
        Spacer(Modifier.height(16.dp))
    }
}

@Composable
private fun ContactPage(onBack: () -> Unit) {
    val ctx = LocalContext.current
    SubPage("Contact Us", onBack) {
        Para("Have a question, a suggestion or a wallpaper request? We would love to hear from you.")
        Column(Modifier.fillMaxWidth()) {
            SettingRow("Email us", { Icon(Icons.Outlined.Email, null, tint = Pal.text, modifier = Modifier.size(25.dp)) }) {
                safeLaunch(
                    ctx,
                    Intent(Intent.ACTION_SENDTO, Uri.parse("mailto:" + AppInfo.CONTACT_EMAIL))
                        .putExtra(Intent.EXTRA_SUBJECT, "Sanatan Wallpaper")
                )
            }
        }
        Spacer(Modifier.height(14.dp))
        Text(AppInfo.CONTACT_EMAIL, color = Pal.muted, fontSize = 16.sp, modifier = Modifier.padding(horizontal = 6.dp))
        Spacer(Modifier.height(16.dp))
    }
}
