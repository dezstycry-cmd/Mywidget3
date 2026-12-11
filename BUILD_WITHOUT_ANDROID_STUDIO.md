# Сборка APK через GitHub Actions

1. Загрузите содержимое папки проекта в корень репозитория GitHub (не саму ZIP-папку).
2. Убедитесь, что `.github/workflows/build-apk.yml` находится в репозитории.
3. Откройте вкладку **Actions**.
4. Дождитесь зелёного статуса workflow **Build Android APK**.
5. В блоке **Artifacts** скачайте `MyWidget2-APK`.
6. Распакуйте ZIP-архив артефакта и установите `app-debug.apk` на Android.

Android Studio на компьютере не требуется.
