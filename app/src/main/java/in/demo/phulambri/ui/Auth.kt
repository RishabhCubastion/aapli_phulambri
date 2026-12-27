package `in`.demo.phulambri.ui

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountBalance
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import `in`.demo.phulambri.R
import `in`.demo.phulambri.data.Access
import `in`.demo.phulambri.data.Identity
import kotlinx.coroutines.delay

@Composable fun Splash(nav: Nav) {
    LaunchedEffect(Unit) { delay(2200); nav.reset("signin") }
    Column(Modifier.fillMaxSize().background(Brush.verticalGradient(listOf(Navy, Color(0xFF155A52)))).statusBarsPadding(),
        horizontalAlignment = Alignment.CenterHorizontally) {
        Spacer(Modifier.height(32.dp))
        Box(Modifier.size(72.dp).clip(CircleShape).background(Color.White), Alignment.Center) {
            Icon(Icons.Filled.AccountBalance, t("बोधचिन्हाची जागा", "Emblem placeholder"), tint = Navy, modifier = Modifier.size(40.dp))
        }
        Spacer(Modifier.height(16.dp))
        Text(t("आपली फुलंब्री", "Aapli Phulambri"), color = Color.White, style = MaterialTheme.typography.headlineLarge, fontWeight = FontWeight.Bold)
        Text(t("फुलंब्री नगर पंचायत", "Phulambri Nagar Panchayat"), color = Color(0xFF8FE0BC), style = MaterialTheme.typography.titleMedium)
        Text("DEMO • SAMPLE DATA", color = Color(0xFFFFD88A), modifier = Modifier.padding(8.dp))
        CircularProgressIndicator(color = Color.White, modifier = Modifier.size(24.dp))
        Image(painterResource(R.drawable.president_half), t("नगराध्यक्ष श्री. राजेंद्र ठोंबरे", "Nagaradhyaksh Shri Rajendra Thombre"),
            Modifier.weight(1f).fillMaxWidth().padding(top = 16.dp), contentScale = ContentScale.Fit, alignment = Alignment.BottomCenter)
        Text(t("श्री. राजेंद्र ठोंबरे • नगराध्यक्ष", "Shri Rajendra Thombre • Nagaradhyaksh"),
            Modifier.fillMaxWidth().background(Navy).padding(16.dp), color = Color.White, fontWeight = FontWeight.Bold)
    }
}

@Composable fun SignIn(nav: Nav) = Screen(nav, t("डेमो प्रवेश", "Demo sign-in")) {
    PresidentHero(t("आपली फुलंब्री मध्ये स्वागत", "Welcome to Aapli Phulambri"))
    Text(t("प्रवेश सिम्युलेटेड आहे. पासवर्ड किंवा खरी ओळख तपासली जात नाही. खऱ्या प्रणालीत भूमिका अधिकृत प्रशासकच देईल.",
        "Authentication is simulated. No password or identity is checked. In production, only an authorised municipal admin assigns roles."), color = Muted)
    Identity.values().forEach { id ->
        AppCard(onClick = { nav.vm.signIn(id); nav.reset(Access.home(nav.vm.workspace)) }) {
            Text(id.title.s(), fontWeight = FontWeight.Bold, style = MaterialTheme.typography.titleMedium)
            Text(when {
                id.canSwitch -> t("प्रशासन + रहिवासी (दोन्ही)", "Admin + Resident workspaces")
                id.admin -> t("फक्त प्रशासन", "Admin workspace only")
                else -> t("फक्त रहिवासी सेवा", "Resident workspace only")
            }, color = Muted)
        }
    }
}
