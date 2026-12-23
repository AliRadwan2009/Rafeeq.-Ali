# Test Plan

## Automated
- Assistant engine reports an honest not-configured state.
- Room migration 1 → 2 creates the chat table and preserves existing records.
- Memory insert/delete and chat insert/clear repository behavior.
- Activity log ordering and retention limit.

## Device checks
- Install and launch on Android 16 / HyperOS 3.
- Verify RTL layout, navigation, keyboard behavior, and small-screen scrolling.
- Add and delete a memory; force-stop and relaunch to verify persistence.
- Send chat messages; force-stop and relaunch to verify transcript persistence.
- Clear chat and verify the audit event is recorded.
- Verify no network or sensitive Android permission prompt appears in the current foundation.

## Release gate
A successful CI build and test run is required before calling an APK installable. Device checks must be reported separately from CI results.


## اختبارات الإملاء الصوتي اليدوية على Android
1. افتح المساعد واضغط الميكروفون؛ يجب أن يظهر طلب إذن الميكروفون عند أول استخدام.
2. ارفض الإذن؛ يجب أن تظل الكتابة والإرسال متاحين.
3. امنح الإذن وقل جملة بالعربية المصرية؛ يجب وضع النص المتعرف عليه في حقل الكتابة دون إرساله تلقائيًا.
4. جرّب الجهاز دون خدمة تعرف كلام؛ يجب ظهور رسالة واضحة مع بقاء الإدخال النصي متاحًا.
5. اخرج من شاشة المساعد؛ يجب تدمير SpeechRecognizer.


## اختبار تصدير النسخة الاحتياطية
1. أضف عنصرًا إلى الذاكرة وأرسل رسالة تجريبية.
2. افتح الإعدادات واضغط «تصدير نسخة احتياطية».
3. اختر مجلدًا واسم الملف في منتقي Android.
4. افتح ملف JSON وتحقق من وجود `format=rafiq-backup-v1` ومصفوفات `memories` و`messages` و`activityLog`.
5. ألغِ منتقي الملفات في تجربة منفصلة وتأكد من ظهور حالة الإلغاء دون إنشاء ملف.
6. اختبر رفض فتح مسار الحفظ وتأكد من ظهور رسالة فشل مفهومة.

## Backup restore (0.4.0)
- Export a backup and verify the JSON contains `format`, `memories`, `messages`, and `activityLog`.
- Import the exported file and verify the records are merged without deleting existing data.
- Import a malformed JSON file and verify a readable error is shown and no rows are inserted.
- Import a file over 10 MiB and verify it is rejected before parsing.
- Import a backup with an unsupported `format` and verify it is rejected.
- Verify imports are committed in a Room transaction.

## اختبارات تحديث 0.4.1 — البحث ودمج النسخ
- اكتب كلمة موجودة في ملاحظة؛ يجب أن تظهر الملاحظة المطابقة فقط.
- ابحث عن كلمة غير موجودة؛ يجب ظهور حالة «مفيش نتائج» دون حذف أي بيانات.
- استورد النسخة الاحتياطية نفسها مرتين؛ يجب ألا تتكرر السجلات في الاستيراد الثاني.
- استورد نسخة تحتوي سجلات موجودة وأخرى جديدة؛ يجب إضافة الجديدة فقط وعرض الأعداد الفعلية.
- تحقق أن السجلات المستوردة تحصل على IDs محلية جديدة ولا تتسبب في تعارض مفاتيح أساسية.
- اختبر استيراد JSON تالف أو حجم أكبر من 10 MiB؛ يجب رفضه برسالة واضحة.
