# راهنمای امضای دائمی APK بازی NinjaSho

این پروژه از **GitHub Actions** (`.github/workflows/android-release.yml`) برای ساخت خودکار، تست، امضای دائمی و انتشار فایل `NinjaSho-release.apk` استفاده می‌کند.

> نکته امنیتی مهم: فایل Keystore، رمزها و Base64 **هرگز** نباید در کد سورس، گیت‌هاب عمومی، لاگ‌ها یا Artifact قرار بگیرند. حتماً یک نسخه پشتیبان امن از فایل `.jks` و رمزها نگه دارید؛ اگر گم شوند امکان آپدیت روی نسخه نصب‌شده قبلی وجود نخواهد داشت.

## ۴ Secret موردنیاز در GitHub

در مخزن GitHub به مسیر زیر بروید:
`Settings` → `Secrets and variables` → `Actions` → `New repository secret`

| نام Secret | توضیح |
|---|---|
| `SIGNING_KEYSTORE_BASE64` | محتوای فایل `.jks` تبدیل‌شده به Base64 (یک خط، بدون فاصله) |
| `STORE_PASSWORD` | رمز Keystore |
| `KEY_PASSWORD` | رمز کلید خصوصی (توصیه می‌شود برابر `STORE_PASSWORD` باشد) |
| `KEY_ALIAS` | نام Alias ثابت (پیشنهاد: `upload`) |

## ساخت Keystore یک‌باره (در گوشی با Termux یا در کامپیوتر)

```bash
# 1) ساخت Keystore دائمی (فقط یک بار!)
keytool -genkeypair -v \
  -keystore ninjasho-upload.jks \
  -alias upload \
  -keyalg RSA \
  -keysize 2048 \
  -validity 10000

# 2) نمایش اثر انگشت SHA-256 گواهی (برای ثبت دائمی)
keytool -list -v -keystore ninjasho-upload.jks -alias upload | grep "SHA256:"

# 3) تبدیل به Base64 تک‌خطی برای کپی در SIGNING_KEYSTORE_BASE64
base64 -w 0 ninjasho-upload.jks > ninjasho-keystore.b64.txt
```

## اجرای ساخت APK امضاشده

1. در GitHub وارد تب **Actions** شوید.
2. از لیست سمت چپ **NinjaSho Release APK** را انتخاب کنید.
3. روی **Run workflow** کلیک کنید.
4. پس از اتمام موفق، از بخش **Artifacts** فایل `NinjaSho-release` (`NinjaSho-release.apk`) را دانلود کنید و **SHA-256** را از خلاصه اجرا (Summary) بررسی کنید.
