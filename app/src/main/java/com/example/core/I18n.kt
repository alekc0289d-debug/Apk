package com.example.core

/**
 * Interface localization matching Uchqun's uz (default), ru, en languages.
 */
object I18n {
    val languages = listOf(
        "uz" to "O‘zbekcha",
        "ru" to "Русский",
        "en" to "English"
    )

    private val table = mapOf(
        // Navigation & headers
        "chats" to Triple("Chatlar", "Чаты", "Chats"),
        "contacts" to Triple("Kontaktlar", "Контакты", "Contacts"),
        "settings" to Triple("Sozlamalar", "Настройки", "Settings"),
        "archived_chats" to Triple("Arxivlangan chatlar", "Архив чатов", "Archived chats"),
        "hidden_chats" to Triple("Yashirin chatlar", "Скрытые чаты", "Hidden chats"),
        "search" to Triple("Qidiruv", "Поиск", "Search"),
        "global_search" to Triple("Global qidiruv", "Глобальный поиск", "Global search"),
        "searching" to Triple("Qidirilmoqda…", "Поиск…", "Searching…"),
        "nothing_found" to Triple("Hech narsa topilmadi", "Ничего не найдено", "Nothing found"),
        "no_chats" to Triple("Chatlar yo‘q", "Нет чатов", "No chats"),
        "no_contacts" to Triple("Kontaktlar yo‘q", "Нет контактов", "No contacts"),
        "loading" to Triple("Yuklanmoqda…", "Загрузка…", "Loading…"),
        "connecting" to Triple("Ulanmoqda…", "Соединение…", "Connecting…"),
        "updating" to Triple("Yangilanmoqda…", "Обновление…", "Updating…"),
        "waiting_network" to Triple("Tarmoq kutilmoqda…", "Ожидание сети…", "Waiting for network…"),
        "back" to Triple("Orqaga", "Назад", "Back"),
        "cancel" to Triple("Bekor qilish", "Отмена", "Cancel"),
        "done" to Triple("Tayyor", "Готово", "Done"),
        "save" to Triple("Saqlash", "Сохранить", "Save"),
        "close" to Triple("Yopish", "Закрыть", "Close"),
        "send" to Triple("Yuborish", "Отправить", "Send"),
        "continue" to Triple("Davom etish", "Продолжить", "Continue"),
        "delete" to Triple("O‘chirish", "Удалить", "Delete"),
        "edit" to Triple("Tahrirlash", "Изменить", "Edit"),
        "copy" to Triple("Nusxa olish", "Копировать", "Copy"),
        "copied" to Triple("Nusxa olindi", "Скопировано", "Copied"),
        "reply" to Triple("Javob berish", "Ответить", "Reply"),
        "forward" to Triple("Boshqaga yuborish", "Переслать", "Forward"),
        "forward_to" to Triple("Kimga yuborilsin?", "Кому переслать?", "Forward to"),
        "pin" to Triple("Qadash", "Закрепить", "Pin"),
        "unpin" to Triple("Qadashdan olish", "Открепить", "Unpin"),
        "pinned_msg" to Triple("Qadalgan xabar", "Закреплённое сообщение", "Pinned message"),
        "pinned_msgs" to Triple("Qadalgan xabarlar", "Закреплённые сообщения", "Pinned messages"),
        "save_to_saved" to Triple("Saqlanganlarga yuborish", "В избранное", "Save to Saved"),
        "saved_messages" to Triple("Saqlangan xabarlar", "Избранное", "Saved messages"),
        "mark_read" to Triple("O‘qilgan deb belgilash", "Отметить прочитанным", "Mark as read"),
        "delete_me" to Triple("Menda o‘chirish", "Удалить у меня", "Delete for me"),
        "delete_all" to Triple("Hammada o‘chirish", "Удалить у всех", "Delete for everyone"),
        "edited" to Triple("tahrirlangan", "изменено", "edited"),
        "deleted" to Triple("o‘chirilgan", "удалено", "deleted"),
        "pinned" to Triple("qadalgan", "закреплено", "pinned"),
        "mute" to Triple("Sukutga solish", "Без звука", "Mute"),
        "unmute" to Triple("Sukutdan chiqarish", "Со звуком", "Unmute"),
        "archive" to Triple("Arxivlash", "В архив", "Archive"),
        "unarchive" to Triple("Arxivdan chiqarish", "Из архива", "Unarchive"),
        "logout" to Triple("Chiqish", "Выйти", "Log out"),
        "logout_confirm" to Triple("Hisobdan chiqasizmi?", "Выйти из аккаунта?", "Log out of your account?"),

        // Login
        "phone_label" to Triple("Telefon raqam", "Номер телефона", "Phone number"),
        "phone_hint" to Triple("+998 90 123 45 67", "+998 90 123 45 67", "+998 90 123 45 67"),
        "code_label" to Triple("Telegramdan kelgan kod", "Код из Telegram", "Code from Telegram"),
        "code_hint" to Triple("12345", "12345", "12345"),
        "password_label" to Triple("Ikki bosqichli parol", "Пароль двухэтапной проверки", "Two-step password"),
        "server_url" to Triple("Server manzili", "Адрес сервера", "Server address"),
        "login_subtitle" to Triple(
            "Telegram'dan tezroq, yorqinroq va qulayroq",
            "Быстрее, ярче и удобнее Telegram",
            "Faster, brighter and smoother than Telegram"
        ),
        "login_note" to Triple(
            "Uchqun sizning MTProto serveringiz orqali Telegramga xavfsiz ulanadi.",
            "Uchqun безопасно подключается к Telegram через ваш MTProto-сервер.",
            "Uchqun connects securely to Telegram through your MTProto server."
        ),

        // Composer & Chat
        "message_hint" to Triple("Xabar yozing", "Напишите сообщение", "Message"),
        "reply_hint" to Triple("Javob yozing", "Напишите ответ", "Write a reply"),
        "edit_hint" to Triple("Xabarni tahrirlash", "Редактирование", "Edit message"),
        "select_chat" to Triple("Suhbatni tanlang", "Выберите чат", "Select a chat"),
        "slide_cancel" to Triple("‹ Bekor qilish", "‹ Отмена", "‹ Slide to cancel"),
        "too_short" to Triple("Juda qisqa", "Слишком коротко", "Too short"),
        "voice_msg" to Triple("Ovozli xabar", "Голосовое сообщение", "Voice message"),
        "transcribing" to Triple("Matnga aylantirilmoqda…", "Расшифровка…", "Transcribing…"),
        "stickers" to Triple("Stikerlar", "Стикеры", "Stickers"),
        "comments" to Triple("Izohlar", "Комментарии", "Comments"),
        "write_comment" to Triple("Izoh yozish", "Написать комментарий", "Write a comment"),
        "schedule_title" to Triple("Xabarni rejalashtirish", "Отложить сообщение", "Schedule message"),
        "scheduled_msgs" to Triple("Rejalashtirilgan xabarlar", "Отложенные сообщения", "Scheduled messages"),
        "in_1_hour" to Triple("1 soatdan keyin", "Через 1 час", "In 1 hour"),
        "today_20" to Triple("Bugun 20:00", "Сегодня 20:00", "Today 20:00"),
        "tomorrow_9" to Triple("Ertaga 09:00", "Завтра 09:00", "Tomorrow 09:00"),
        "send_now" to Triple("Hozir", "Сейчас", "Send now"),
        "ad_badge" to Triple("E’LON", "РЕКЛАМА", "AD"),
        "ad_view" to Triple("Ko‘rish", "Открыть", "View"),
        "ad_about" to Triple("Reklama haqida", "О рекламе", "About this ad"),
        "ad_hide" to Triple("Reklamani yashirish", "Скрыть рекламу", "Hide ad"),

        // Ghost & Stories
        "story_add" to Triple("Hikoya +", "История +", "Story +"),
        "viewers" to Triple("Ko‘rganlar", "Просмотры", "Viewers"),
        "ghost_on" to Triple(
            "Sharpa rejim yoqildi: onlayn va “o‘qildi” belgisi yashirin",
            "Режим призрака включён: статус и прочтение скрыты",
            "Ghost mode on: online status and read marks hidden"
        ),
        "ghost_off" to Triple("Sharpa rejim o‘chirildi", "Режим призрака выключен", "Ghost mode off"),
        "ghost_title" to Triple("Sharpa rejim", "Режим призрака", "Ghost mode"),

        // Settings
        "profile" to Triple("Profil", "Профиль", "Profile"),
        "uchqun_settings" to Triple("Uchqun sozlamalari", "Настройки Uchqun", "Uchqun settings"),
        "privacy" to Triple("Maxfiylik va xavfsizlik", "Конфиденциальность", "Privacy and security"),
        "premium" to Triple("Telegram Premium", "Telegram Premium", "Telegram Premium"),
        "business" to Triple("Telegram Business", "Telegram Business", "Telegram Business"),
        "music_bot" to Triple("Uchqun musiqa", "Музыка Uchqun", "Uchqun music"),
        "saved_music" to Triple("Saqlangan musiqalar", "Сохранённая музыка", "Saved music"),
        "devices" to Triple("Qurilmalar", "Устройства", "Devices"),
        "blocked" to Triple("Bloklanganlar", "Заблокированные", "Blocked users"),
        "appearance" to Triple("Ko‘rinish", "Оформление", "Appearance"),
        "theme" to Triple("Tema", "Тема", "Theme"),
        "theme_system" to Triple("Tizim", "Системная", "System"),
        "theme_light" to Triple("Yorug‘", "Светлая", "Light"),
        "theme_dark" to Triple("Tungi", "Тёмная", "Dark"),
        "accent_color" to Triple("Rang", "Цвет", "Accent color"),
        "chat_bg" to Triple("Chat foni", "Фон чата", "Chat background"),
        "upload_bg" to Triple("Galereyadan tanlash", "Выбрать из галереи", "Pick from gallery"),
        "remove_bg" to Triple("Fonni olib tashlash", "Убрать фон", "Remove wallpaper"),
        "font" to Triple("Shrift", "Шрифт", "Font"),
        "text_size" to Triple("Matn o‘lchami", "Размер текста", "Text size"),
        "language" to Triple("Til", "Язык", "Language"),
        "app_pin" to Triple("Ilova kodi", "Код-пароль", "App passcode"),
        "about" to Triple("Uchqun haqida", "О Uchqun", "About Uchqun"),
        "ads_manage" to Triple("Reklama berish", "Управление рекламой", "Manage ads"),
        "notice_manage" to Triple("E’lon berish", "Управление объявлениями", "Manage notices"),
        "login_log" to Triple("Kirganlar (log)", "Журнал входов", "Visitor log"),

        // Profile
        "subscribers" to Triple("Obunachilar", "Подписчики", "Subscribers"),
        "members" to Triple("A‘zolar", "Участники", "Members"),
        "shared_media" to Triple("Ulashilgan media", "Общие медиа", "Shared media"),
        "common_groups" to Triple("Umumiy guruhlar", "Общие группы", "Common groups"),
        "gifts" to Triple("Hadyalar", "Подарки", "Gifts"),
        "bio" to Triple("Tarjimayi hol", "О себе", "Bio"),
        "username" to Triple("Foydalanuvchi nomi", "Имя пользователя", "Username"),
        "phone" to Triple("Telefon", "Телефон", "Phone"),
        "write_message" to Triple("Xabar yozish", "Написать", "Message"),
        "clear_history" to Triple("Tarixni tozalash", "Очистить историю", "Clear history"),
        "block" to Triple("Bloklash", "Заблокировать", "Block"),
        "unblock" to Triple("Blokdan chiqarish", "Разблокировать", "Unblock"),
        "share" to Triple("Ulashish", "Поделиться", "Share"),
        "photo_editor" to Triple("Rasm muharriri", "Редактор фото", "Photo editor"),
        "send_as_file" to Triple("Siqmasdan (Fayl)", "Без сжатия (Файл)", "As file (Uncompressed)"),
        "send_as_photo" to Triple("Rasm sifatida", "Как фото", "As photo"),
        "enter_pin" to Triple("Kodni kiriting", "Введите код", "Enter passcode"),
        "new_pin" to Triple("Yangi kod (4 raqam)", "Новый код (4 цифры)", "New passcode (4 digits)"),
        "repeat_pin" to Triple("Kodni takrorlang", "Повторите код", "Repeat passcode"),
        "pin_mismatch" to Triple("Kodlar mos kelmadi", "Коды не совпали", "Passcodes do not match"),
        "pin_wrong" to Triple("Kod noto‘g‘ri", "Неверный код", "Wrong passcode"),
        "pin_set" to Triple("Kod o‘rnatildi", "Код установлен", "Passcode set"),
        "pin_removed" to Triple("Kod o‘chirildi", "Код отключён", "Passcode removed")
    )

    fun tr(key: String, lang: String): String {
        val entry = table[key] ?: return key
        return when (lang) {
            "ru" -> entry.second
            "en" -> entry.third
            else -> entry.first
        }
    }

    fun errorMessage(code: String?, lang: String): String {
        if (code.isNullOrBlank()) return tr("loading", lang)
        if (code.startsWith("FLOOD_WAIT_")) {
            val sec = code.removePrefix("FLOOD_WAIT_")
            return when (lang) {
                "ru" -> "Слишком много попыток, подождите $sec с"
                "en" -> "Too many attempts, wait $sec s"
                else -> "Juda ko‘p urinish, $sec soniya kuting"
            }
        }
        return when (code) {
            "PHONE_NUMBER_INVALID" -> Triple("Telefon raqam noto‘g‘ri", "Неверный номер телефона", "Invalid phone number")
            "PHONE_CODE_INVALID" -> Triple("Kod noto‘g‘ri", "Неверный код", "Invalid code")
            "PHONE_CODE_EXPIRED" -> Triple("Kod eskirgan, yangisini so‘rang", "Код устарел, запросите новый", "Code expired")
            "PASSWORD_HASH_INVALID" -> Triple("Parol noto‘g‘ri", "Неверный пароль", "Wrong password")
            "TOO_MANY_ATTEMPTS" -> Triple("Urinishlar juda ko‘p, keyinroq urinib ko‘ring", "Слишком много попыток", "Too many attempts")
            "LOGIN_REQUIRED" -> Triple("Qaytadan kiring", "Войдите заново", "Please sign in again")
            "PREMIUM_ACCOUNT_REQUIRED", "PRIVACY_PREMIUM_REQUIRED" ->
                Triple("Buning uchun Telegram Premium kerak", "Нужен Telegram Premium", "Telegram Premium required")
            "CHAT_ADMIN_REQUIRED" -> Triple("Admin huquqi kerak", "Нужны права администратора", "Admin rights required")
            "CHAT_WRITE_FORBIDDEN" -> Triple("Bu chatga yozib bo‘lmaydi", "Нельзя писать в этот чат", "Cannot post here")
            "CHAT_FORWARDS_RESTRICTED" -> Triple("Bu chatdan uzatish taqiqlangan", "Пересылка запрещена", "Forwarding restricted")
            "FILE_TOO_BIG" -> Triple("Fayl juda katta (ko‘pi bilan 2 GB)", "Файл слишком большой", "File is too large")
            "FORBIDDEN" -> Triple("Bu bo‘lim faqat egasi uchun", "Только для владельца", "Owner only")
            "REGISTER_IN_TELEGRAM_APP_FIRST" ->
                Triple("Avval Telegram ilovasida ro‘yxatdan o‘ting", "Сначала зарегистрируйтесь в Telegram", "Register in Telegram first")
            "MSG_ID_INVALID" ->
                Triple("Bu postga izoh yozib bo‘lmaydi", "Комментарии недоступны", "Comments unavailable")
            "USERNAME_OCCUPIED" -> Triple("Bu nom band", "Имя занято", "Username taken")
            "USERNAME_INVALID" -> Triple("Foydalanuvchi nomi noto‘g‘ri", "Неверное имя", "Invalid username")
            else -> return code
        }.let { when (lang) { "ru" -> it.second; "en" -> it.third; else -> it.first } }
    }
}
