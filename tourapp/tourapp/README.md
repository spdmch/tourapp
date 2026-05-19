## Структура проекту

```
src/
├── module-info.java
└── tour/system/
    ├── Main.java
    ├── db/
    │   └── FirebaseDB.java        
    ├── entity/
    │   ├── TourPackage.java       
    │   ├── RestTour.java
    │   ├── ExcursionTour.java
    │   ├── MedicalTour.java
    │   ├── ShoppingTour.java
    │   ├── CruiseTour.java
    │   ├── User.java
    │   └── Booking.java
    ├── menu/
    │   ├── MainMenu.java
    │   ├── LoginMenu.java
    │   ├── RegistrationMenu.java
    │   ├── AdminLoginMenu.java
    │   ├── AdminMenu.java
    │   └── ClientMenu.java
    └── util/
        ├── StyleKit.java          ← централізовані стилі
        └── TourFilter.java        ← фільтрація і сортування

### Дефолтний адмін:
- Логін: `admin`
- Пароль: `admin123`

## Виконані пункти ТЗ

| # | Пункт | Статус |
|---|-------|--------|
| 1 | Аналіз предметної області | ✅ |
| 2 | Ієрархія класів (TourPackage + 5 підкласів) | ✅ |
| 3 | UML діаграми | — |
| 4 | Створення об'єктів з характеристиками | ✅ |
| 5 | Механізм формування пропозицій (вкладка "Підбір туру") | ✅ |
| 6 | Розрахунок вартості (транспорт + харчування + дні) | ✅ |
| 7 | Сортування (ціна, рейтинг, тривалість, назва) | ✅ |
| 8 | Пошук за діапазоном ціни, днів, транспорту, харчування | ✅ |
| 9 | JavaFX інтерфейс | ✅ |
| 10 | Firebase Realtime Database, CRUD | ✅ |
