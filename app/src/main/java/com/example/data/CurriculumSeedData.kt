package com.example.data

object CurriculumSeedData {

    val grades: List<StudyGradeItem> = listOf(
        StudyGradeItem(
            slug = "prep-1",
            stageNameAr = "المرحلة الإعدادية",
            nameAr = "الصف الأول الإعدادي"
        ),
        StudyGradeItem(
            slug = "prep-2",
            stageNameAr = "المرحلة الإعدادية",
            nameAr = "الصف الثاني الإعدادي"
        ),
        StudyGradeItem(
            slug = "prep-3",
            stageNameAr = "المرحلة الإعدادية",
            nameAr = "الصف الثالث الإعدادي"
        ),
        StudyGradeItem(
            slug = "sec-1",
            stageNameAr = "المرحلة الثانوية",
            nameAr = "الصف الأول الثانوي"
        ),
        StudyGradeItem(
            slug = "sec-2",
            stageNameAr = "المرحلة الثانوية",
            nameAr = "الصف الثاني الثانوي",
            hasTracks = true,
            tracks = listOf(
                StudyTrackOption("scientific", "الشعبة العلمية", "اللغة العربية، الإنجليزية، الرياضيات، الفيزياء، الكيمياء، الأحياء"),
                StudyTrackOption("literary", "الشعبة الأدبية", "اللغة العربية، الإنجليزية، التاريخ، الجغرافيا، علم النفس")
            )
        ),
        StudyGradeItem(
            slug = "sec-3",
            stageNameAr = "المرحلة الثانوية",
            nameAr = "الصف الثالث الثانوي",
            hasTracks = true,
            tracks = listOf(
                StudyTrackOption("science_bio", "علمي علوم", "اللغة العربية، الإنجليزية، الفيزياء، الكيمياء، الأحياء"),
                StudyTrackOption("science_math", "علمي رياضة", "اللغة العربية، الإنجليزية، الرياضيات البحتة والتطبيقية، الفيزياء، الكيمياء"),
                StudyTrackOption("literary", "أدبي", "اللغة العربية، الإنجليزية، التاريخ، الجغرافيا، الإحصاء")
            )
        )
    )

    val allTasksTemplate: List<StudyTask> = listOf(
        // ==================== اللغة العربية ====================
        StudyTask(
            id = 101,
            gradeSlug = "sec-1",
            trackSlug = "all",
            subjectSlug = "arabic",
            subjectName = "اللغة العربية",
            unitTitle = "النحو والتراكيب الأساسية",
            lessonNumber = 1,
            lessonTitle = "همزة القطع وألف الوصل",
            description = "التمييز الدقيق بين همزة القطع وألف الوصل في الأسماء والأفعال والحروف ومواضع كتابتهما.",
            summaryText = "همزة القطع تُنطق في أول الكلام ووصله وتُكتب فوق الألف أو تحتها، أما ألف الوصل فتُنطق في بدء الكلام وتسقط في وصله وتُكتب ألفاً مجردة دون همزة. جميع الحروف همزتها قطع ما عدا (أل) التعريف، وجميع الأسماء قطع ما عدا الأسماء التسعة السماعية.",
            mindMap = StudyMindMap(
                root = "همزة القطع وألف الوصل",
                branches = listOf(
                    MindMapBranch("همزة القطع", listOf("كل الحروف ما عدا (ال)", "الماضي الثلاثي المهموز ومصدره", "الماضي الرباعي وأمره ومصدره")),
                    MindMapBranch("ألف الوصل", listOf("حرف (ال) التعريف", "أمر الثلاثي (اكتب)", "الخماسي والسداسي ماضياً وأمراً ومصدراً")),
                    MindMapBranch("الأسماء التسعة للوصل", listOf("ابن، ابنة، اثنان، اثنتان", "امرؤ، امرأة، اسم", "ايم الله، ايمن الله"))
                )
            ),
            reviewPoints = listOf(
                "لاختبار نوع الهمزة عملياً: ضع حرف (و) أو (ف) قبل الكلمة وانطقها.",
                "إذا نُطقت الهمزة بعد الواو فهي قطع (وأَكرمَ)، وإن اختفت فهي وصل (واستَخرجَ).",
                "كلمة (استخراج) مصدر سداسي يبدأ بألف وصل دائماً دون همزة."
            ),
            reviewExamples = listOf(
                StudyReviewExample("مثال للقطع", "أَحْسَنَ / إِحْسان", "فعل رباعي ومصدره، كلاهما همزته قطع."),
                StudyReviewExample("مثال للوصل", "انتصار / استغفار", "مصدر خماسي ومصدر سداسي يبدآن بألف وصل.")
            ),
            primaryQuiz = listOf(
                QuizQuestion("p1-ar-1-q1", "أيُّ الكلمات التالية تبدأ بألف وصل؟", listOf("أكرمَ", "إحسان", "استخراج", "أحمد"), 2, "كلمة (استخراج) مصدر لفعل سداسي (استخرج)، ومصدر السداسي يبدأ دائماً بألف وصل.", "easy"),
                QuizQuestion("p1-ar-1-q2", "نوع الهمزة في الفعل (اُكتُب) هو:", listOf("همزة قطع لأنه مضارع", "ألف وصل لأنه أمر ثلاثي", "همزة قطع لأنه رباعي", "ألف وصل لأنه خماسي"), 1, "الفعل (اكتب) هو أمر من الفعل الثلاثي (كتب)، وأمر الثلاثي همزته ألف وصل.", "medium"),
                QuizQuestion("p1-ar-1-q3", "جميع الأسماء التالية همزتها قطع ما عدا:", listOf("أمل", "إبراهيم", "اسم", "أسد"), 2, "كلمة (اسم) من الأسماء التسعة السماعية المبدوءة بألف وصل في اللغة العربية.", "easy")
            ),
            consolidationQuiz = listOf(
                QuizQuestion("p1-ar-1-c1", "سبب كتابة الهمزة قطعاً في كلمة (إقبال):", listOf("مصدر رباعي", "مصدر خماسي", "اسم علم", "أمر ثلاثي"), 0, "(إقبال) مصدر للفعل الرباعي (أقبل)، لذا همزته قطع.", "medium"),
                QuizQuestion("p1-ar-1-c2", "إذا سُمِّيت فتاة بـ (انتصار) فإن همزتها تصبح:", listOf("ألف وصل كما هي", "همزة قطع لأنها علم", "همزة ممدودة", "تُحذف الهمزة"), 1, "إذا استُخدم المصدر الخماسي أو السداسي علماً لشخص، تُكتب همزته قطعاً.", "hard")
            ),
            estimatedMinutes = 30,
            scheduledDay = "السبت",
            teacherName = "أ. محمد صلاح",
            videoDurationLabel = "24:15"
        ),
        StudyTask(
            id = 102,
            gradeSlug = "sec-1",
            trackSlug = "all",
            subjectSlug = "arabic",
            subjectName = "اللغة العربية",
            unitTitle = "النحو والتراكيب الأساسية",
            lessonNumber = 2,
            lessonTitle = "أنواع الخبر",
            description = "التعرف على الخبر المفرد والجملة الاسمية والفعلية وشبه الجملة وطريقة إعراب كل نوع.",
            summaryText = "الخبر هو الركن المتمم لمعنى الجملة الاسمية. ينقسم إلى: خبر مفرد (كلمة واحدة اسم)، خبر جملة (اسمية أو فعلية يشترط فيها وجود رابط ضمير يعود على المبتدأ)، وخبر شبه جملة (جار ومجرور أو ظرف).",
            mindMap = StudyMindMap(
                root = "أنواع الخبر",
                branches = listOf(
                    MindMapBranch("خبر مفرد", listOf("ليس جملة ولا شبه جملة", "يطابق المبتدأ في النوع والعدد")),
                    MindMapBranch("خبر جملة", listOf("جملة اسمية: الحديقة أزهارها جميلة", "جملة فعلية: الطالب يذاكر بجد", "يشترط وجود ضمير رابط")),
                    MindMapBranch("خبر شبه جملة", listOf("جار ومجرور: العلم في الصدور", "ظرف: الكتاب فوق المكتب"))
                )
            ),
            reviewPoints = listOf(
                "الخبر المفرد قد يكون مثنى أو جمعاً مثل (الطلاب مجتهدون) ما دام كلمة واحدة اسماً.",
                "خبر الجملة الاسمية يتكون غالباً من: مبتدأ ثانٍ + ضمير + خبر ثانٍ.",
                "خبر شبه الجملة في محل رفع ولا يحتاج إلى ضمير رابط."
            ),
            reviewExamples = listOf(
                StudyReviewExample("جملة اسمية", "المعلمُ شرحُهُ ممتعٌ", "شرحه: مبتدأ ثانٍ، الهاء: رابط، ممتع: خبر ثانٍ."),
                StudyReviewExample("شبه جملة", "العصفور فوق الشجرة", "فوق: ظرف مكان، وشبه الجملة في محل رفع خبر.")
            ),
            primaryQuiz = listOf(
                QuizQuestion("p1-ar-2-q1", "في جملة: (المعلمُ شرحُهُ ممتعٌ)، نوع الخبر هو:", listOf("خبر مفرد", "خبر جملة اسمية", "خبر جملة فعلية", "خبر شبه جملة"), 1, "الخبر يتكون من مبتدأ ثانٍ وضمير رابط وخبر ثانٍ.", "easy"),
                QuizQuestion("p1-ar-2-q2", "في جملة: (الكتابُ فوقَ المكتبِ)، نوع الخبر هو:", listOf("مفرد", "جملة فعلية", "شبه جملة ظرف", "جملة اسمية"), 2, "الظرف (فوق) وما بعده يشكّلان شبه جملة في محل رفع خبر.", "easy"),
                QuizQuestion("p1-ar-2-q3", "أي الجمل التالية تحتوي على خبر مفرد؟", listOf("الطلاب مجتهدون", "الطلاب يجتهدون", "الطلاب في الفصل", "الطلاب أخلاقهم حسنة"), 0, "(مجتهدون) اسم مفرد نحوياً رغم أنه جمع مذكر سالم.", "medium")
            ),
            consolidationQuiz = listOf(
                QuizQuestion("p1-ar-2-c1", "تحويل (المعلم شرحه واضح) إلى خبر مفرد يصبح:", listOf("المعلم يوضح الشرح", "المعلم واضحُ الشرحِ", "المعلم في الشرح", "المعلم يشرح بوضوح"), 1, "بعكس الموضعين وإضافة المبتدا الثاني مضافاً إليه نحصل على خبر مفرد (واضح).", "medium"),
                QuizQuestion("p1-ar-2-c2", "الرابط في الخبر الجملة الفعلية (الشمس تشرق صباحاً):", listOf("ضمير مستتر تقديره هي", "التاء في تشرق", "الألف في صباحاً", "لا يوجد رابط"), 0, "الفاعل ضمير مستتر تقديره (هي) يعود على الشمس.", "hard")
            ),
            estimatedMinutes = 25,
            scheduledDay = "الأحد",
            teacherName = "أ. محمد صلاح",
            videoDurationLabel = "19:40"
        ),
        // ==================== الفيزياء ====================
        StudyTask(
            id = 201,
            gradeSlug = "sec-1",
            trackSlug = "all",
            subjectSlug = "physics",
            subjectName = "الفيزياء",
            unitTitle = "الميكانيكا والحركة",
            lessonNumber = 1,
            lessonTitle = "السرعة والعجلة ومعادلات الحركة",
            description = "فهم الفرق بين السرعة المتوسطة واللحظية والعجلة المنتظمة وتطبيق معادلات الحركة الثلاث.",
            summaryText = "السرعة هي معدل تغير الإزاحة بالنسبة للزمن، والعجلة هي معدل تغير السرعة بالنسبة للزمن. عند الحركة بعجلة منتظمة (a) يمكننا استخدام معادلات الحركة الثلاث للربط بين السرعة الابتدائية والنهائية والزمن والإزاحة.",
            mindMap = StudyMindMap(
                root = "الحركة بعجلة منتظمة",
                branches = listOf(
                    MindMapBranch("المفاهيم الأساسية", listOf("السرعة v = d / t", "العجلة a = (vf - vi) / t")),
                    MindMapBranch("معادلات الحركة", listOf("vf = vi + a·t", "d = vi·t + ½ a·t²", "vf² = vi² + 2·a·d")),
                    MindMapBranch("إشارات العجلة", listOf("موجبة: تسارع (زيادة سرعة)", "سالبة: تباطؤ (نقصان سرعة)"))
                )
            ),
            reviewPoints = listOf(
                "إذا بدأ الجسم حركته من السكون فإن السرعة الابتدائية vi = 0.",
                "إذا توقف الجسم عن الحركة فإن السرعة النهائية vf = 0.",
                "وحدة قياس العجلة في النظام الدولي هي m/s²."
            ),
            reviewExamples = listOf(
                StudyReviewExample("مسألة تسارع", "سيارة من السكون بعجلة 2 m/s² لمدة 5 ثوانٍ", "vf = 0 + 2×5 = 10 m/s."),
                StudyReviewExample("إزاحة", "حساب المسافة المقطوعة", "d = 0 + 0.5×2×25 = 25 متر.")
            ),
            primaryQuiz = listOf(
                QuizQuestion("ph1-q1", "وحدة قياس العجلة في النظام الدولي هي:", listOf("m/s", "m/s²", "kg·m/s", "N"), 1, "العجلة = تغير السرعة ÷ الزمن = (m/s) ÷ s = m/s².", "easy"),
                QuizQuestion("ph1-q2", "جسم بدأ من السكون بعجلة 3 m/s²، سرعته بعد 4 ثوانٍ هي:", listOf("7 m/s", "12 m/s", "24 m/s", "0.75 m/s"), 1, "من المعادلة الأولى: vf = 0 + 3×4 = 12 m/s.", "medium"),
                QuizQuestion("ph1-q3", "المعادلة المستخدمة عند غياب الزمن (t) هي:", listOf("المعادلة الأولى", "المعادلة الثانية", "المعادلة الثالثة", "قانون نيوتن الثالث"), 2, "المعادلة الثالثة vf² = vi² + 2ad تربط السرعة والإزاحة دون الزمن.", "medium")
            ),
            consolidationQuiz = listOf(
                QuizQuestion("ph1-c1", "عندما تتحرك سيارة بسرعة ثابتة فإن عجلتها تساوي:", listOf("قيمة موجبة", "قيمة سالبة", "صفراً", "9.8 m/s²"), 2, "السرعة الثابتة تعني عدم تغيرها، وبالتالي العجلة a = 0.", "easy"),
                QuizQuestion("ph1-c2", "إذا ضغط السائق على الفرامل تكون إشارة العجلة:", listOf("موجبة", "سالبة", "صفرية", "تخيلية"), 1, "السرعة تتناقص، فتكون vf < vi وبالتالي العجلة سالبة.", "easy")
            ),
            estimatedMinutes = 35,
            scheduledDay = "الإثنين",
            teacherName = "م. محمود مجدي",
            videoDurationLabel = "31:05"
        ),
        // ==================== الرياضيات ====================
        StudyTask(
            id = 301,
            gradeSlug = "sec-1",
            trackSlug = "all",
            subjectSlug = "math",
            subjectName = "الرياضيات",
            unitTitle = "الجبر والعلاقات",
            lessonNumber = 1,
            lessonTitle = "المعادلة التربيعية والمميز",
            description = "تحديد نوع جذري المعادلة التربيعية باستخدام المميز وحل المسائل التطبيقية عليها.",
            summaryText = "المميز Δ = b² - 4ac يحدد طبيعة جذري المعادلة ax² + bx + c = 0 دون الحاجة لحلها بالكامل: إذا كان موجباً فهناك جذران حقيقيان مختلفان، وإذا كان صفراً فجذر حقيقي متكرر، وإذا كان سالباً فجذران مركبان غير حقيقيين.",
            mindMap = StudyMindMap(
                root = "المميز Δ = b² - 4ac",
                branches = listOf(
                    MindMapBranch("Δ > 0", listOf("جذران حقيقيان مختلفان", "المنحنى يقطع محور x في نقطتين")),
                    MindMapBranch("Δ = 0", listOf("جذران حقيقيان متساويان", "المنحنى يمس محور x في نقطة")),
                    MindMapBranch("Δ < 0", listOf("جذران مركبان مترافقان", "المنحنى لا يقطع محور x"))
                )
            ),
            reviewPoints = listOf(
                "رتب المعادلة أولاً على الصورة القياسية ax² + bx + c = 0 قبل استخراج المعاملات.",
                "تأكد من أخذ إشارة كل معامل بدقة (خصوصاً إذا كان سالباً).",
                "مجموع الجذرين = -b/a وحاصل ضربهما = c/a."
            ),
            reviewExamples = listOf(
                StudyReviewExample("مثال تطبيقي", "x² - 4x + 4 = 0", "Δ = (-4)² - 4(1)(4) = 16 - 16 = 0 إذن الجذران متساويان.")
            ),
            primaryQuiz = listOf(
                QuizQuestion("m1-q1", "إذا كان المميز Δ = 0 فإن جذري المعادلة:", listOf("حقيقيان مختلفان", "حقيقيان متساويان", "مركبان مترافقان", "لا يوجد جذور"), 1, "عندما Δ = 0 يعطي القانون العام قيمة واحدة مكررة مرتين.", "easy"),
                QuizQuestion("m1-q2", "ما قيمة المميز للمعادلة x² + 2x + 5 = 0؟", listOf("16", "-16", "24", "0"), 1, "Δ = 2² - 4(1)(5) = 4 - 20 = -16.", "medium")
            ),
            consolidationQuiz = listOf(
                QuizQuestion("m1-c1", "قيمة k التي تجعل جذري x² - 6x + k = 0 متساويين:", listOf("6", "9", "12", "3"), 1, "(-6)² - 4(1)(k) = 0 => 36 = 4k => k = 9.", "medium")
            ),
            estimatedMinutes = 30,
            scheduledDay = "الثلاثاء",
            teacherName = "أ. أحمد الفواخري",
            videoDurationLabel = "27:20"
        ),
        // ==================== اللغة الإنجليزية ====================
        StudyTask(
            id = 401,
            gradeSlug = "sec-1",
            trackSlug = "all",
            subjectSlug = "english",
            subjectName = "اللغة الإنجليزية",
            unitTitle = "Grammar & Structure",
            lessonNumber = 1,
            lessonTitle = "Past Simple vs Past Continuous",
            description = "الفرق بين الماضي البسيط والماضي المستمر مع أدوات الربط (While / When / As).",
            summaryText = "الماضي البسيط يعبر عن حدث انتهى في الماضي، بينما الماضي المستمر يعبر عن حدث كان مستمراً في وقت محدد في الماضي. عند اجتماع الحدثين: يأتي الحدث الطويل في الماضي المستمر والحدث القاطع في الماضي البسيط.",
            mindMap = StudyMindMap(
                root = "Past Tenses",
                branches = listOf(
                    MindMapBranch("Past Simple", listOf("V2 / -ed", "Short completed action")),
                    MindMapBranch("Past Continuous", listOf("was / were + V-ing", "Ongoing action at a point")),
                    MindMapBranch("Connectors", listOf("While / As + Past Cont., Past Simple", "When + Past Simple, Past Cont."))
                )
            ),
            reviewPoints = listOf(
                "While + ماضي مستمر (was/were + ing), ثم ماضي بسيط.",
                "إذا لم يوجد فاعل بعد While نستخدم الفعل مضافاً إليه ing مباشرة.",
                "الأفعال التقريرية (Stative Verbs) مثل know / like لا تأتي غالباً في الاستمرار."
            ),
            reviewExamples = listOf(
                StudyReviewExample("Example 1", "While I was studying, the phone rang.", "الحدث المستمر: was studying، والحدث القاطع: rang.")
            ),
            primaryQuiz = listOf(
                QuizQuestion("en1-q1", "While I ____ TV, my brother arrived.", listOf("watch", "watched", "was watching", "am watching"), 2, "بعد While يأتي ماضي مستمر للتعبير عن الحدث الأطول.", "easy"),
                QuizQuestion("en1-q2", "While ____ to school, I saw an old friend.", listOf("walk", "walked", "was walking", "walking"), 3, "عند حذف الفاعل بعد While نستخدم V-ing مباشرة.", "medium")
            ),
            consolidationQuiz = listOf(
                QuizQuestion("en1-c1", "She ____ dinner when the lights went out.", listOf("cooks", "was cooking", "cooked", "is cooking"), 1, "الحدث المستمر عند انقطاع الكهرباء يوضع في الماضي المستمر.", "easy")
            ),
            estimatedMinutes = 25,
            scheduledDay = "الأربعاء",
            teacherName = "Mr. Omar Abdelrahman",
            videoDurationLabel = "21:50"
        ),
        // ==================== البرمجة والذكاء الاصطناعي ====================
        StudyTask(
            id = 501,
            gradeSlug = "sec-1",
            trackSlug = "all",
            subjectSlug = "coding",
            subjectName = "البرمجة والتقنية",
            unitTitle = "أساسيات التفكير البرمجي",
            lessonNumber = 1,
            lessonTitle = "الخوارزميات وهياكل البيانات",
            description = "مقدمة تطبيقية في تصميم الخوارزميات، تحليل التعقيد الزمني، واختيار بنية البيانات المناسبة.",
            summaryText = "الخوارزمية هي سلسلة خطوات منطقية محددة لحل مشكلة. فهم التعقيد الزمني (Big O) يساعدك على كتابة برامج سريعة وقابلة للتوسع عند نمو حجم البيانات.",
            mindMap = StudyMindMap(
                root = "الخوارزميات وهياكل البيانات",
                branches = listOf(
                    MindMapBranch("التعقيد الزمني", listOf("O(1) ثابت", "O(log n) لوغاريتمي", "O(n) خطي", "O(n²) تربيعي")),
                    MindMapBranch("هياكل أساسية", listOf("Arrays / Lists", "Stacks & Queues", "HashMaps"))
                )
            ),
            reviewPoints = listOf(
                "البحث الثنائي (Binary Search) يتطلب أن تكون البيانات مرتبة ويعمل بزمن O(log n).",
                "جداول التجزئة (HashMap) تمنح وصولاً سريعاً بمتوسط O(1)."
            ),
            reviewExamples = listOf(
                StudyReviewExample("مقارنة سرعة", "البحث عن اسم في 1,000,000 سجل", "البحث الخطي: حتى مليون خطوة، الثنائي: ~20 خطوة فقط!")
            ),
            primaryQuiz = listOf(
                QuizQuestion("cd1-q1", "ما التعقيد الزمني لخوارزمية البحث الثنائي (Binary Search)؟", listOf("O(n)", "O(log n)", "O(n²)", "O(1)"), 1, "البحث الثنائي يقسم مساحة البحث إلى النصف في كل خطوة.", "medium"),
                QuizQuestion("cd1-q2", "أي بنية بيانات تعمل بمبدأ LIFO (الأخير دخولاً الأول خروجاً)؟", listOf("Queue", "Stack", "Array", "Graph"), 1, "المكدس (Stack) مثل كومة الكتب، آخر عنصر يوضع هو أول عنصر يُزال.", "easy")
            ),
            consolidationQuiz = listOf(
                QuizQuestion("cd1-c1", "أفضل بنية للبحث السريع بالمفتاح والقيمة (Key-Value) هي:", listOf("LinkedList", "HashMap", "Stack", "Queue"), 1, "الـ HashMap يوفر بحثاً وإدخالاً في متوسط زمن ثابت O(1).", "easy")
            ),
            estimatedMinutes = 30,
            scheduledDay = "الخميس",
            teacherName = "م. أسامة الزيرو",
            videoDurationLabel = "29:10"
        )
    )
}
