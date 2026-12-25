# بنية منصات ترحال AI

## الهدف
واجهة Web عربية RTL كتطبيق ويب تقدمي، وواجهة Windows Desktop عبر Tauri 2 تستخدم نفس ملفات الويب لتقليل ازدواجية الشاشات.

## حدود التأسيس
- لا اتصال بخادم أو قاعدة بيانات حالياً.
- لا بيانات تشغيلية وهمية ولا صلاحيات محلية بديلة.
- لا تعديل لقاعدة Room أو SQL أو Supabase.
- تُجهز نقاط دخول الوحدات فقط؛ التفعيل يتطلب عقود API وصلاحيات معتمدة.
- Android يبقى مستقلاً حتى مراجعة طبقة الخدمات المشتركة.

## المكونات
- platforms/web: React وTypeScript وVite، واجهة متجاوبة وPWA واختبارات Vitest وPlaywright.
- platforms/windows/src-tauri: غلاف Tauri 2 يستخدم بناء الويب نفسه.
- أصول الشعار والخطوط تُعاد الاستفادة منها كبايتات أصلية دون تعديل.

## أوامر الويب
من platforms/web: npm install، npm run dev، npm run typecheck، npm test، npm run build، npx playwright install --with-deps chromium، npm run test:e2e.

## أوامر Windows
يتطلب Node.js LTS وRust stable وMicrosoft C++ Build Tools وWebView2.
من platforms/web: npm install ثم npm run tauri -- dev --config ../windows/src-tauri/tauri.conf.json.
للبناء: npm run tauri -- build --config ../windows/src-tauri/tauri.conf.json.

## الأمن
- لا أذونات Tauri لقراءة الملفات أو تشغيل أوامر النظام في الغلاف الأولي.
- CSP مقيدة، ولا يسمح بالاتصال الخارجي قبل إضافة API معتمد.
- لا أسرار في الواجهة أو ملفات البناء.
- لا يُعتبر التطبيق إنتاجياً قبل مراجعة التحديثات والتوقيع والتخزين المحلي والنسخ الاحتياطي.

## المراحل اللاحقة
1. إكمال مكونات التصميم والاستجابة واختبارات الوصول.
2. بناء API والمصادقة المشتركة بعد اعتماد عقود الخادم والصلاحيات.
3. تصميم التخزين المحلي والمزامنة دون المساس بقاعدة Android الحالية.
4. تنفيذ وحدات الأعمال وربطها تدريجياً.
5. إضافة التوقيع والتحديث الآمن وحزم التوزيع النهائية.
