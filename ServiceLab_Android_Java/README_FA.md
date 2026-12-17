# پروژه ServiceLab - آزمایشگاه سرویس‌های اندروید

پروژه آموزشی درس «موبایل ۲» با زبان Java و Android Studio. هدف آن نمایش عملی الگوهای اصلی Service در اندروید است.

## امکانات پروژه

1. **Started Service**: اجرای یک کار پنج‌مرحله‌ای در Thread کاری و توقف خودکار با `stopSelf(startId)`.
2. **Local Bound Service**: اتصال Activity با `bindService()` و دریافت Binder برای خواندن شمارنده.
3. **Foreground Service**: پخش صدای نمونه در پس‌زمینه همراه اعلان و کنترل مکث/ادامه/توقف.
4. **IntentService**: نمونه‌ای آموزشی از API قدیمی و منسوخ‌شده (Deprecated از API 30).
5. **Remote Bound Service با Messenger**: اجرای سرویس در Process جداگانه و تبادل پیام بین Activity و Service.

## پیش‌نیازها

- Android Studio با پشتیبانی از Android Gradle Plugin 8.7.3
- JDK 17
- Android SDK Platform 35 و Build Tools متناسب با Android Studio
- دستگاه یا شبیه‌ساز با Android 6.0 (API 23) یا بالاتر

در `app/build.gradle` مقدار `minSdk` برابر 23، مقدار `compileSdk` و `targetSdk` برابر 35 تنظیم شده است. پروژه کتابخانه جانبی ندارد.

## باز کردن و اجرا

1. پوشه اصلی `ServiceLab` را از Android Studio با گزینه **Open** باز کنید.
2. در صورت درخواست، Gradle را با نسخه 8.9 و JDK 17 همگام‌سازی کنید.
3. مطمئن شوید Android SDK Platform 35 نصب است.
4. یک دستگاه یا شبیه‌ساز انتخاب و برنامه را اجرا کنید.
5. برای دیدن گزارش اجرای سرویس‌ها، پنجره **Logcat** را باز کنید و فیلتر `ServiceLab` را وارد کنید.

> فایل‌های Wrapper کامل Gradle در این بسته قرار نگرفته‌اند؛ در صورت نیاز Android Studio می‌تواند پیکربندی Gradle پروژه را از تنظیمات IDE دریافت کند. اگر IDE درخواست ساخت Wrapper کرد، نسخه Gradle را روی 8.9 قرار دهید.

## روش آزمایش پیشنهادی

- دکمه Started را بزنید و در Logcat پیشرفت 1/5 تا 5/5 را ببینید.
- به Local Bound Service متصل شوید؛ چند ثانیه صبر کنید؛ شمارنده را بخوانید؛ سپس اتصال را قطع کنید.
- پخش Foreground را شروع کنید؛ اعلان باید ظاهر شود. برنامه را به پس‌زمینه ببرید و کنترل اعلان را آزمایش کنید.
- IntentService را اجرا کنید و اجرای مرحله‌ای آن را در Logcat ببینید.
- به Remote Service وصل شوید و درخواست وضعیت بدهید؛ PID نمایش‌داده‌شده باید متعلق به Process جداگانه باشد.

## نکات فنی و محدودیت‌ها

- `Service` به خودی خود Thread جداگانه نمی‌سازد. کار طولانی نباید روی Main Thread اجرا شود؛ در نمونه Started از `ExecutorService` استفاده شده است.
- اجرای سرویس‌های پس‌زمینه در نسخه‌های جدید اندروید محدود است. این برنامه کار Started را کوتاه و از داخل Activity قابل مشاهده آغاز می‌کند.
- برای Foreground Service نوع `mediaPlayback` و مجوزهای مرتبط در Manifest تعریف شده‌اند. شروع آن از رابط قابل مشاهده برنامه انجام می‌شود.
- در Android 13 و بالاتر، برنامه برای نمایش اعلان درخواست مجوز `POST_NOTIFICATIONS` می‌کند. رد این مجوز لزوماً شروع Foreground Service را متوقف نمی‌کند، اما ممکن است نمایش اعلان در کشوی اعلان‌ها محدود شود.
- نمونه پخش صوت برای آموزش چرخه حیات Service نوشته شده است؛ یک پخش‌کننده تجاری کامل نیست و مدیریت Audio Focus و MediaSession کامل ندارد.
- `IntentService` منسوخ شده و صرفاً برای مقایسه آموزشی در پروژه نگه داشته شده است.
- `WorkManager` نوعی Service نیست؛ برای کارهای قابل‌تعویق و نیازمند اجرای قابل‌اعتماد پس از بسته‌شدن برنامه، معمولاً انتخاب مناسب‌تری است.

## ساختار فایل‌ها

```text
ServiceLab/
  settings.gradle
  build.gradle
  gradle.properties
  README_FA.md
  app/
    build.gradle
    src/main/AndroidManifest.xml
    src/main/java/ir/university/servicelab/
      MainActivity.java
      service/
        StartedDemoService.java
        BoundCounterService.java
        ForegroundAudioService.java
        LegacyQueueIntentService.java
        RemoteMessengerService.java
    src/main/res/layout/activity_main.xml
    src/main/res/values/styles.xml
    src/main/res/values/strings.xml
    src/main/res/raw/demo_tone.wav
```
