# CineSense — проектирование экранов и слоёв (ПЗ №1)

Приложение: **каталог сериалов с личной коллекцией и AI-анализом тональности отзывов**.  
Пакет: `ru.mirea.fedorov.cinesense`.

Внешний JSON API: [TVMaze API](https://api.tvmaze.com/) (бесплатный, без ключа).  
Обученная модель ML: TensorFlow Lite (`text_classification_v2.tflite`, `NLClassifier` — классификация тональности отзывов IMDB).

## Акторы

- **Гость** — неавторизованный пользователь: просматривает каталог, ищет и фильтрует сериалы, открывает карточку, проверяет тональность произвольного отзыва.
- **Авторизованный пользователь** *(обобщение гостя)* — дополнительно ведёт личную коллекцию («Буду смотреть» / «Просмотрено») в локальной БД Room, пишет и сохраняет собственные рецензии с AI-оценкой тональности, просматривает статистику профиля.

## Варианты использования (Use Case)

| Модуль | Use Case | Актор / связь |
| :--- | :--- | :--- |
| Аккаунт | Войти / Зарегистрироваться | Гость |
| Аккаунт | Просмотреть профиль / Выйти | Пользователь |
| Каталог | Просмотреть каталог сериалов | Гость (`<<include>>` запрос TVMaze API) |
| Каталог | Искать и фильтровать сериалы | Гость (`<<extend>>` каталога) |
| Каталог | Просмотреть карточку сериала | Гость (`<<include>>` запрос TVMaze API) |
| Коллекция | Добавить / изменить статус / удалить | Пользователь |
| Коллекция | Просмотреть коллекцию | Пользователь |
| AI-анализ | Оценить тональность отзыва (TFLite) | Гость (`<<include>>` ввод текста) |
| AI-анализ | Сохранить рецензию с AI-оценкой в БД | Пользователь (`<<extend>>` анализа) |

## Декомпозиция экранов по слоям Clean Architecture

Правило зависимостей: `Presentation -> Domain <- Data`. Слой `domain` не зависит от Android SDK, Retrofit, Room, Firebase и TensorFlow Lite.

| Экран | `presentation` | `domain` (Use Cases) | `data` (Репозитории / источники) |
| :--- | :--- | :--- | :--- |
| **Каталог сериалов** | `CatalogFragment`, `ShowAdapter`, `FilterBottomSheetDialogFragment`, `CatalogViewModel` | `GetShowCatalogUseCase`, `SearchShowsUseCase`, `GetWatchlistUseCase` | `ShowRepositoryImpl` (Retrofit TVMaze + `MockNetworkApi`), `WatchlistRepositoryImpl` (Room) |
| **Карточка сериала** | `ShowDetailsFragment`, `ShowDetailsViewModel` | `GetShowDetailsUseCase`, `GetWatchStatusUseCase`, `ToggleWatchlistUseCase`, `GetShowReviewsUseCase`, `SaveReviewUseCase` | `ShowRepositoryImpl`, `WatchlistRepositoryImpl`, `ReviewRepositoryImpl`, `SentimentRepositoryImpl` |
| **Коллекция** | `WatchlistFragment`, `WatchlistViewModel` | `GetWatchlistUseCase`, `ToggleWatchlistUseCase` | `WatchlistRepositoryImpl` (Room, фильтр по `ownerLogin`) |
| **AI-анализ отзывов** | `SentimentFragment`, `SentimentViewModel` | `AnalyzeSentimentUseCase`, `SaveReviewUseCase` | `SentimentRepositoryImpl` (TFLite `NLClassifier`), `ReviewRepositoryImpl` (Room) |
| **Профиль и вход** | `ProfileFragment`, `AuthViewModel` | `LoginUserUseCase`, `RegisterUserUseCase`, `LogoutUserUseCase`, `GetCurrentUserUseCase`, `GetWatchlistUseCase`, `GetUserReviewsCountUseCase` | `UserRepositoryImpl` (Firebase Auth + `ClientStorage` SharedPreferences), Room |
