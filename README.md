# Последняя смена

Самостоятельная Android-игра от **Buy eggs and milk**. Открывайте банки кильки, собирайте 44 находки, нанимайте помощников и раскрывайте тайну завода. Несколько концовок, звук и вибрация. Работает без интернета и не требует аккаунта.

[Скачать APK](https://github.com/riehnh/yoxy-last-shift/releases/latest/download/LastShift.apk)

Игра отделена от [Ёкси](https://github.com/riehnh/mtpoxy-panel), чтобы не увеличивать размер приложения для Telegram. Пакет `ru.yoxy.lastshift`, Android 8+. Прогресс хранится на устройстве; прогресс из старой встроенной версии автоматически не переносится.

## Сборка

Требуются Python 3, JDK 17+ и Android SDK: platform 35, build-tools 35.0.0. В PowerShell из корня:

```powershell
python android/build-game.py
./android/build.ps1 -Sdk /path/to/Android/Sdk -Jdk /path/to/jdk
```

Результат: `android/build/LastShift.apk`. Локальный ключ создаётся в `android/build/local.jks`; храните его для следующих обновлений, не публикуйте. CI-сборки предназначены для проверки, опубликованные APK подписываются постоянным ключом автора.

```powershell
node android/tests/GameBehaviorCheck.cjs
node android/tests/TableSceneCheck.cjs
```

## Структура и лицензия

`android/game-src` — исходники игры и графика; `build-game.py` собирает офлайн HTML. `android/src` — WebView и ограниченный мост вибрации. Сетевые запросы и внешняя навигация игры запрещены, разрешения INTERNET нет.

Код: GPL-3.0, см. LICENSE. Графика сгенерирована для проекта; описание и промпт коллекции — в `android/game-src/COLLECTION-ART-NOTES.md`. Игровые механики вдохновлены Sardoinky от Red Slug Games; исходники и изображения оригинала не используются. Это самостоятельный неофициальный проект.
