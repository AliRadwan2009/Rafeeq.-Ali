# رفيق — Native Android Starter

هذه نواة Android أصلية وليست المنتج النهائي.

## الموجود
- Kotlin + Jetpack Compose.
- Room/SQLite للذاكرة المحلية وسجل العمليات.
- إضافة الملاحظات وعرضها وحذفها مع استمرارها بعد إغلاق التطبيق.
- واجهة أولية لمركز القيادة والمساعد والسجل والإعدادات.
- واجهة AssistantEngine قابلة لربط مزود لاحقًا؛ لا يوجد نموذج AI متصل الآن.
- لا تطلب النسخة أي صلاحيات حساسة.

## البناء
Android Studio حديث، JDK 17، Android SDK 36. من Android Studio افتح المجلد واعمل Gradle Sync ثم Build APK.

الإعدادات الحالية: AGP 8.10.1، Kotlin 2.1.20، Gradle 8.11.1 (أنشئ Gradle Wrapper من Android Studio قبل CI).
