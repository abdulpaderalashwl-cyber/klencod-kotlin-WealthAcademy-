# أكاديمية الثروة (Wealth Academy) — Kotlin / Jetpack Compose + Supabase

## التشغيل
1. أنشئ مشروعاً في supabase.com ثم شغّل `supabase/schema.sql` في SQL Editor.
2. انسخ `local.properties.example` إلى `local.properties` وضع `SUPABASE_URL` و`SUPABASE_ANON_KEY` (المفتاح العام فقط، لا تضع service_role أبداً).
3. افتح المجلد في Android Studio (Koala أو أحدث) وشغّل `app`.

## المنجز
واجهة RTL كاملة، ثيم أزرق/ذهبي (نهاري وليلي)، تسجيل دخول وإنشاء حساب واستعادة كلمة المرور، قائمة الدورات من قاعدة البيانات، حاسبة فائدة مركبة تعمل، هيكل المحاكاة والمعلم الذكي، ومخطط قاعدة بيانات مع RLS لأهم الجداول.

## المتبقي (بالترتيب المقترح)
بقية الجداول (portfolios, badges, challenges, leaderboards, ai_conversations...) ← شاشات الدروس والاختبارات ← دالة `execute_trade` على الخادم للمحاكاة ← Edge Function للمعلم الذكي ← لوحة المدير (ويب منفصل أو شاشات مقيدة بدور admin) ← المجتمع والاشتراكات والدفع (مزود يدعم الدول العربية مثل Paymob/Tap/Moyasar عبر Webhook على الخادم) ← iOS عبر Kotlin Multiplatform أو واجهة ويب.

## البناء عبر GitHub
ارفع المشروع إلى مستودع GitHub، أضف في Settings > Secrets and variables > Actions السرّين `SUPABASE_URL` و`SUPABASE_ANON_KEY`، ثم من تبويب Actions شغّل "Build APK" وحمّل الـAPK من Artifacts.

## البناء عبر GitHub Actions
1. ارفع المشروع إلى مستودع GitHub (الفرع main).
2. Settings ← Secrets and variables ← Actions ← أضف `SUPABASE_URL` و`SUPABASE_ANON_KEY`.
3. تبويب Actions ← Build APK ← Run workflow.
4. بعد النجاح حمّل ملف APK من قسم Artifacts وثبّته على هاتفك.
