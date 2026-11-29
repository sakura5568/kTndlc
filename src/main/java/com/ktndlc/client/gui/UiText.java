package com.ktndlc.client.gui;

import com.ktndlc.client.module.Category;
import java.util.Map;

/** Russian secondary labels while preserving the original English module names. */
public final class UiText {
    private UiText() {}
    private static final Map<String, String> MODULES = Map.ofEntries(
        Map.entry("AutoSwap","Автоматическая смена сферы и талисмана"), Map.entry("Killaura","Автоматическая атака целей рядом"),
        Map.entry("Hitbox","Изменение размера хитбоксов"), Map.entry("AimAssist","Плавная помощь в наведении"),
        Map.entry("TriggerBot","Атака цели под прицелом"), Map.entry("AutoTotem","Автоматическая установка тотема"),
        Map.entry("StaffList","Список игроков и персонала"), Map.entry("Sprint","Автоматический бег"),
        Map.entry("ToggleSprint","Переключатель постоянного бега"), Map.entry("NoFall","Снижение урона от падения"),
        Map.entry("AutoRespawn","Автоматическое возрождение"), Map.entry("SafeWalk","Защита от падения с края"),
        Map.entry("InventoryMove","Движение при открытом инвентаре"), Map.entry("ElytraFly","Управление полётом на элитрах"),
        Map.entry("Strafe","Управление движением в воздухе"), Map.entry("BlockESP","Подсветка руд, сундуков и спавнеров"),
        Map.entry("Atmosphere","Настройка цвета и дальности тумана"), Map.entry("CustomSky","Изменение цвета неба"),
        Map.entry("Fullbright","Повышенная яркость"), Map.entry("Coordinates","Координаты игрока на экране"),
        Map.entry("Waypoints","Сохранение и отслеживание точек"), Map.entry("SwordVisuals","Настройка положения меча"),
        Map.entry("ViewModel","Настройка положения предмета в руке"), Map.entry("HitMarker","Эффект попадания по цели"),
        Map.entry("InfoHUD","Информация и предупреждения на экране"), Map.entry("AutoSell","Автоматическая продажа предметов"),
        Map.entry("FarmStats","Статистика фарма"), Map.entry("AutoReconnect","Повторное подключение к серверу")
    );
    private static final Map<String, String> CATEGORIES = Map.of(
        "Combat","Боевые функции", "Movement","Передвижение", "Player","Игрок",
        "Render","Визуальные эффекты", "World","Мир", "Misc","Разное", "HUD","Интерфейс", "Client","Клиент"
    );
    private static final Map<String, String> SETTINGS = Map.ofEntries(
        Map.entry("Horizontal speed","Горизонтальная скорость"), Map.entry("Vertical speed","Вертикальная скорость"),
        Map.entry("Air acceleration","Ускорение в воздухе"), Map.entry("Position X","Положение X"), Map.entry("Position Y","Положение Y"),
        Map.entry("Position Z","Положение Z"), Map.entry("Scale","Масштаб"), Map.entry("Rotation X","Вращение X"),
        Map.entry("Rotation Y","Вращение Y"), Map.entry("Rotation Z","Вращение Z"), Map.entry("Main hand","Правая рука"),
        Map.entry("Off hand","Левая рука"), Map.entry("Next preset","Следующий пресет"), Map.entry("Mode","Режим"),
        Map.entry("Sphere keyword","Ключевое слово сферы"), Map.entry("Talisman keyword","Ключевое слово талисмана"),
        Map.entry("Delay ticks","Задержка в тиках"), Map.entry("SpookyTime only","Только на SpookyTime"),
        Map.entry("Swap key","Клавиша смены"), Map.entry("Range","Дальность"), Map.entry("Field of view","Угол обзора"),
        Map.entry("Attack delay ticks","Задержка атаки"), Map.entry("Players only","Только игроки"),
        Map.entry("Rotate to target","Поворачиваться к цели"), Map.entry("Require attack key","Требовать клавишу атаки"),
        Map.entry("Expansion size","Размер расширения"), Map.entry("Scan range","Радиус поиска"),
        Map.entry("Highlight ores","Подсвечивать руды"), Map.entry("Highlight chests","Подсвечивать сундуки"),
        Map.entry("Highlight spawners","Подсвечивать спавнеры"), Map.entry("Strength","Сила"),
        Map.entry("Effect mode","Режим эффекта"), Map.entry("Effect color","Цвет эффекта"),
        Map.entry("Duration (ms)","Длительность (мс)"), Map.entry("Opacity","Прозрачность"),
        Map.entry("Marker size","Размер маркера"), Map.entry("Health threshold","Порог здоровья"),
        Map.entry("Include absorption","Учитывать поглощение"), Map.entry("Fog density","Плотность тумана"),
        Map.entry("Tint fog","Изменять цвет тумана"), Map.entry("Change distance","Изменять дальность"),
        Map.entry("Sky color: next preset","Следующий цвет неба"), Map.entry("Interval seconds","Интервал в секундах"),
        Map.entry("Inventory fullness %","Заполнение инвентаря (%)"), Map.entry("Reconnect delay seconds","Задержка переподключения"),
        Map.entry("Reset session statistics","Сбросить статистику сессии"), Map.entry("Show FPS","Показывать FPS"),
        Map.entry("Show ping","Показывать пинг"), Map.entry("Show local time","Показывать местное время"),
        Map.entry("Show player UID","Показывать UID игрока"), Map.entry("Show coordinates","Показывать координаты"),
        Map.entry("Show active effects","Показывать эффекты"), Map.entry("Show enabled modules","Показывать активные модули"),
        Map.entry("Show warnings","Показывать предупреждения"), Map.entry("Warn low health","Предупреждать о низком здоровье"),
        Map.entry("Warn low food","Предупреждать о голоде"), Map.entry("Warn low armor","Предупреждать о прочности брони"),
        Map.entry("Warn expiring effects","Предупреждать об окончании эффектов"),
        Map.entry("Sell command (cycle preset)","Команда продажи (смена варианта)")
    );
    public static String category(Category c) { return CATEGORIES.getOrDefault(c.title(), ""); }
    public static String module(String name) { return MODULES.getOrDefault(name, "Модуль клиента"); }
    public static String setting(String label) { return SETTINGS.getOrDefault(label, "Настройка модуля"); }
}
