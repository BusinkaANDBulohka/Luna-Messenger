# Luna Messenger 3.1 — visual fixes

## Исправлено
- Возвращена полноценная работа тем: Ночь, Чёрная, Фиолет, Океан и Лес меняют фон, оттенки стекла, границы, акценты и цвет исходящих сообщений.
- Выбранная тема сохраняется в localStorage и восстанавливается при запуске.
- Переработаны стеклянные поверхности: полупрозрачные слои, усиленное размытие, насыщенность, блики и тонкие контуры в стиле iOS.
- Ползунок «Размытие стекла» управляет интенсивностью blur.
- Исправлено отображение аватаров историй: круглая обрезка, центрирование изображения, удаление квадратного фона/артефактов и аккуратное кольцо.
- Сохранены существующие Firebase/Auth/Firestore функции и структура Android-проекта.

## Сборка
Откройте проект в Android Studio и соберите APK через Gradle:
`assembleDebug`

## Firebase
Для этих визуальных исправлений Firestore Rules менять не требуется. Используйте действующие правила проекта.

Примечание: визуальный blur зависит от поддержки `backdrop-filter` в Android System WebView. На устройствах с отключённым аппаратным ускорением эффект может отображаться слабее.


LUNA 3.2 UPDATE
- Fixed outgoing message color picker: selected bubble color now overrides the theme bubble color and remains independent from the app theme.
- Replaced WebView native alert/confirm/prompt dialogs with branded in-app glass dialogs.
- Chat messages now scroll behind translucent iOS-style glass header and composer panels.
- Added stronger blur, saturation, subtle highlights and glass reaction/action sheets.
- Existing Firebase rules and data model are unchanged.


LUNA 3.3 GLASS UI UPDATE
- Полностью переработан экран настроек: стеклянные секции, новые карточки, переключатели и ползунки с динамическим заполнением и значениями.
- Полноценная карточка профиля открывается нажатием на аватар или имя в шапке личного чата.
- Переработан экран записи голосовых и видеосообщений: стеклянная панель, визуализатор, таймер, камера и действия.
- Сохранены существующие Firebase-пути, авторизация, структура чатов и форматы voice/video.
- Firebase Rules менять не требуется.


LUNA 3.4 — GLASS MOTION & PRESENCE
- Added green online indicator beside contact avatars using the existing `emails/{email}.seen` heartbeat (no additional user fields required). Online expires after 70 seconds without heartbeat.
- Animated reaction chips and message reaction feedback.
- Flashlight is now a persistent on/off toggle: rear-camera torch uses the track torch capability; front camera uses a steady screen fill light.
- Removed the blinking REC badge from voice/video recording UI.
- Increased voice recording limit to 180 seconds and video circle limit to 30 seconds. Encoding bitrates were reduced to keep the WebM data URL within the existing Firestore message payload ceiling (<950,000 characters).
- Fixed custom chat wallpaper import by validating image MIME type, downscaling to 1024 px, compressing to JPEG, handling storage failures, and applying immediately.
- Added smooth screen and button transitions.
- Firestore rules do not need changes: presence reuses the existing emails/{email}.seen field; message size remains under the existing 950,000-character rules.

Build: `assembleDebug` in Android Studio.


LUNA 3.5 — HIGH REFRESH & CHAT TOOLS
- App display name changed to Luna.
- Android window requests the highest supported display mode up to 120 Hz; actual refresh rate remains controlled by the device and system settings.
- WebView uses hardware rendering; CSS animations remain synchronized with display refresh.
- Added 1x / 1.5x / 2x playback speed for voice messages.
- Expanded message reactions.
- Tapping the pinned-message banner scrolls to and highlights the pinned message.
- Existing Firebase paths and message formats remain unchanged.
