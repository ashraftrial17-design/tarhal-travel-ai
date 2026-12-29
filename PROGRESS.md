# Tarhal AI — Project Progress

## الهدف والحالة
- المستودع الرسمي: `ashraftrial17-design/tarhal-travel-ai`.
- فرع التكامل: `integration/tarhal-unified-platform`؛ آخر SHA مرصود: `ce4ae69b36c786901e50ae2a8fed6487d2ecfb3e`.
- فرع التخطيط: `planning/tarhal-unified-execution-map-20261229`.
- لا دمج إلى Integration أو Main في هذه الجلسة؛ لا تغييرات Supabase/production/ledger أو migrations إنتاجية.
- مرجع التسليم هذا هو الحالة الحالية؛ راجع خريطة التنفيذ ومصفوفة النواقص قبل بناء وظائف جديدة.

## قرارات ثابتة
- منصة موحدة Android + Web + Windows، متعددة المؤسسات والفروع، بعزل org/branch وصلاحيات owner/manager/staff.
- العميل والمسافر كيانان مختلفان؛ العميل قد يرتبط بعدة مسافرين. لا تقارن IDs من جداول مختلفة.
- الخدمة: تعريف ← عرض مؤسسي منشور بإصدار ← طلب واحد canonical؛ لا اختيار إلا من العروض المنشورة، والطلب قد يكون مستقلاً أو مرتبطاً بحجز دون إنشاء نسخة.
- متابعة العميل العامة منفصلة عن متابعة الحجز/الرحلة؛ سجل اتصالات append-only والتصحيح بحدث جديد.
- AI prepare-only؛ WhatsApp/SMS مسودات يراجعها المستخدم ويرسلها بنفسه.
- المالية accrual + double-entry، USD أساس وSAR، دقة ثابتة لا Double؛ لا ترحيل مالي تلقائي أو offline posting.
- لا حذف نهائي إلا بموافقة المالك؛ الأرشفة/الاستعادة بصلاحيات محددة مع حفظ الحجوزات والتذاكر والمدفوعات والتاريخ.
- بيانات الجوازات والمرفقات مشفرة؛ masked by default، signed URLs خاصة، RLS org/branch، ولا service_role في العميل.
- الشعار الأصلي لا يتغير؛ العربية RTL أساسية وIBM Plex Sans Arabic.
- النسخ الاحتياطي يجب أن يكون مشفراً وقابلاً للاستعادة ومختبراً؛ التصدير ليس Backup.

## PRs المفتوحة إلى فرع Integration
- #34 تصدير Excel/Word/PDF، head `8200ee4`: Integration CI وAPK CI نجحا؛ اختبار فتح الملفات فعلياً على جهاز لم يكتمل.
- #35 سياسة الاحتفاظ والحذف النهائي للمالك، head `ced8eaf`: Integration وAPK CI نجحا؛ التنفيذ الفعلي للأرشفة/الاستعادة وتحقق المالك وسجل التدقيق غير مكتمل.
- #36 محرر رسائل المتابعة ومسودة SMS، head `f323fe3`: Integration وAPK CI نجحا؛ قبول التحرير والنسخ والإرسال اليدوي على جهاز فعلي لم يكتمل.
- #37 إصلاح ربط متابعة المسافر بالعميل عبر `Traveler.clientId`، head `72b69d3`: Integration وAPK وEmulator smoke نجحت.
- #38 تصدير مخطط Room، head `3a5a575553e7c3cbf60ff993727573529758dd49`: Integration CI `52582368080` وAPK CI `52582368184` نجحا؛ Emulator connectedDebugAndroidTest شغّل 6 اختبارات ونجح، وSmoke test شغّل التطبيق بنجاح. PR مفتوح وغير مدمج.
- جميع PRs #34–#38 ما زالت مفتوحة؛ mergeable=true عند آخر فحص. لا تدمج دون موافقة صريحة.

## Room v1→v2 — دليل مكتمل
- توليد v1 من المصدر التاريخي `26d60fcb51691b608be91e3d0dd40e107e04835e` نجح؛ artifact `18168428647`.
- توليد v2 من الفرع الحالي نجح؛ artifact `18170686765`. المخططان لهما 9 كيانات؛ 6 أعمدة عميل مضافة فقط؛ لا حذف/تغيير حقول قديمة ولا تغيير FK/index.
- SQLite rehearsal حافظ على بيانات العميل والمسافر، وطبّق القيم الافتراضية 6 و5؛ `integrity_check=ok` و`foreign_key_check` فارغ.
- اختبار Android جديد في PR #38 ينشئ v1-format fixture ويشغّل كائن `MIGRATION_1_2` الفعلي؛ اكتمل بنجاح ضمن connectedDebugAndroidTest. الاختبار يستخدم SQLite helper مباشر، وليس Room MigrationTestHelper.
- لا تغيير لنسخة Room أو Entities أو SQL migration أو بيانات إنتاجية. ملفات JSON المولدة لا تزال artifacts وليست ملتزمة داخل app/schemas.

## Web وWindows — فرع مستقل غير مدمج
- الفرع `feature/web-windows-foundation`، head `8e2407255a6cefbc7cb4610c4536e74c0b22145e`.
- Web typecheck/unit/E2E/production build وWindows installer job كلها نجحت في run `52583059198`.
- Artifacts: Web dist `18169379919`، Windows installer `18172215546` (حتى 2027-01-12).
- هذا shell تجريبي بلا اتصال تشغيلي موحد للمصادقة والبيانات والمزامنة؛ نجاح البناء لا يعني اكتمال Web/Windows.

## فروع قابلة لإعادة الاستخدام — لم تدمج
- `feature/tarhal-ai-gateway`: أساس gateway وفحوصه ناجحة، لكنه fail-closed وغير تشغيلي حتى إكمال org/branch authorization وidempotency والحصص والخصوصية ومزودي الخدمة والتخزين.
- `security/passport-field-encryption`: AES-GCM/Keystore وHMAC وترحيل v2→v3 موجودة؛ يلزم إثبات تغطية كل مسارات DAO/UI واختبار ترحيل بيانات فعلية، مع التوفيق مع PR #38 قبل أي اقتراح دمج.
- `brand/official-identity`: لا تعتمد أصوله قبل مقارنة SHA-256 بالشعار الأصلي المعتمد.
- لا تدمج هذه الفروع كاملة؛ أي إعادة استخدام انتقائية وتحتاج مراجعة واعتماد.

## الخطوات التالية
1. مراجعة نتائج CI النهائية وملفات PR #34–#38، ثم تقديم ترتيب دمج مقترح دون تنفيذ الدمج.
2. قبول فعلي على جهاز Android لفتح XLSX/DOCX/PDF/CSV ومراجعة RTL والشعار؛ واختبار مسودات المتابعة والنسخ والإرسال اليدوي.
3. استكمال تصميم واختبارات الأرشفة/الاستعادة وتحقق المالك قبل تفعيل أي حذف نهائي.
4. تصميم مزامنة Web/Windows والمصادقة وعزل المؤسسات والفروع قبل ربط الواجهات التجريبية.
5. استكمال Service Catalog/Offers/Requests ثم الموردين والذمم والمدفوعات/المبالغ المستردة وفق خريطة التنفيذ.
6. أي تغيير Room/SQL/FK/ماليات/Supabase أو دمج يحتاج موافقة منفصلة صريحة.
