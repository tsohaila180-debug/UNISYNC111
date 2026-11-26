package com.example.localization

import java.util.Locale

data class AppLanguage(
    val code: String,
    val nativeName: String,
    val englishName: String,
    val isRtl: Boolean = false
)

object SupportedLanguages {
    val all: List<AppLanguage> = listOf(
        AppLanguage("en", "English", "English", isRtl = false),
        AppLanguage("ar", "العربية", "Arabic", isRtl = true),
        AppLanguage("fr", "Français", "French", isRtl = false),
        AppLanguage("es", "Español", "Spanish", isRtl = false),
        AppLanguage("de", "Deutsch", "German", isRtl = false),
        AppLanguage("tr", "Türkçe", "Turkish", isRtl = false),
        AppLanguage("ur", "اردو", "Urdu", isRtl = true),
        AppLanguage("fa", "فارسی", "Persian", isRtl = true),
        AppLanguage("zh", "中文", "Chinese", isRtl = false),
        AppLanguage("ja", "日本語", "Japanese", isRtl = false),
        AppLanguage("ko", "한국어", "Korean", isRtl = false),
        AppLanguage("pt", "Português", "Portuguese", isRtl = false),
        AppLanguage("it", "Italiano", "Italian", isRtl = false),
        AppLanguage("ru", "Русский", "Russian", isRtl = false),
        AppLanguage("hi", "हिन्दी", "Hindi", isRtl = false),
        AppLanguage("id", "Bahasa Indonesia", "Indonesian", isRtl = false),
        AppLanguage("ms", "Bahasa Melayu", "Malay", isRtl = false),
        AppLanguage("nl", "Nederlands", "Dutch", isRtl = false),
        AppLanguage("pl", "Polski", "Polish", isRtl = false),
        AppLanguage("sv", "Svenska", "Swedish", isRtl = false)
    )

    fun resolve(code: String?): AppLanguage {
        val normalized = code?.trim()?.lowercase(Locale.ROOT)
        return all.firstOrNull { it.code == normalized } ?: all.first()
    }
}

data class AppStrings(
    val appName: String,
    val tagline: String,
    val support: String,
    val language: String,
    val accountAndSettings: String,
    val studentMode: String,
    val instructorMode: String,
    val selectRole: String,
    val signInEntra: String,
    val continueWorkspace: String,
    val entraSubtitle: String,
    val navRoadmap: String,
    val navGpa: String,
    val navStudyHub: String,
    val navSchedule: String,
    val roadmapTitle: String,
    val zoomLabel: String,
    val resetZoom: String,
    val completed: String,
    val inProgress: String,
    val planned: String,
    val remaining: String,
    val catUniversityCore: String,
    val catFacultyReq: String,
    val catMajorCore: String,
    val catElective: String,
    val creditsUnit: String,
    val prerequisites: String,
    val none: String,
    val gpaTitle: String,
    val sisScaleNote: String,
    val semesterGpa: String,
    val cumulativeGpa: String,
    val addCourse: String,
    val syncFromRoadmap: String,
    val priorCredits: String,
    val priorGpa: String,
    val courseName: String,
    val gradeLabel: String,
    val studyHubTitle: String,
    val bookOnlyAiTitle: String,
    val bookOnlyBadge: String,
    val selectBookLabel: String,
    val addBookNotes: String,
    val askBookPlaceholder: String,
    val send: String,
    val pomodoroTitle: String,
    val focusPhase: String,
    val shortBreakPhase: String,
    val longBreakPhase: String,
    val start: String,
    val pause: String,
    val reset: String,
    val sessionsCompleted: String,
    val scheduleTitle: String,
    val addDeadline: String,
    val deadlineTitleHint: String,
    val dueDateHint: String,
    val instructorToolsTitle: String,
    val instructorToolsDesc: String,
    val darkMode: String,
    val signOut: String,
    val connected: String,
    val guestMode: String,
    val supportBody: String,
    val close: String,
    val save: String,
    val delete: String,
    val backToEntry: String,
    val chooseLanguageTitle: String,
    val bookTitleHint: String,
    val bookContentHint: String
)

object LocalizationProvider {
    private val en = AppStrings(
        appName = "UniSync",
        tagline = "Unified Academic Roadmap, SIS GPA & Book-Only AI Study Companion",
        support = "Support",
        language = "Language",
        accountAndSettings = "Account & Settings",
        studentMode = "Student",
        instructorMode = "Instructor",
        selectRole = "Select Workspace Role",
        signInEntra = "Sign in with Microsoft Entra ID",
        continueWorkspace = "Enter Workspace",
        entraSubtitle = "Configured with Client ID 8326f723-eb8a-4288-b346-9614eb8608c3",
        navRoadmap = "Roadmap",
        navGpa = "GPA",
        navStudyHub = "Study Hub",
        navSchedule = "Schedule",
        roadmapTitle = "Visual Study Roadmap",
        zoomLabel = "Zoom",
        resetZoom = "Reset 100%",
        completed = "Completed",
        inProgress = "In Progress",
        planned = "Planned",
        remaining = "Remaining",
        catUniversityCore = "University Core",
        catFacultyReq = "Faculty Req",
        catMajorCore = "Major Core",
        catElective = "Electives",
        creditsUnit = "Cr",
        prerequisites = "Prerequisites",
        none = "None",
        gpaTitle = "SIS GPA Calculator",
        sisScaleNote = "SIS 4.0 Scale (A to F • Top grade A = 4.0 • No A+)",
        semesterGpa = "Semester GPA",
        cumulativeGpa = "Cumulative GPA",
        addCourse = "Add Course",
        syncFromRoadmap = "Sync Roadmap",
        priorCredits = "Prior Credits",
        priorGpa = "Prior GPA",
        courseName = "Course Name",
        gradeLabel = "Grade",
        studyHubTitle = "Study Hub",
        bookOnlyAiTitle = "Book-Only AI Study Assistant",
        bookOnlyBadge = "Strictly Grounded in Selected Book",
        selectBookLabel = "Active Book Material",
        addBookNotes = "Add Book / Notes",
        askBookPlaceholder = "Ask a question from this book...",
        send = "Ask",
        pomodoroTitle = "Pomodoro Focus Timer",
        focusPhase = "Focus",
        shortBreakPhase = "Short Break",
        longBreakPhase = "Long Break",
        start = "Start",
        pause = "Pause",
        reset = "Reset",
        sessionsCompleted = "Sessions",
        scheduleTitle = "Deadlines & Calendar",
        addDeadline = "Add Deadline",
        deadlineTitleHint = "Title (e.g., Midterm Exam)",
        dueDateHint = "Due (e.g., Dec 04 • 10:00 AM)",
        instructorToolsTitle = "Instructor Course Studio",
        instructorToolsDesc = "Publish syllabus notes, office hours, and guide course progression.",
        darkMode = "Dark Theme",
        signOut = "Sign Out",
        connected = "Microsoft Entra Connected",
        guestMode = "Preview Workspace",
        supportBody = "UniSync combines your interactive 0%–200% study roadmap, SIS A-to-F GPA calculator (A = 4.0, no A+), Pomodoro focus timer, and a Book-Only AI Study Assistant powered by Gemini that refuses to invent answers outside your provided textbook.",
        close = "Close",
        save = "Save",
        delete = "Delete",
        backToEntry = "Welcome Screen",
        chooseLanguageTitle = "Select Language (20)",
        bookTitleHint = "Book / Chapter Title",
        bookContentHint = "Paste textbook excerpt or lecture notes..."
    )

    private val ar = AppStrings(
        appName = "UniSync",
        tagline = "رفيقك الأكاديمي المتكامل للخريطة الدراسية والمعدل والمساعد الذكي من الكتاب فقط",
        support = "الدعم",
        language = "اللغة",
        accountAndSettings = "الحساب والإعدادات",
        studentMode = "طالب",
        instructorMode = "محاضر",
        selectRole = "اختر وضع الحساب",
        signInEntra = "تسجيل الدخول عبر Microsoft Entra ID",
        continueWorkspace = "الدخول إلى مساحة العمل",
        entraSubtitle = "معرّف العميل: 8326f723-eb8a-4288-b346-9614eb8608c3",
        navRoadmap = "الخريطة",
        navGpa = "المعدل",
        navStudyHub = "مركز الدراسة",
        navSchedule = "المواعيد",
        roadmapTitle = "الخريطة الدراسية التفاعلية",
        zoomLabel = "التكبير",
        resetZoom = "إعادة 100%",
        completed = "مكتمل",
        inProgress = "قيد الدراسة",
        planned = "مخطط له",
        remaining = "متبقي",
        catUniversityCore = "متطلب جامعة",
        catFacultyReq = "متطلب كلية",
        catMajorCore = "تخصص إجباري",
        catElective = "مواد اختيارية",
        creditsUnit = "ساعة",
        prerequisites = "المتطلب السابق",
        none = "لا يوجد",
        gpaTitle = "حاسبة المعدل (نظام SIS)",
        sisScaleNote = "سلم SIS من A إلى F (أعلى درجة A = 4.0 • بدون A+)",
        semesterGpa = "المعدل الفصلي",
        cumulativeGpa = "المعدل التراكمي",
        addCourse = "إضافة مادة",
        syncFromRoadmap = "مزامنة الخريطة",
        priorCredits = "الساعات السابقة",
        priorGpa = "المعدل السابق",
        courseName = "اسم المادة",
        gradeLabel = "التقدير",
        studyHubTitle = "مركز الدراسة",
        bookOnlyAiTitle = "المساعد الذكي (من الكتاب فقط)",
        bookOnlyBadge = "مقيّد بنص الكتاب المحدد فقط",
        selectBookLabel = "الكتاب / المرجع النشط",
        addBookNotes = "إضافة نص كتاب",
        askBookPlaceholder = "اسأل سؤالاً من محتوى هذا الكتاب...",
        send = "إرسال",
        pomodoroTitle = "مؤقت بومودورو للتركيز",
        focusPhase = "تركيز",
        shortBreakPhase = "استراحة قصيرة",
        longBreakPhase = "استراحة طويلة",
        start = "بدء",
        pause = "إيقاف",
        reset = "إعادة",
        sessionsCompleted = "الجلسات",
        scheduleTitle = "المواعيد والاختبارات",
        addDeadline = "إضافة موعد",
        deadlineTitleHint = "العنوان (مثل: اختبار منتصف الفصل)",
        dueDateHint = "التاريخ (مثل: 4 ديسمبر • 10:00 ص)",
        instructorToolsTitle = "لوحة المحاضر الأكاديمية",
        instructorToolsDesc = "نشر ملاحظات المنهج وساعات المكتب ومتابعة خطط المقررات.",
        darkMode = "الوضع الداكن",
        signOut = "تسجيل الخروج",
        connected = "متصل بحساب Microsoft Entra",
        guestMode = "وضع المعاينة",
        supportBody = "يجمع UniSync بين الخريطة الدراسية بتكبير 0%–200%، وحاسبة معدل SIS من A إلى F (بدون A+)، ومؤقت بومودورو، ومساعد دراسة ذكي يلتزم حصرياً بنص الكتاب المرفق دون اختلاق معلومات خارجية.",
        close = "إغلاق",
        save = "حفظ",
        delete = "حذف",
        backToEntry = "شاشة الترحيب",
        chooseLanguageTitle = "اختر اللغة (20 لغة)",
        bookTitleHint = "عنوان الكتاب أو الفصل",
        bookContentHint = "الصق نص الكتاب أو المحاضرة هنا..."
    )

    private val fr = en.copy(
        tagline = "Feuille de route académique, GPA SIS et assistant d'étude IA basé sur le livre",
        support = "Support", language = "Langue", accountAndSettings = "Compte & Paramètres",
        studentMode = "Étudiant", instructorMode = "Enseignant", selectRole = "Choisir le rôle",
        signInEntra = "Connexion Microsoft Entra ID", continueWorkspace = "Ouvrir l'espace",
        navRoadmap = "Parcours", navGpa = "GPA", navStudyHub = "Étude", navSchedule = "Agenda",
        roadmapTitle = "Feuille de route visuelle", gpaTitle = "Calculateur GPA SIS",
        studyHubTitle = "Centre d'étude", bookOnlyAiTitle = "Assistant IA (Livre uniquement)",
        scheduleTitle = "Échéances & Calendrier", darkMode = "Mode sombre", close = "Fermer", save = "Enregistrer"
    )

    private val es = en.copy(
        tagline = "Mapa de estudios visual, GPA SIS y asistente de estudio IA solo del libro",
        support = "Soporte", language = "Idioma", accountAndSettings = "Cuenta y Ajustes",
        studentMode = "Estudiante", instructorMode = "Instructor", selectRole = "Seleccionar rol",
        signInEntra = "Iniciar con Microsoft Entra ID", continueWorkspace = "Entrar al espacio",
        navRoadmap = "Mapa", navGpa = "GPA", navStudyHub = "Estudio", navSchedule = "Agenda",
        roadmapTitle = "Mapa visual de estudios", gpaTitle = "Calculadora GPA SIS",
        studyHubTitle = "Centro de estudio", bookOnlyAiTitle = "Asistente IA (Solo libro)",
        scheduleTitle = "Fechas límite", darkMode = "Modo oscuro", close = "Cerrar", save = "Guardar"
    )

    private val de = en.copy(
        tagline = "Visueller Studienplan, SIS-GPA-Rechner & Buch-basierter KI-Lernassistent",
        support = "Hilfe", language = "Sprache", accountAndSettings = "Konto & Einstellungen",
        studentMode = "Studierende", instructorMode = "Dozent", selectRole = "Rolle wählen",
        signInEntra = "Mit Microsoft Entra ID anmelden", continueWorkspace = "Arbeitsbereich öffnen",
        navRoadmap = "Studienplan", navGpa = "GPA", navStudyHub = "Lernzentrum", navSchedule = "Termine",
        roadmapTitle = "Visueller Studienplan", gpaTitle = "SIS GPA-Rechner",
        studyHubTitle = "Lernzentrum", bookOnlyAiTitle = "Nur-Buch KI-Assistent",
        scheduleTitle = "Fristen & Kalender", darkMode = "Dunkelmodus", close = "Schließen", save = "Speichern"
    )

    private val tr = en.copy(
        tagline = "Görsel Ders Haritası, SIS GNO Hesaplayıcı ve Yalnızca Kitap Odaklı Yapay Zeka Asistanı",
        support = "Destek", language = "Dil", accountAndSettings = "Hesap ve Ayarlar",
        studentMode = "Öğrenci", instructorMode = "Eğitmen", selectRole = "Rol Seçin",
        signInEntra = "Microsoft Entra ID ile Giriş", continueWorkspace = "Çalışma Alanına Gir",
        navRoadmap = "Harita", navGpa = "GNO", navStudyHub = "Çalışma", navSchedule = "Takvim",
        roadmapTitle = "Görsel Ders Haritası", gpaTitle = "SIS GNO Hesaplayıcı",
        studyHubTitle = "Çalışma Merkezi", bookOnlyAiTitle = "Kitaba Dayalı YZ Asistanı",
        scheduleTitle = "Teslim Tarihleri", darkMode = "Karanlık Tema", close = "Kapat", save = "Kaydet"
    )

    private val ur = ar.copy(
        support = "مدد", language = "زبان", accountAndSettings = "اکاؤنٹ اور ترتیبات",
        studentMode = "طالب علم", instructorMode = "استاد", selectRole = "کردار منتخب کریں",
        signInEntra = "Microsoft Entra ID سے سائن ان کریں", continueWorkspace = "ورک اسپیس کھولیں",
        navRoadmap = "روڈ میپ", navGpa = "جی پی اے", navStudyHub = "اسٹڈی ہب", navSchedule = "شیڈول",
        roadmapTitle = "بصری تعلیمی روڈ میپ", gpaTitle = "SIS جی پی اے کیلکولیٹر",
        studyHubTitle = "اسٹڈی ہب", bookOnlyAiTitle = "صرف کتاب AI مطالعہ معاون",
        scheduleTitle = "آخری تاریخیں اور کیلنڈر", darkMode = "ڈارک تھیم", close = "بند کریں", save = "محفوظ کریں"
    )

    private val fa = ar.copy(
        support = "پشتیبانی", language = "زبان", accountAndSettings = "حساب و تنظیمات",
        studentMode = "دانشجو", instructorMode = "استاد", selectRole = "انتخاب نقش",
        signInEntra = "ورود با Microsoft Entra ID", continueWorkspace = "ورود به فضای کاری",
        navRoadmap = "نقشه راه", navGpa = "معدل", navStudyHub = "مرکز مطالعه", navSchedule = "برنامه",
        roadmapTitle = "نقشه راه تحصیلی", gpaTitle = "محاسبه معدل SIS",
        studyHubTitle = "مرکز مطالعه", bookOnlyAiTitle = "دستیار هوش مصنوعی (فقط کتاب)",
        scheduleTitle = "مهلت‌ها و تقویم", darkMode = "تم تاریک", close = "بستن", save = "ذخیره"
    )

    private val zh = en.copy(
        support = "支持", language = "语言", accountAndSettings = "账户与设置",
        studentMode = "学生", instructorMode = "教师", selectRole = "选择角色",
        signInEntra = "使用 Microsoft Entra ID 登录", continueWorkspace = "进入工作区",
        navRoadmap = "路线图", navGpa = "绩点", navStudyHub = "学习中心", navSchedule = "日程",
        roadmapTitle = "可视化学习路线图", gpaTitle = "SIS GPA 计算器",
        studyHubTitle = "学习中心", bookOnlyAiTitle = "仅限教材 AI 助教",
        scheduleTitle = "截止日期与日历", darkMode = "深色模式", close = "关闭", save = "保存"
    )

    private val ja = en.copy(
        support = "サポート", language = "言語", accountAndSettings = "アカウントと設定",
        studentMode = "学生", instructorMode = "教員", selectRole = "役割を選択",
        signInEntra = "Microsoft Entra ID でサインイン", continueWorkspace = "ワークスペースへ",
        navRoadmap = "ロードマップ", navGpa = "GPA", navStudyHub = "学習ハブ", navSchedule = "予定",
        roadmapTitle = "履修ロードマップ", gpaTitle = "SIS GPA 計算機",
        studyHubTitle = "学習ハブ", bookOnlyAiTitle = "教科書限定 AI アシスタント",
        scheduleTitle = "締切とカレンダー", darkMode = "ダークテーマ", close = "閉じる", save = "保存"
    )

    private val ko = en.copy(
        support = "지원", language = "언어", accountAndSettings = "계정 및 설정",
        studentMode = "학생", instructorMode = "교수자", selectRole = "역할 선택",
        signInEntra = "Microsoft Entra ID 로그인", continueWorkspace = "워크스페이스 열기",
        navRoadmap = "로드맵", navGpa = "학점", navStudyHub = "학습 허브", navSchedule = "일정",
        roadmapTitle = "시각적 학업 로드맵", gpaTitle = "SIS GPA 계산기",
        studyHubTitle = "학습 허브", bookOnlyAiTitle = "교재 기반 AI 학습 도우미",
        scheduleTitle = "마감일 및 캘린더", darkMode = "다크 모드", close = "닫기", save = "저장"
    )

    private val pt = en.copy(
        support = "Suporte", language = "Idioma", accountAndSettings = "Conta e Configurações",
        studentMode = "Estudante", instructorMode = "Instrutor", selectRole = "Selecionar função",
        signInEntra = "Entrar com Microsoft Entra ID", continueWorkspace = "Entrar no espaço",
        navRoadmap = "Roteiro", navGpa = "GPA", navStudyHub = "Estudos", navSchedule = "Agenda",
        roadmapTitle = "Roteiro Visual de Estudos", gpaTitle = "Calculadora GPA SIS",
        studyHubTitle = "Centro de Estudos", bookOnlyAiTitle = "Assistente IA (Somente Livro)",
        scheduleTitle = "Prazos e Calendário", darkMode = "Modo Escuro", close = "Fechar", save = "Salvar"
    )

    private val it = en.copy(
        support = "Supporto", language = "Lingua", accountAndSettings = "Account e Impostazioni",
        studentMode = "Studente", instructorMode = "Docente", selectRole = "Seleziona ruolo",
        signInEntra = "Accedi con Microsoft Entra ID", continueWorkspace = "Apri spazio di lavoro",
        navRoadmap = "Percorso", navGpa = "GPA", navStudyHub = "Studio", navSchedule = "Scadenze",
        roadmapTitle = "Mappa di Studio Visiva", gpaTitle = "Calcolatore GPA SIS",
        studyHubTitle = "Centro Studio", bookOnlyAiTitle = "Assistente IA (Solo Libro)",
        scheduleTitle = "Scadenze e Calendario", darkMode = "Tema scuro", close = "Chiudi", save = "Salva"
    )

    private val ru = en.copy(
        support = "Поддержка", language = "Язык", accountAndSettings = "Аккаунт и настройки",
        studentMode = "Студент", instructorMode = "Преподаватель", selectRole = "Выбор роли",
        signInEntra = "Войти через Microsoft Entra ID", continueWorkspace = "Открыть пространство",
        navRoadmap = "План", navGpa = "GPA", navStudyHub = "Обучение", navSchedule = "Сроки",
        roadmapTitle = "Учебная карта", gpaTitle = "Калькулятор GPA SIS",
        studyHubTitle = "Учебный центр", bookOnlyAiTitle = "ИИ-ассистент (только по книге)",
        scheduleTitle = "Дедлайны и календарь", darkMode = "Тёмная тема", close = "Закрыть", save = "Сохранить"
    )

    private val hi = en.copy(
        support = "सहायता", language = "भाषा", accountAndSettings = "खाता और सेटिंग्स",
        studentMode = "छात्र", instructorMode = "प्रशिक्षक", selectRole = "भूमिका चुनें",
        signInEntra = "Microsoft Entra ID से साइन इन करें", continueWorkspace = "कार्यक्षेत्र खोलें",
        navRoadmap = "रोडमैप", navGpa = "GPA", navStudyHub = "अध्ययन हब", navSchedule = "समय-सारणी",
        roadmapTitle = "विज़ुअल स्टडी रोडमैप", gpaTitle = "SIS GPA कैलकुलेटर",
        studyHubTitle = "अध्ययन हब", bookOnlyAiTitle = "केवल-पुस्तक AI अध्ययन सहायक",
        scheduleTitle = "समय-सीमा और कैलेंडर", darkMode = "डार्क थीम", close = "बंद करें", save = "सहेजें"
    )

    private val id = en.copy(
        support = "Dukungan", language = "Bahasa", accountAndSettings = "Akun & Pengaturan",
        studentMode = "Mahasiswa", instructorMode = "Dosen", selectRole = "Pilih Peran",
        signInEntra = "Masuk dengan Microsoft Entra ID", continueWorkspace = "Buka Ruang Kerja",
        navRoadmap = "Peta Studi", navGpa = "IPK", navStudyHub = "Pusat Belajar", navSchedule = "Jadwal",
        roadmapTitle = "Peta Studi Visual", gpaTitle = "Kalkulator IPK SIS",
        studyHubTitle = "Pusat Belajar", bookOnlyAiTitle = "Asisten AI Khusus Buku",
        scheduleTitle = "Tenggat & Kalender", darkMode = "Mode Gelap", close = "Tutup", save = "Simpan"
    )

    private val ms = en.copy(
        support = "Sokongan", language = "Bahasa", accountAndSettings = "Akaun & Tetapan",
        studentMode = "Pelajar", instructorMode = "Pengajar", selectRole = "Pilih Peranan",
        signInEntra = "Log masuk Microsoft Entra ID", continueWorkspace = "Masuk Ruang Kerja",
        navRoadmap = "Peta", navGpa = "PNG", navStudyHub = "Hab Belajar", navSchedule = "Jadual",
        roadmapTitle = "Peta Pengajian Visual", gpaTitle = "Kalkulator PNG SIS",
        studyHubTitle = "Hab Belajar", bookOnlyAiTitle = "Pembantu AI Buku Sahaja",
        scheduleTitle = "Tarikh Akhir & Kalendar", darkMode = "Tema Gelap", close = "Tutup", save = "Simpan"
    )

    private val nl = en.copy(
        support = "Ondersteuning", language = "Taal", accountAndSettings = "Account & Instellingen",
        studentMode = "Student", instructorMode = "Docent", selectRole = "Selecteer rol",
        signInEntra = "Inloggen met Microsoft Entra ID", continueWorkspace = "Open werkruimte",
        navRoadmap = "Studiepad", navGpa = "GPA", navStudyHub = "Studiehub", navSchedule = "Planning",
        roadmapTitle = "Visueel Studiepad", gpaTitle = "SIS GPA-calculator",
        studyHubTitle = "Studiehub", bookOnlyAiTitle = "Boek-gebaseerde AI-assistent",
        scheduleTitle = "Deadlines & Kalender", darkMode = "Donker thema", close = "Sluiten", save = "Opslaan"
    )

    private val pl = en.copy(
        support = "Wsparcie", language = "Język", accountAndSettings = "Konto i Ustawienia",
        studentMode = "Student", instructorMode = "Wykładowca", selectRole = "Wybierz rolę",
        signInEntra = "Zaloguj przez Microsoft Entra ID", continueWorkspace = "Otwórz przestrzeń",
        navRoadmap = "Mapa", navGpa = "GPA", navStudyHub = "Centrum Nauki", navSchedule = "Terminy",
        roadmapTitle = "Wizualna Mapa Studiów", gpaTitle = "Kalkulator GPA SIS",
        studyHubTitle = "Centrum Nauki", bookOnlyAiTitle = "Asystent AI (Tylko Podręcznik)",
        scheduleTitle = "Terminy i Kalendarz", darkMode = "Tryb ciemny", close = "Zamknij", save = "Zapisz"
    )

    private val sv = en.copy(
        support = "Support", language = "Språk", accountAndSettings = "Konto & Inställningar",
        studentMode = "Student", instructorMode = "Lärare", selectRole = "Välj roll",
        signInEntra = "Logga in med Microsoft Entra ID", continueWorkspace = "Öppna arbetsyta",
        navRoadmap = "Studiekarta", navGpa = "GPA", navStudyHub = "Studiehubb", navSchedule = "Schema",
        roadmapTitle = "Visuell Studiekarta", gpaTitle = "SIS GPA-kalkylator",
        studyHubTitle = "Studiehubb", bookOnlyAiTitle = "Bokbaserad AI-studieassistent",
        scheduleTitle = "Deadlines & Kalender", darkMode = "Mörkt läge", close = "Stäng", save = "Spara"
    )

    fun stringsFor(code: String): AppStrings {
        return when (code.lowercase(Locale.ROOT)) {
            "ar" -> ar
            "fr" -> fr
            "es" -> es
            "de" -> de
            "tr" -> tr
            "ur" -> ur
            "fa" -> fa
            "zh" -> zh
            "ja" -> ja
            "ko" -> ko
            "pt" -> pt
            "it" -> it
            "ru" -> ru
            "hi" -> hi
            "id" -> id
            "ms" -> ms
            "nl" -> nl
            "pl" -> pl
            "sv" -> sv
            else -> en
        }
    }
}
