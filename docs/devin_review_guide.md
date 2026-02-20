# رفع المشروع لـ Devin (DEVAIN) للمراجعة والتصحيح

Devin Review يعمل عبر **GitHub** فقط (لا رفع ملفات مباشر). اتبع الخطوات بالترتيب.

---

## الخطوة 1: رفع المشروع إلى GitHub

### 1.1 إنشاء مستودع جديد
1. ادخل إلى **https://github.com** وسجّل الدخول.
2. اضغط **+** → **New repository**.
3. **Repository name:** `FUSION` (أو أي اسم تفضله).
4. اختر **Public**.
5. **لا** تضف README أو .gitignore أو رخصة (المشروع فيه .gitignore بالفعل).
6. اضغط **Create repository**.

### 1.2 رفع الكود من جهازك
افتح **CMD** في مجلد المشروع ونفّذ (استبدل `YOUR_USERNAME` باسم مستخدمك في GitHub):

```cmd
cd /d C:\Users\ZD\Desktop\FUSION
git init
git add .
git commit -m "FUSION: فيوشن GPS + مستشعرات + RL"
git branch -M main
git remote add origin https://github.com/YOUR_USERNAME/FUSION.git
git push -u origin main
```

أو شغّل **push_to_github.bat** ثم نفّذ السطرين الأخيرين بعد استبدال الرابط.

---

## الخطوة 2: فتح المراجعة على Devin

بعد أن يصبح المشروع على GitHub، اختر أحد الطرق:

### الطريقة أ — مراجعة الفرع الرئيسي (بدون PR)
1. ادخل إلى **https://app.devin.ai/review**.
2. سجّل الدخول وربط حساب GitHub إن طُلب منك.
3. اختر المستودع **FUSION** لترى الـ PRs أو تفعيل المراجعة حسب إعدادات Devin.

### الطريقة ب — مراجعة عبر Pull Request (مُفضّلة)
1. على صفحة المستودع في GitHub اضغط **Compare & pull request** إن ظهر، أو أنشئ فرعاً جديداً ثم **Pull request** من ذلك الفرع إلى `main`.
2. انسخ رابط الـ PR (مثل: `https://github.com/YOUR_USERNAME/FUSION/pull/1`).
3. استبدل في الرابط `github.com` بـ **devinreview.com**:
   - يصبح: `https://devinreview.com/YOUR_USERNAME/FUSION/pull/1`
4. افتح هذا الرابط في المتصفح → ستفتح مراجعة Devin للـ PR.

### الطريقة ج — من الطرفية (CLI)
من مجلد المشروع (بعد استنساخ المستودع ووجود PR):

```cmd
npx devin-review https://github.com/YOUR_USERNAME/FUSION/pull/1
```

---

## ملاحظة مهمة

**لا يمكن تنفيذ الرفع إلى GitHub أو Devin من داخل هذه البيئة** لأن ذلك يتطلب تسجيل الدخول إلى حسابك. تنفيذ الخطوات أعلاه يكون من جهازك ومتصفحك وطرفيتك.

تم إضافة ملف **REVIEW.md** في المشروع ليعطي Devin تعليمات مراجعة مناسبة عند فتح الـ PR.
