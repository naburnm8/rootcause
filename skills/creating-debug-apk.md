---
name: creating-debug-apk
description: Собрать и проверить отладочный APK RootCause для установки на физическое Android-устройство.
---

# Отладочный APK RootCause

1. Из корня репозитория запусти `./gradlew :androidApp:assembleDebug`. Gradle подписывает вариант `debug` стандартным отладочным ключом. Файл сборки находится в `androidApp/build/outputs/apk/debug/androidApp-debug.apk`.
2. Проверь подпись командой `<sdk>/build-tools/<version>/apksigner verify --verbose androidApp/build/outputs/apk/debug/androidApp-debug.apk`. Путь к SDK указан в `local.properties` (`sdk.dir`). Используй установленную версию Build Tools. Для проверки идентификатора приложения, минимальной версии Android и ABI можно запустить `aapt dump badging` для этого APK.
3. Отдай пользователю ссылку на APK. Его можно перенести на телефон и открыть через системный установщик. Если пользователь попросил установить через USB, включи отладку на телефоне, получи серийный номер через `adb devices -l` и запусти `adb -s <serial> install -r androidApp/build/outputs/apk/debug/androidApp-debug.apk`. Флаг `-r` сохраняет данные установленного приложения при совместимой подписи. При несовпадении подписей согласуй удаление старой версии отдельно, поскольку оно удалит локальный прогресс.
