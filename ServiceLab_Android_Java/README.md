<div dir="rtl" align="right">

<h1 align="center">🧪 ServiceLab | آزمایشگاه سرویس‌های اندروید</h1>

<p align="center"><strong>پروژه عملی درس موبایل ۲</strong></p>

<p align="center">
  <strong>استاد:</strong> آقای محمد خانی<br>
  <strong>ارائه‌دهنده:</strong> سید علی مهدوی
</p>

<p align="center">
  <img src="https://img.shields.io/badge/Language-Java-orange?style=for-the-badge" alt="Java">
  <img src="https://img.shields.io/badge/Platform-Android-green?style=for-the-badge" alt="Android">
  <img src="https://img.shields.io/badge/Min%20SDK-23-blue?style=for-the-badge" alt="Min SDK 23">
  <img src="https://img.shields.io/badge/Target%20SDK-35-informational?style=for-the-badge" alt="Target SDK 35">
</p>

<p align="right">
<strong>ServiceLab</strong> یک پروژه آموزشی برای شناخت مفاهیم سرویس (Service) در اندروید و مشاهده نحوه پیاده‌سازی آن‌ها با زبان Java است. در این پروژه، هر الگوی سرویس در قالب یک نمونه قابل اجرا نمایش داده می‌شود تا علاوه بر مشاهده نتیجه، بتوان چرخه حیات، متدها، ارتباط با Activity و تنظیمات موردنیاز آن را نیز بررسی کرد.
</p>

</div>

---

<h2 dir="rtl" align="right">📚 فهرست مطالب</h2>

- [معرفی پروژه](#project-intro)
- [مفاهیم و دسته‌بندی سرویس‌ها](#service-concepts)
- [نمونه‌های پیاده‌سازی‌شده](#implemented-examples)
- [ساختار فایل‌ها](#file-structure)
- [پیش‌نیازها و اجرای پروژه](#requirements-and-run)
- [سناریوی آزمایش هر سرویس](#test-scenarios)
- [نکات فنی مهم](#technical-notes)
- [راهنمای آموزشی و شیوه ارائه](#presentation-guide)

---

<div dir="rtl" align="right">

<a id="project-intro"></a>

## 🎯 معرفی پروژه

هدف پروژه این است که مفهوم Service فقط به‌صورت نظری مطرح نشود؛ بلکه بتوانیم با اجرای برنامه، تفاوت روش‌های شروع سرویس، اتصال به سرویس، اجرای کار در پیش‌زمینه و ارتباط بین فرایندها را مشاهده کنیم.

در صفحه اصلی برنامه، برای هر نمونه دکمه‌های جداگانه‌ای در نظر گرفته شده است. کاربر می‌تواند سرویس را اجرا یا متوقف کند، به آن متصل شود، از آن داده بگیرد و نتیجه را در رابط کاربری یا پنجره **Logcat** مشاهده کند.

### اهداف آموزشی

- شناخت نقش Service در معماری برنامه‌های اندرویدی.
- درک تفاوت Activity، Service و Thread.
- آشنایی با چرخه حیات متدهای `onCreate()`، `onStartCommand()`، `onBind()`، `onUnbind()` و `onDestroy()`.
- درک تفاوت الگوی Started و Bound.
- پیاده‌سازی Foreground Service به همراه اعلان و کنترل پخش.
- شناخت IntentService به‌عنوان راهکار قدیمی و منسوخ‌شده.
- آشنایی با ارتباط بین‌فرایندی (IPC) با استفاده از Messenger.
- شناخت نقش AndroidManifest و مجوزهای موردنیاز.

<a id="service-concepts"></a>

## 🧠 مفاهیم و دسته‌بندی سرویس‌ها

در اندروید، `Service` یکی از اجزای اصلی برنامه (Application Component) است که برای انجام عملیات بدون نیاز به رابط کاربری مستقل استفاده می‌شود. برای مثال، پخش موسیقی در حالی که کاربر صفحه برنامه را ترک کرده است، می‌تواند با کمک یک سرویس مدیریت شود.

**نکته مهم:** سرویس به‌صورت خودکار Thread جداگانه ایجاد نمی‌کند. متدهای چرخه حیات Service معمولاً روی Main Thread اجرا می‌شوند؛ بنابراین عملیات زمان‌بر باید در Thread کاری، Executor یا ابزار مناسب دیگری انجام شود.

### تفاوت الگوها و اصطلاحات

| عنوان | توضیح |
|---|---|
| **Started Service** | سرویسی که با `startService()` یا در شرایط لازم با `startForegroundService()` شروع می‌شود و تا زمان توقف خودش یا سیستم ادامه دارد. |
| **Bound Service** | سرویسی که یک یا چند مؤلفه برنامه با `bindService()` به آن متصل می‌شوند و از طریق Binder یا رابط ارتباطی تعریف‌شده با آن کار می‌کنند. |
| **Foreground Service** | سرویسی برای کاری که برای کاربر قابل مشاهده و مهم است؛ باید اعلان قابل مشاهده داشته باشد و ضوابط نوع سرویس و مجوزها را رعایت کند. |
| **Background Service** | به وضعیت اجرای سرویس در پس‌زمینه اشاره دارد؛ یک زیرکلاس مستقل از `Service` یا یک الگوی هم‌سطح Started و Bound نیست. اجرای آن در نسخه‌های جدید اندروید محدودیت دارد. |
| **Remote Service** | سرویسی که در Process جداگانه اجرا می‌شود. واژه Remote به مرز فرایندی و روش ارتباط اشاره دارد، نه یک کلاس مستقل در API اندروید. |
| **IntentService** | یک پیاده‌سازی قدیمی از Service که درخواست‌های Intent را به‌ترتیب در Thread کاری پردازش می‌کرد؛ از API 30 منسوخ شده است. |

**Started و Bound الزاماً دو نوع کاملاً جدا از یکدیگر نیستند.** یک Service از نظر طراحی می‌تواند هم Started و هم Bound باشد. Foreground نیز یک شیوه اجرای ویژه با الزام اعلان و رعایت سیاست‌های سیستم است.

### چرخه حیات به زبان ساده

- `onCreate()` معمولاً هنگام ایجاد نمونه Service فراخوانی می‌شود؛ برای آماده‌سازی منابع اولیه.
- `onStartCommand()` پس از درخواست شروع سرویس اجرا می‌شود؛ ورودی Intent و سیاست بازسازی احتمالی را مدیریت می‌کند.
- `onBind()` هنگام درخواست اتصال اجرا می‌شود و یک شیء `IBinder` برای ارتباط برمی‌گرداند.
- `onUnbind()` هنگام پایان اتصال کلاینت‌ها فراخوانی می‌شود.
- `onDestroy()` هنگام تخریب سرویس اجرا می‌شود و محل آزادسازی منابع است.

این متدها در همه سرویس‌ها الزاماً به یک ترتیب واحد فراخوانی نمی‌شوند؛ ترتیب دقیق به این بستگی دارد که سرویس چگونه شروع یا متصل شده باشد.

<a id="implemented-examples"></a>

## 🧩 نمونه‌های پیاده‌سازی‌شده در پروژه

</div>

### 1) Started Service — اجرای یک کار مستقل از اتصال Activity

<div dir="rtl" align="right">

**فایل:** `StartedDemoService.java`

در این نمونه، Activity با `startService()` درخواست شروع می‌فرستد. سرویس در `onCreate()` یک `ExecutorService` تک‌نخی ایجاد می‌کند و در `onStartCommand()` یک کار پنج‌مرحله‌ای را به آن می‌سپارد.

**نکات مهم کد:**

- `Executors.newSingleThreadExecutor()` یک Thread کاری برای اجرای عملیات ایجاد می‌کند؛ خود Service این Thread را به‌صورت خودکار ایجاد نمی‌کند.
- حلقه پنج‌مرحله‌ای با تأخیر یک‌ثانیه‌ای، صرفاً برای مشاهده پیشرفت در Logcat طراحی شده است.
- `stopSelf(startId)` بعد از پایان کار درخواست توقف می‌دهد. استفاده از `startId` کمک می‌کند درخواست قدیمی‌تر، شروع جدیدتری را ناخواسته متوقف نکند.
- مقدار `START_NOT_STICKY` اعلام می‌کند که اگر سیستم سرویس را از بین برد، لازم نیست آن را برای این نمونه آموزشی به‌صورت خودکار بازسازی کند.
- در `onDestroy()`، اجرای Executor متوقف و منابع آن آزاد می‌شوند.

**روش نمایش در ویدئو:** دکمه شروع Started را بزنید و در Logcat فیلتر `ServiceLab` را وارد کنید. پیام‌های `1/5` تا `5/5`، پایان کار و سپس `onDestroy` را نشان دهید.

</div>

```java
Intent intent = new Intent(this, StartedDemoService.class);
startService(intent);
```

### 2) Local Bound Service — اتصال مستقیم Activity به Service

<div dir="rtl" align="right">

**فایل:** `BoundCounterService.java`

در این نمونه، Activity به سرویس متصل می‌شود و از طریق یک Binder محلی، متد `getElapsedSeconds()` را مستقیماً فراخوانی می‌کند.

**نکات مهم کد:**

- کلاس داخلی `LocalBinder` از `Binder` ارث‌بری می‌کند و مرجع خود سرویس را در اختیار Activity قرار می‌دهد.
- متد `onBind()` همان Binder را برمی‌گرداند.
- در `ServiceConnection.onServiceConnected()`، Binder دریافت و به نوع `LocalBinder` تبدیل می‌شود.
- با کلیک روی «خواندن شمارنده»، Activity متد `getElapsedSeconds()` را صدا می‌زند و زمان سپری‌شده را نمایش می‌دهد.
- `bindService(..., BIND_AUTO_CREATE)` در صورت نیاز باعث ایجاد سرویس می‌شود.
- پس از `unbindService()`، اگر هیچ کلاینت دیگری متصل نباشد و سرویس فقط به شکل Bound اجرا شده باشد، سیستم می‌تواند آن را تخریب کند.
- `Handler` در این نمونه هر ثانیه یک پیام Log ثبت می‌کند؛ عملیات این نمونه کوتاه است و برای نمایش چرخه حیات طراحی شده است.

**روش نمایش در ویدئو:** ابتدا اتصال را برقرار کنید، شمارنده را چند بار بخوانید، سپس اتصال را قطع کنید. پیام‌های `onCreate`، `onBind`، `onUnbind` و `onDestroy` را در Logcat دنبال کنید.

</div>

```java
Intent intent = new Intent(this, BoundCounterService.class);
boolean connected = bindService(intent, localConnection, BIND_AUTO_CREATE);
```

### 3) Foreground Service — پخش صدا همراه اعلان

<div dir="rtl" align="right">

**فایل:** `ForegroundAudioService.java`

این نمونه یک فایل صوتی داخلی پروژه را با `MediaPlayer` به‌صورت تکرارشونده پخش می‌کند. کنترل‌های مکث، ادامه و توقف هم در صفحه برنامه و هم در اعلان سرویس قرار دارند.

**نکات مهم کد:**

- `startForegroundService()` در Android 8.0 (API 26) و بالاتر برای آغاز این نمونه استفاده می‌شود.
- سرویس باید پس از شروع، در زمان مجاز سیستم با `startForeground()` اعلان خود را ثبت کند؛ در پروژه این کار از طریق `ensureForeground()` انجام می‌شود.
- در Android 8.0 و بالاتر، اعلان به یک Notification Channel نیاز دارد؛ متد `createNotificationChannel()` آن را ایجاد می‌کند.
- `foregroundServiceType="mediaPlayback"` نوع سرویس را در Manifest مشخص می‌کند.
- مجوزهای Foreground Service و مجوز نوع `mediaPlayback` در Manifest تعریف شده‌اند.
- `PendingIntent` دکمه‌های مکث، ادامه و توقف اعلان را به Actionهای سرویس متصل می‌کند.
- `releasePlayer()` هنگام توقف یا تخریب، `MediaPlayer` را آزاد می‌کند تا منابع سیستم باقی نمانند.
- `START_NOT_STICKY` برای این نمونه انتخاب شده است؛ بنابراین انتظار بازسازی خودکار پخش پس از حذف سرویس از سوی سیستم را نداریم.

**روش نمایش در ویدئو:** پخش را شروع کنید، ظاهرشدن اعلان را نشان دهید، برنامه را به پس‌زمینه ببرید و کنترل مکث/ادامه/توقف را از اعلان آزمایش کنید.

</div>

```java
Intent intent = new Intent(this, ForegroundAudioService.class);
intent.setAction(ForegroundAudioService.ACTION_START);

if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
    startForegroundService(intent);
} else {
    startService(intent);
}
```

### 4) IntentService — نمونه قدیمی پردازش صف درخواست‌ها

<div dir="rtl" align="right">

**فایل:** `LegacyQueueIntentService.java`

`IntentService` یک کلاس قدیمی مشتق‌شده از Service بود که درخواست‌های Intent را به‌ترتیب در یک Thread کاری پردازش می‌کرد. در این پروژه، یک کار چهارمرحله‌ای نمونه در متد `onHandleIntent()` اجرا می‌شود.

**نکات مهم کد:**

- سازنده، نام Thread کاری را به کلاس پایه می‌دهد.
- `onHandleIntent()` محل پردازش Intentها است.
- درخواست‌ها در صف قرار می‌گیرند و به‌ترتیب پردازش می‌شوند.
- پس از پایان کارهای صف، سرویس به‌صورت خودکار متوقف می‌شود.
- این کلاس از API 30 منسوخ شده است؛ هدف حضور آن در پروژه، آموزش تاریخی و مقایسه با روش‌های جدید است، نه توصیه برای توسعه برنامه جدید.

**روش نمایش در ویدئو:** دکمه اجرای IntentService را بزنید و اجرای چهار مرحله را در Logcat نشان دهید. سپس توضیح دهید که در پروژه‌های جدید باید گزینه مناسب‌تری مانند WorkManager یا Service همراه Executor را بر اساس نوع کار انتخاب کرد.

</div>

```java
startService(new Intent(this, LegacyQueueIntentService.class));
```

### 5) Remote Bound Service با Messenger — ارتباط بین دو Process

<div dir="rtl" align="right">

**فایل:** `RemoteMessengerService.java`

این نمونه یک Bound Service است که با ویژگی `android:process=":remote"` در Process جداگانه‌ای از برنامه اجرا می‌شود. ارتباط Activity و Service با `Messenger` و پیام‌های مبتنی بر `Handler` انجام می‌شود.

**نکات مهم کد:**

- ویژگی `android:process=":remote"` باعث اجرای سرویس در Process جداگانه‌ای با نام داخلی مختص برنامه می‌شود.
- سرویس در `onCreate()` یک `Messenger` می‌سازد و Binder مربوط به آن را در `onBind()` برمی‌گرداند.
- Activity پس از اتصال، Binder را به `Messenger` تبدیل می‌کند.
- Activity یک پیام با کد `MSG_GET_STATUS` می‌فرستد.
- سرویس پیام را در `IncomingHandler` دریافت می‌کند و زمان فعالیت و شناسه Process را در پاسخ قرار می‌دهد.
- `replyTo` مسیر برگشت پاسخ به Messenger سمت Activity را مشخص می‌کند.
- `Process.myPid()` شناسه Process اجراکننده کد را برمی‌گرداند؛ در نتیجه می‌توان تفاوت Process میزبان Activity و Process سرویس را بررسی کرد.

**روش نمایش در ویدئو:** به Remote Service متصل شوید، درخواست وضعیت را ارسال کنید و PID برگشتی را نمایش دهید. سپس در صورت نیاز PID برنامه را از Logcat مقایسه کنید.

</div>

```java
Intent intent = new Intent(this, RemoteMessengerService.class);
boolean connected = bindService(intent, remoteConnection, BIND_AUTO_CREATE);
```

---

<div dir="rtl" align="right">

<a id="file-structure"></a>

## 🗂️ ساختار فایل‌ها

</div>

```text
ServiceLab/
├── README.md
├── README_FA.md
├── docs/
│   └── راهنمای_ارائه_ServiceLab_سه_بخشی.pdf
├── app/
│   ├── build.gradle
│   └── src/main/
│       ├── AndroidManifest.xml
│       ├── java/ir/university/servicelab/
│       │   ├── MainActivity.java
│       │   └── service/
│       │       ├── StartedDemoService.java
│       │       ├── BoundCounterService.java
│       │       ├── ForegroundAudioService.java
│       │       ├── LegacyQueueIntentService.java
│       │       └── RemoteMessengerService.java
│       └── res/
│           ├── layout/activity_main.xml
│           ├── values/strings.xml
│           ├── values/styles.xml
│           └── raw/demo_tone.wav
├── build.gradle
├── settings.gradle
└── gradle.properties
```

<div dir="rtl" align="right">

<a id="requirements-and-run"></a>

## ⚙️ پیش‌نیازها و اجرای پروژه

### پیش‌نیازها

- Android Studio سازگار با Android Gradle Plugin نسخه `8.7.3`.
- JDK نسخه `17`.
- Gradle نسخه `8.9`.
- Android SDK Platform نسخه `35`.
- شبیه‌ساز یا دستگاه اندرویدی با API 23 یا بالاتر.

تنظیمات فعلی پروژه:

| مشخصه | مقدار |
|---|---|
| زبان | Java |
| Android Gradle Plugin | 8.7.3 |
| Gradle | 8.9 |
| `minSdk` | 23 |
| `compileSdk` | 35 |
| `targetSdk` | 35 |
| `versionName` | 1.0 |
| کتابخانه جانبی | ندارد |

### مراحل اجرا

1. مخزن را از GitHub دریافت کنید یا با دستور زیر Clone کنید.
2. Android Studio را باز کنید و پوشه اصلی `ServiceLab` را انتخاب کنید.
3. در صورت درخواست، JDK را روی 17 و Gradle را روی 8.9 تنظیم کنید.
4. مطمئن شوید Android SDK Platform 35 نصب شده است.
5. منتظر بمانید Gradle Sync کامل شود.
6. یک Emulator یا گوشی متصل انتخاب کنید و برنامه را با دکمه Run اجرا کنید.
7. برای مشاهده گزارش‌ها، پنجره Logcat را باز کنید و عبارت `ServiceLab` را در فیلتر جست‌وجو وارد کنید.

</div>

```bash
git clone <REPOSITORY_URL>
```

<div dir="rtl" align="right">

> **توجه:** فایل‌های Gradle Wrapper در بسته فعلی قرار ندارند. در صورت درخواست Android Studio برای انتخاب Gradle، نسخه `8.9` را تنظیم کنید. نشانی مخزن را پس از ساخت Repository جایگزین `<REPOSITORY_URL>` کنید.

<a id="test-scenarios"></a>

## 🧪 سناریوی آزمایش هر سرویس

| سرویس | عملیات در برنامه | نتیجه مورد انتظار |
|---|---|---|
| Started | شروع کار و مشاهده Logcat | ثبت پیشرفت ۱/۵ تا ۵/۵ و سپس توقف سرویس |
| Local Bound | اتصال، خواندن شمارنده و قطع اتصال | نمایش زمان سپری‌شده و مشاهده رویدادهای اتصال در Logcat |
| Foreground | شروع پخش، مکث، ادامه و توقف | پخش صدای نمونه و اعلان دارای دکمه‌های کنترلی |
| IntentService | اجرای نمونه قدیمی | ثبت چهار مرحله پردازش در Logcat |
| Remote Messenger | اتصال و درخواست وضعیت | دریافت زمان فعالیت و PID مربوط به Process جداگانه |

### مشاهده Logcat

برای اینکه خروجی‌ها واضح باشند، در Logcat عبارت `ServiceLab` را به‌عنوان فیلتر قرار دهید. بیشتر پیام‌های آموزشی پروژه با همین Tag ثبت می‌شوند.

<a id="technical-notes"></a>

## 🔐 نکات فنی مهم

- **Service مساوی Thread نیست.** اگر در متدهای Service عملیات سنگین را مستقیماً اجرا کنیم، ممکن است رابط کاربری متوقف یا دچار ANR شود. کار زمان‌بر باید به Thread کاری یا API مناسب منتقل شود.
- **Started Service به معنای اجرای نامحدود نیست.** سیستم‌عامل اندروید درباره اجرای سرویس‌ها، به‌خصوص در پس‌زمینه، محدودیت‌هایی اعمال می‌کند.
- **Foreground Service باید واقعاً برای کاربر قابل توجه باشد.** اعلان، نوع سرویس، مجوزها و محدودیت‌های نسخه اندروید باید رعایت شوند.
- **Android 13 (API 33) و بالاتر:** برنامه برای نمایش اعلان، مجوز زمان اجرای `POST_NOTIFICATIONS` را درخواست می‌کند. رد این مجوز لزوماً شروع Foreground Service را ناممکن نمی‌کند، اما نحوه نمایش اعلان در رابط اعلان‌ها را تحت تأثیر قرار می‌دهد.
- **Android 14 (API 34) و بالاتر:** برای برنامه‌هایی با Target جدید، نوع Foreground Service و مجوز متناظر آن اهمیت دارد. در این پروژه نوع `mediaPlayback` و مجوز `FOREGROUND_SERVICE_MEDIA_PLAYBACK` تعریف شده است.
- **Remote Service الزاماً سرویس شبکه‌ای نیست.** در این پروژه هر دو Process روی یک دستگاه‌اند و Messenger از Binder/IPC اندروید استفاده می‌کند.
- **WorkManager نوع Service نیست.** برای کارهای قابل‌تعویق و نیازمند اجرای قابل‌اعتماد، حتی پس از خروج کاربر از برنامه یا راه‌اندازی مجدد دستگاه، می‌تواند انتخاب مناسب‌تری باشد.
- پخش‌کننده صوتی این پروژه آموزشی است؛ مدیریت کامل Audio Focus و MediaSession مانند یک پخش‌کننده تجاری در آن پیاده‌سازی نشده است.
- در `MainActivity` اتصال‌های Bound هنگام خروج Activity از وضعیت قابل مشاهده آزاد می‌شوند؛ این رفتار برای نمایش وابستگی طول عمر Bound Service به کلاینت در نظر گرفته شده است.

<a id="presentation-guide"></a>

## 📖 راهنمای آموزشی و شیوه ارائه

</div>

<p dir="rtl" align="right">
برای مطالعه مفهومی و آماده‌سازی ارائه، فایل PDF راهنمای آموزشی در پوشه <code>docs</code> قرار دارد:
</p>

<p dir="rtl" align="right">
📄 <a href="docs/راهنمای_ارائه_ServiceLab_سه_بخشی.pdf">دانلود راهنمای سه‌بخشی ارائه ServiceLab</a>
</p>

<div dir="rtl" align="right">

پیشنهاد می‌شود ارائه ویدئویی در سه بخش ضبط شود:

1. **بخش اول ـ آموزش مفاهیم:** تعریف Service، تفاوت آن با Activity و Thread، چرخه حیات و معرفی الگوهای مختلف.
2. **بخش دوم ـ نمایش عملی:** بازکردن پروژه در Android Studio، ورود به کلاس هر سرویس، تشریح کد و متدها، بررسی Manifest، اجرای برنامه و نمایش خروجی.
3. **بخش سوم ـ جمع‌بندی:** مقایسه کاربردها، محدودیت‌ها و انتخاب راهکار مناسب برای سناریوهای مختلف.

در هنگام توضیح هر کلاس، فقط نام سرویس را اعلام نکنید؛ دلیل استفاده از هر متد، ترتیب فراخوانی آن، نقش Intent و Binder، نحوه توقف و آزادسازی منابع را نیز شرح دهید.

## 👨‍🏫 اطلاعات ارائه

- **درس:** موبایل ۲
- **موضوع:** آموزش و پیاده‌سازی انواع سرویس‌ها در اندروید
- **استاد:** آقای محمد خانی
- **ارائه‌دهنده:** سید علی مهدوی

</div>

---

<p align="center"><sub>ServiceLab — پروژه آموزشی درس موبایل ۲ | توسعه با Java و Android Studio</sub></p>
