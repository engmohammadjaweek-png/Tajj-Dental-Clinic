# محول العملات السورية (SyriaMoney-Android-App)

تطبيق أندرويد أصلي مكتوب بلغة **Kotlin** وواجهة **Jetpack Compose** يعمل بالكامل **دون اتصال بالإنترنت**، لتحويل العملات الفوري والدقيق بين:
- **الدولار الأمريكي (USD)**
- **الليرة السورية الجديدة**
- **الليرة السورية القديمة**

## أبرز المميزات
- واجهة عربية كاملة مع دعم **RTL** وتصميم **Dark Glassmorphism** داكن مع إضاءة تركواز وسماوي وخط **Cairo** العربي + خط **JetBrains Mono** للأرقام.
- تحويل تلقائي فوري في جميع الاتجاهات دون زر تحويل ودون حلقات تحويل لا نهائية أو مسح قيمة الخانة النشطة.
- خانة مستقلة لتعديل سعر الصرف يدوياً (السعر الافتراضي: `1 دولار = 15,000 ليرة قديمة = 150 ليرة جديدة`) مع **حفظ تلقائي** باستخدام **DataStore Preferences** حتى بعد إغلاق التطبيق.
- تنسيق الأرقام بفواصل الآلاف أثناء الكتابة مع دعم الكسور العشرية والأرقام العربية (`٠-٩`) ومنع ظهور `NaN` أو `Infinity`.
- حسابات دقيقة باستخدام `BigDecimal`، وأزرار لمسح جميع المبالغ، وإعادة سعر الصرف الافتراضي، ونسخ المبلغ إلى الحافظة.
- اختبارات وحدة واختبارات Robolectric للتحقق من دقة التحويل وتنسيق الأرقام.

## هيكل المشروع
- `app/src/main/java/com/example/MainActivity.kt` — نقطة الدخول وإعداد RTL وEdge-to-Edge.
- `app/src/main/java/com/example/converter/` — محرك التحويل الرياضي `CurrencyMath.kt` وتنسيق فواصل الآلاف `ThousandsSeparatorVisualTransformation.kt`.
- `app/src/main/java/com/example/data/ExchangeRateStore.kt` — حفظ واسترجاع سعر الصرف عبر DataStore.
- `app/src/main/java/com/example/ui/` — الواجهة الرئيسية وViewModel ومكونات الزجاج الداكن.
- `app/src/main/res/` — الموارد العربية، الخطوط المدمجة محلياً، والأيقونة التكيفية والخلفية.
- `app/src/test/java/com/example/` — اختبارات دقة التحويل والأمان الرياضي.
- `.github/workflows/build-apk.yml` — بناء APK Debug تلقائياً عبر GitHub Actions.

## بناء ملف APK وتحميله على الهاتف

### الطريقة 1: عبر GitHub Actions (بدون برامج)
1. بعد رفع المشروع إلى GitHub على الفرع `main`، افتح تبويب **Actions**.
2. اختر آخر تشغيل لـ **Build Android Debug APK** (أو شغّله يدوياً من زر **Run workflow**).
3. بعد اكتمال البناء بالعلامة الخضراء، انزل إلى قسم **Artifacts** واضغط على **SyriaMoney-Debug-APK** لتحميل ملف مضغوط يحتوي على `app-debug.apk`.
4. فك الضغط على هاتفك الأندرويد، افتح `app-debug.apk` ووافق على التثبيت.

### الطريقة 2: عبر Android Studio
1. افتح مجلد المشروع في **Android Studio**.
2. انتظر انتهاء **Gradle Sync**.
3. من القائمة العلوية اختر: `Build > Build Bundle(s) / APK(s) > Build APK(s)`.
4. ستجد ملف APK الجاهز للتثبيت في المسار:
   `app/build/outputs/apk/debug/app-debug.apk`

## تشغيل الاختبارات محلياً
```bash
./gradlew :app:testDebugUnitTest
```
