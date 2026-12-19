package com.wealthacademy.app.ui
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import com.wealthacademy.app.data.Course
import com.wealthacademy.app.data.Repo
import kotlinx.coroutines.launch
import kotlin.math.pow

fun tabIcon(r: String): ImageVector = when (r) {
    "home" -> Icons.Default.Home; "courses" -> Icons.Default.School; "sim" -> Icons.Default.ShowChart
    "calc" -> Icons.Default.Calculate; else -> Icons.Default.SmartToy
}

@Composable fun Page(title: String, content: @Composable ColumnScope.() -> Unit) =
    Column(Modifier.fillMaxSize().padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Text(title, style = MaterialTheme.typography.headlineSmall); content()
    }

@Composable fun LoginScreen(onDone: () -> Unit) {
    var email by remember { mutableStateOf("") }; var pass by remember { mutableStateOf("") }
    var msg by remember { mutableStateOf("") }; val scope = rememberCoroutineScope()
    Page("أكاديمية الثروة") {
        OutlinedTextField(email, { email = it }, label = { Text("البريد الإلكتروني") }, modifier = Modifier.fillMaxWidth())
        OutlinedTextField(pass, { pass = it }, label = { Text("كلمة المرور" ) }, visualTransformation = PasswordVisualTransformation(), modifier = Modifier.fillMaxWidth())
        Button({ scope.launch { runCatching { Repo.signIn(email, pass) }.onSuccess { onDone() }.onFailure { msg = "فشل تسجيل الدخول" } } }, Modifier.fillMaxWidth()) { Text("دخول") }
        OutlinedButton({ scope.launch { runCatching { Repo.signUp(email, pass) }.onSuccess { msg = "تم إنشاء الحساب، تحقق من بريدك" }.onFailure { msg = "تعذر إنشاء الحساب" } } }, Modifier.fillMaxWidth()) { Text("حساب جديد") }
        TextButton({ scope.launch { runCatching { Repo.resetPassword(email) }.onSuccess { msg = "أُرسل رابط الاستعادة" } } }) { Text("نسيت كلمة المرور؟") }
        if (msg.isNotEmpty()) Text(msg)
    }
}

@Composable fun HomeScreen() = Page("مرحباً بك 👋") {
    Card(Modifier.fillMaxWidth()) { Column(Modifier.padding(16.dp)) {
        Text("مستواك: مبتدئ"); LinearProgressIndicator(progress = { 0f }, Modifier.fillMaxWidth().padding(vertical = 8.dp))
        Text("الدروس المكتملة: 0 • النقاط: 0")
    } }
    Text("ابدأ من تبويب الدورات. المحتوى تعليمي وليس توصية استثمارية.")
}

@Composable fun CoursesScreen() {
    var list by remember { mutableStateOf<List<Course>>(emptyList()) }; var err by remember { mutableStateOf<String?>(null) }
    LaunchedEffect(Unit) { runCatching { Repo.courses() }.onSuccess { list = it }.onFailure { err = "تعذر تحميل الدورات" } }
    Page("الدورات") {
        err?.let { Text(it) }
        LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            items(list) { c -> Card(Modifier.fillMaxWidth()) { Column(Modifier.padding(16.dp)) {
                Text(c.title, style = MaterialTheme.typography.titleMedium)
                Text("المستوى ${c.level}"); c.description?.let { Text(it) } } } }
        }
    }
}

@Composable fun SimulatorScreen() {
    var cash by remember { mutableStateOf(10_000.0) }
    Page("المحاكاة الاستثمارية") {
        Text("الرصيد الافتراضي: ${"%,.2f".format(cash)} $")
        Text("بيانات تعليمية تجريبية، وليست أسعار سوق حقيقية. النتائج الافتراضية لا تضمن أرباحاً حقيقية.")
        Button({ cash = 10_000.0 }) { Text("إعادة المحاكاة من البداية") }
        Text("التالي: ربط جدول market_data وتنفيذ الشراء/البيع عبر دالة على الخادم (انظر README).")
    }
}

@Composable fun CalculatorsScreen() {
    var p by remember { mutableStateOf("10000") }; var m by remember { mutableStateOf("500") }
    var r by remember { mutableStateOf("7") }; var y by remember { mutableStateOf("10") }
    val P = p.toDoubleOrNull() ?: 0.0; val M = m.toDoubleOrNull() ?: 0.0
    val rm = (r.toDoubleOrNull() ?: 0.0) / 100 / 12; val n = (y.toIntOrNull() ?: 0) * 12
    val fv = if (rm == 0.0) P + M * n else P * (1 + rm).pow(n) + M * (((1 + rm).pow(n) - 1) / rm)
    val invested = P + M * n
    Page("حاسبة الفائدة المركبة") {
        listOf(Triple("المبلغ الابتدائي", p) { v: String -> p = v }, Triple("الإيداع الشهري", m) { v: String -> m = v },
            Triple("العائد السنوي المفترض %", r) { v: String -> r = v }, Triple("المدة بالسنوات", y) { v: String -> y = v })
            .forEach { (l, v, set) -> OutlinedTextField(v, set, label = { Text(l) }, modifier = Modifier.fillMaxWidth()) }
        Text("القيمة النهائية: ${"%,.2f".format(fv)}"); Text("إجمالي المودَع: ${"%,.2f".format(invested)}")
        Text("الأرباح: ${"%,.2f".format(fv - invested)}")
        Text("الافتراضات: عائد ثابت، رسملة شهرية، دون ضرائب أو رسوم أو تضخم. العائد الحقيقي غير مضمون.")
    }
}

@Composable fun AiTutorScreen() = Page("المعلم الذكي") {
    Text("هذه الشاشة جاهزة للربط بدالة Supabase Edge Function تستدعي نموذج الذكاء الاصطناعي من الخادم، حتى لا يظهر مفتاح الـAPI في التطبيق.")
    Text("المعلم يشرح ويعلّم فقط، ولا يقدم توصيات استثمارية أو وعوداً بالأرباح.")
}
