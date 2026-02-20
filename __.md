# رفع مشروع FUSION للمراجعة والتصحيح

## 1) إنشاء مستودع على GitHub (أو GitLab)

- **GitHub:** ادخل إلى [github.com](https://github.com) → New repository → اسم المستودع مثلاً `FUSION` → لا تضع README أو .gitignore (المشروع عنده بالفعل) → Create.
- **GitLab:** نفس الفكرة من [gitlab.com](https://gitlab.com) → New project → Create blank project.

انسخ رابط المستودع (مثلاً `https://github.com/اسمك/FUSION.git`).

---

## 2) من جهازك (CMD أو PowerShell)

افتح **CMD** أو **PowerShell** ونفّذ الأوامر بالترتيب (غيّر المسار إن كان مشروعك في مكان آخر):

```cmd
cd /d C:\Users\ZD\Desktop\FUSION
```

```cmd
git init
```

```cmd
git add .
```

```cmd
git commit -m "FUSION: فيوشن GPS + مستشعرات + RL لتصحيح الانجراف"
```

```cmd
git branch -M main
```

```cmd
git remote add origin https://github.com/اسمك/FUSION.git
```
(استبدل `https://github.com/اسمك/FUSION.git` برابط مستودعك)

```cmd
git push -u origin main
```

سيُطلب منك اسم المستخدم وكلمة مرور GitHub (أو Token بدل كلمة المرور).

---

## 3) إذا استخدمت منصة أخرى (مثل Devin أو Devain)

- إذا كانت المنصة تعتمد على Git: نفس الخطوات، لكن استبدل رابط `origin` برابط المستودع الذي تعطيك إياه المنصة.
- إذا كانت المنصة تطلب رفع ملفات (ZIP): اضغط يمين على مجلد FUSION → إرسال إلى → مجلد مضغوط، ثم ارفع ملف ZIP من واجهة الموقع.

---

## 4) ما الذي يُرفع؟

بفضل ملف `.gitignore` يتم رفع:
- الكود المصدري (Kotlin، XML، Gradle، Python للـ RL)
- لا يتم رفع: مجلدات `build/` و `.gradle/` و `local.properties` ومفاتيح التوقيع

بعد الرفع يمكنك مشاركة رابط المستودع مع المُراجع أو مع منصة المراجعة (مثل Devain).
